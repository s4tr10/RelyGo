package com.example.finalproject_pemrogramanmobile.network

import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.data.model.ChatMessage
import com.example.finalproject_pemrogramanmobile.data.model.SafetyTriage
import com.example.finalproject_pemrogramanmobile.ui.common.ImageDecodeHelper
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL

data class ConversationTurn(
    val role: String,
    val text: String
)

data class MentorReply(
    val text: String,
    val triage: SafetyTriage,
    val isOfflineOrMissingKey: Boolean = false
)

object GeminiMentorClient {

    private const val TOTAL_REQUEST_BUDGET_MS = 35_000L

    private val highRiskKeywords = listOf(
        "gas leak", "smell gas", "bau gas", "bocor gas", "lpg leak",
        "high voltage", "main breaker panel", "exposed live wire", "kabel telanjang", "tegangan tinggi",
        "short circuit", "sparking", "sparks", "electric shock", "electrical fire",
        "korslet", "korsleting", "percikan api", "kesetrum", "tersengat listrik",
        "kebakaran", "meledak", "bau hangus", "smoke from", "asap dari",
        "brake line", "brakes failed", "rem blong", "rem bocor",
        "heavy bleeding", "unconscious", "chest pain", "pendarahan hebat", "pingsan", "sesak napas", "nyeri dada"
    )

    internal val modelPool = listOf(
        "gemini-4-hydrogen",
        "gemini-3-flash-preview",
        "gemini-3.5-flash-lite",
        "gemini-flash-latest"
    )

    private val triageRegex = Regex(
        """^\s*[*_`]*\[?\s*TRIAGE\s*:\s*(SAFE_DIY|USE_CAUTION|CALL_A_PRO)\s*\]?[*_`]*\s*""",
        RegexOption.IGNORE_CASE
    )

    fun configuredModels(): List<String> = modelPool

    fun parseTriageAndBody(rawReply: String): Pair<SafetyTriage, String> {
        val trimmed = rawReply.trim()
        val lines = trimmed.lines()
        val firstLine = lines.firstOrNull().orEmpty()
        val match = triageRegex.find(firstLine)
        val parsed = when (match?.groupValues?.getOrNull(1)?.uppercase()) {
            "CALL_A_PRO" -> SafetyTriage.CALL_A_PRO
            "USE_CAUTION" -> SafetyTriage.USE_CAUTION
            "SAFE_DIY" -> SafetyTriage.SAFE_DIY
            else -> when {
                firstLine.contains("CALL_A_PRO", ignoreCase = true) -> SafetyTriage.CALL_A_PRO
                firstLine.contains("USE_CAUTION", ignoreCase = true) -> SafetyTriage.USE_CAUTION
                firstLine.contains("SAFE_DIY", ignoreCase = true) -> SafetyTriage.SAFE_DIY
                else -> SafetyTriage.USE_CAUTION
            }
        }
        val body = if (match != null) {
            val restOfFirstLine = firstLine.substring(match.range.last + 1).trimStart()
            val tail = lines.drop(1)
            buildList {
                if (restOfFirstLine.isNotEmpty()) add(restOfFirstLine)
                addAll(tail)
            }.joinToString("\n").trim()
        } else {
            trimmed
        }
        return Pair(parsed, body.ifEmpty { trimmed })
    }

    fun enforceSafetyGuardrail(userPrompt: String, parsedTriage: SafetyTriage): SafetyTriage {
        val lower = userPrompt.lowercase()
        val matchedHighRisk = highRiskKeywords.any { lower.contains(it) }
        return if (matchedHighRisk) SafetyTriage.CALL_A_PRO else parsedTriage
    }

    fun buildConversationTurns(
        history: List<ChatMessage>,
        currentPrompt: String,
        maxHistoryMessages: Int = 10
    ): List<ConversationTurn> {
        val collapsed = mutableListOf<ConversationTurn>()
        for (msg in history.takeLast(maxHistoryMessages)) {
            val role = if (msg.isUser) "user" else "model"
            val trimmed = msg.text.trim().take(1200)
            val hasPhoto = msg.isUser && !msg.imagePath.isNullOrBlank()
            val turnText = when {
                hasPhoto && trimmed.isEmpty() -> "[Photo attached]"
                hasPhoto && !trimmed.contains("[Photo attached]") -> "$trimmed [Photo attached]"
                else -> trimmed
            }
            if (turnText.isBlank()) continue
            if (collapsed.isEmpty() && role == "model") continue

            val last = collapsed.lastOrNull()
            if (last != null && last.role == role) {
                collapsed[collapsed.lastIndex] = last.copy(text = "${last.text}\n$turnText")
            } else {
                collapsed.add(ConversationTurn(role = role, text = turnText))
            }
        }

        val cleanCurrent = currentPrompt.trim()
        if (cleanCurrent.isNotEmpty()) {
            val last = collapsed.lastOrNull()
            if (last != null && last.role == "user") {
                collapsed[collapsed.lastIndex] = last.copy(text = "${last.text}\n$cleanCurrent")
            } else {
                collapsed.add(ConversationTurn(role = "user", text = cleanCurrent))
            }
        }
        return collapsed
    }

    fun askMentor(
        apiKey: String,
        userPrompt: String,
        language: AppLanguage,
        imagePath: String?,
        history: List<ChatMessage> = emptyList()
    ): MentorReply {
        val cleanPrompt = userPrompt.trim()
        val safeGuard = enforceSafetyGuardrail(cleanPrompt, SafetyTriage.SAFE_DIY)

        val encodedImageBase64 = if (!imagePath.isNullOrBlank()) {
            ImageDecodeHelper.encodeJpegBase64(imagePath)
                ?: return buildLocalFallbackReply(
                    userPrompt = cleanPrompt,
                    language = language,
                    safeGuard = safeGuard,
                    isServerBusy = false,
                    isImageUnreadable = true
                )
        } else {
            null
        }

        if (apiKey.isBlank()) {
            return buildLocalFallbackReply(
                userPrompt = cleanPrompt,
                language = language,
                safeGuard = safeGuard,
                isServerBusy = false
            )
        }

        val endpointTemplate = "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent"
        val startNs = System.nanoTime()
        var lastCode = 0
        var sawBusyOrQuota = false
        var sawConfigError = false

        for (model in modelPool) {
            val elapsedMs = (System.nanoTime() - startNs) / 1_000_000L
            if (elapsedMs >= TOTAL_REQUEST_BUDGET_MS) break

            try {
                val endpointUrl = endpointTemplate.format(model)
                val result = callModelEndpoint(
                    endpointUrl = endpointUrl,
                    apiKey = apiKey,
                    userPrompt = cleanPrompt,
                    language = language,
                    encodedImageBase64 = encodedImageBase64,
                    history = history
                )
                if (result != null) return result
            } catch (e: HttpStatusException) {
                lastCode = e.code
                when (e.code) {
                    in listOf(429, 500, 503, 504) -> sawBusyOrQuota = true
                    400, 401, 403 -> {
                        sawConfigError = true
                        break
                    }
                    404 -> Unit
                    else -> break
                }
            } catch (_: SocketTimeoutException) {
                sawBusyOrQuota = true
            } catch (_: IOException) {
                continue
            } catch (_: Exception) {
                break
            }
        }

        val elapsedAfterLoopMs = (System.nanoTime() - startNs) / 1_000_000L
        if (!sawConfigError &&
            (sawBusyOrQuota || lastCode in listOf(429, 503)) &&
            elapsedAfterLoopMs < TOTAL_REQUEST_BUDGET_MS
        ) {
            try {
                Thread.sleep(600L)
                val retryModel = modelPool.getOrElse(1) { modelPool.first() }
                val retryUrl = endpointTemplate.format(retryModel)
                val result = callModelEndpoint(
                    endpointUrl = retryUrl,
                    apiKey = apiKey,
                    userPrompt = cleanPrompt,
                    language = language,
                    encodedImageBase64 = encodedImageBase64,
                    history = history
                )
                if (result != null) return result
            } catch (_: Exception) {
            }
        }

        return buildLocalFallbackReply(
            userPrompt = cleanPrompt,
            language = language,
            safeGuard = safeGuard,
            isServerBusy = sawBusyOrQuota,
            isConfigError = sawConfigError
        )
    }

    fun buildLocalFallbackReply(
        userPrompt: String,
        language: AppLanguage,
        safeGuard: SafetyTriage,
        isServerBusy: Boolean,
        isConfigError: Boolean = false,
        isImageUnreadable: Boolean = false
    ): MentorReply {
        val isId = language == AppLanguage.INDONESIAN
        if (safeGuard == SafetyTriage.CALL_A_PRO) {
            val highRiskMsg = if (isId) {
                "Topik ini berisiko tinggi dan sebaiknya langsung ditangani teknisi ahli. Jangan bongkar bagian kelistrikan utama, kebocoran gas, atau rem kendaraan sendiri. Kamu bisa buka tab Sekitar untuk cari bantuan terdekat."
            } else {
                "This sounds high-risk and belongs with a qualified pro. Avoid working on main wiring, gas leaks, or brake lines yourself. Open the Nearby tab to find help close by."
            }
            return MentorReply(text = highRiskMsg, triage = SafetyTriage.CALL_A_PRO, isOfflineOrMissingKey = true)
        }

        if (isImageUnreadable) {
            val imgMsg = if (isId) {
                "Foto lampiran gagal dibaca sebelum dikirim. Coba pilih atau potret ulang gambar yang lebih jelas, lalu kirim lagi."
            } else {
                "Could not read the attached photo. Please pick or capture a clearer image and try again."
            }
            return MentorReply(text = imgMsg, triage = SafetyTriage.USE_CAUTION, isOfflineOrMissingKey = true)
        }

        val topicTip = matchPracticalFallbackTip(userPrompt.lowercase(), isId)
        val statusFooter = when {
            isId && isConfigError -> "Catatan: layanan AI Mentor sedang perlu pembaruan akses, jadi ini ringkasan langkah aman offline."
            isConfigError -> "Note: AI Mentor configuration could not be verified right now, so here is a quick offline guide."
            isId && isServerBusy -> "Catatan: server AI sedang padat sementara, jadi ini ringkasan langkah aman offline yang bisa langsung kamu ikuti."
            isId -> "Catatan: koneksi internet sedang tidak terjangkau, namun Panduan lengkap di Beranda dan Perkakas Saku tetap aktif."
            isServerBusy -> "Note: AI servers are temporarily busy right now, so here is a quick offline guide you can use straight away."
            else -> "Note: could not reach the AI server right now, so here is a practical offline summary while full Guides remain available."
        }

        if (topicTip != null) {
            return MentorReply(
                text = "$topicTip\n\n$statusFooter",
                triage = safeGuard,
                isOfflineOrMissingKey = true
            )
        }

        val genericText = when {
            isId && isConfigError ->
                "Layanan AI Mentor belum bisa diakses dengan konfigurasi saat ini. Gunakan seluruh 12 Panduan di Beranda dan Perkakas Saku yang tetap berjalan penuh offline."
            isConfigError ->
                "AI Mentor could not authorize this request. All 12 step-by-step Guides and Pocket Tools on Home continue working offline."
            isId && isServerBusy ->
                "Server AI Mentor sedang penuh sementara. Coba kirim ulang beberapa detik lagi, atau cek tab Beranda karena semua 12 Panduan langkah-per-langkah dan Perkakas Saku tetap aktif offline."
            isServerBusy ->
                "AI Mentor servers are temporarily busy right now. Please try sending again in a moment, or check your offline Guides and Pocket Tools on the Home tab."
            isId ->
                "Koneksi ke AI Mentor belum terhubung. Cek internet HP kamu, lalu coba lagi. Sementara itu seluruh Panduan di Beranda dan Perkakas Saku tetap berjalan tanpa internet."
            else ->
                "Could not reach AI Mentor right now. Check your connection and try again, or use all 12 offline Guides and Pocket Tools anytime."
        }

        return MentorReply(
            text = genericText,
            triage = SafetyTriage.USE_CAUTION,
            isOfflineOrMissingKey = true
        )
    }

    private fun matchPracticalFallbackTip(lower: String, isId: Boolean): String? {
        return when {
            containsAny(lower, "shrink", "laundry", "wash a shirt", "menyusut", "luntur", "cuci baju", "cuci kemeja") -> {
                if (isId) {
                    "Biar baju atau kemeja tidak menyusut:\n1. Pisahkan pakaian berwarna gelap dan putih.\n2. Pakai air dingin dengan putaran lembut atau cuci tangan.\n3. Hindari mesin pengering panas; jemur di tempat teduh memakai gantungan."
                } else {
                    "To wash a shirt without shrinking it:\n1. Check the care tag first and wash in cold water on a gentle cycle.\n2. Skip high-heat tumble drying; heat causes cotton fibers to shrink.\n3. Gently reshape the collar and shoulders, then air dry on a hanger out of direct sun."
                }
            }
            containsAny(lower, "bolt", "screw", "loosen", "tighten", "baut", "mur", "kendur", "macet") -> {
                if (isId) {
                    "Cara aman mengendurkan baut macet:\n1. Ingat aturan dasar: putar berlawanan arah jarum jam (ke kiri) untuk mengendurkan.\n2. Pakai kunci pas ukuran yang benar-benar pas agar kepala baut tidak selek.\n3. Jika keras, beri sedikit cairan penetrasi atau minyak pelumas, tunggu 5 menit, lalu putar perlahan."
                } else {
                    "To loosen a tight bolt safely:\n1. Remember lefty-loosey: turn counterclockwise to loosen from above the bolt head.\n2. Use an exact-fit 6-point wrench or socket so you do not strip the bolt.\n3. If stuck, apply penetrating oil, wait 5 minutes, and apply steady pressure instead of sudden jerks."
                }
            }
            containsAny(lower, "breaker", "mcb", "tripped", "jeglek", "listrik mati") -> {
                if (isId) {
                    "Saat MCB listrik rumah jeglek:\n1. Cabut atau matikan dulu alat berdaya besar (AC, setrika, pemanas air).\n2. Geser tuas MCB yang turun ke posisi OFF penuh dulu, lalu naikkan ke ON.\n3. Jika langsung turun lagi berulang kali atau tercium bau hangus, biarkan OFF dan panggil teknisi listrik."
                } else {
                    "When a house breaker trips:\n1. Unplug or switch off heavy appliances (iron, kettle, heater) on that circuit first.\n2. Push the tripped switch fully to OFF before flipping it back to ON.\n3. If it trips again immediately or smells burnt, leave it off and call an electrician."
                }
            }
            containsAny(lower, "tire", "flat", "ban", "dongkrak", "jack") -> {
                if (isId) {
                    "Langkah awal saat ban bocor:\n1. Menepi di permukaan rata, nyalakan lampu hazard, dan tarik rem tangan.\n2. Cek kemiringan aspal dengan alat Cek Miring & Waterpas di bawah 3,5 derajat.\n3. Kendurkan mur ban seperempat putaran sebelum dongkrak dinaikkan, lalu buka panduan Ganti Ban di Beranda."
                } else {
                    "First steps for a flat tire:\n1. Pull onto flat ground away from traffic, turn on hazards, and set the parking brake.\n2. Verify ground slope with the Slope & Level pocket tool (safe under 3.5 deg).\n3. Loosen lug nuts a quarter turn while the tire touches the ground, then jack safely using the Flat Tire guide."
                }
            }
            containsAny(lower, "battery", "jump", "aki", "soak", "mogok") -> {
                if (isId) {
                    "Urutan aman jumper aki soak:\n1. Matikan mesin kedua mobil dan tarik rem tangan.\n2. Capit kabel merah (+) ke kutub positif aki lemah, lalu ke kutub positif aki sehat.\n3. Capit kabel hitam (-) ke kutub negatif aki sehat, lalu ke besi bodi mobil bermasalah yang jauh dari aki."
                } else {
                    "Safe jump-start order:\n1. Switch off both cars completely and engage parking brakes.\n2. Clamp Red (+) to the dead battery positive terminal, then to the donor positive terminal.\n3. Clamp Black (-) to the donor negative terminal, then to unpainted metal on the dead car away from the battery."
                }
            }
            containsAny(lower, "faucet", "sink", "clog", "keran", "wastafel", "mampet", "bocor") -> {
                if (isId) {
                    "Untuk keran menetes atau wastafel mampet:\n1. Tutup keran stop di bawah wastafel sebelum membuka komponen.\n2. Bersihkan aerator ujung keran atau periksa seal karet yang mulai keras.\n3. Untuk wastafel mampet, coba gunakan karet penyedot (plunger) dengan lubang luapan tertutup kain basah."
                } else {
                    "For a dripping faucet or slow sink:\n1. Shut off the under-sink supply valve before loosening any parts.\n2. Unscrew and rinse the faucet aerator, or inspect the rubber washer for wear.\n3. For a clogged sink, cover the overflow hole with a wet cloth and plunge steadily with a cup plunger."
                }
            }
            else -> null
        }
    }

    private fun containsAny(text: String, vararg terms: String): Boolean {
        return terms.any { text.contains(it) }
    }

    private fun callModelEndpoint(
        endpointUrl: String,
        apiKey: String,
        userPrompt: String,
        language: AppLanguage,
        encodedImageBase64: String?,
        history: List<ChatMessage>
    ): MentorReply? {
        val url = URL(endpointUrl)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 7000
            readTimeout = 15000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("x-goog-api-key", apiKey)
        }

        val langInstruction = if (language == AppLanguage.INDONESIAN) {
            "Respond in warm, natural, casual Bahasa Indonesia like a supportive older brother."
        } else {
            "Respond in warm, plain, casual English like a supportive older brother."
        }

        val systemInstruction = """
            You are RelyGo Mentor, a calm, supportive, non-judgmental guide helping a user handle practical daily tasks, home fixes, or vehicle issues.
            $langInstruction
            Rules:
            1. Never judge basic questions. Reassure briefly and give clear, numbered practical steps.
            2. Do not use emojis or em-dashes. Keep sentences concise and readable on a phone screen.
            3. Line 1 of your reply MUST be exactly one tag: [TRIAGE:SAFE_DIY], [TRIAGE:USE_CAUTION], or [TRIAGE:CALL_A_PRO].
            4. Use [TRIAGE:CALL_A_PRO] for live mains electrical panels, heavy gas leaks, brake failures, structural damage, or serious injuries.
            5. If an image is attached, describe what you observe honestly and clearly; if the image is unclear, ask for a clearer angle rather than guessing.
            6. Write plain, clean readable text without markdown bold asterisks (**) or # headings.
            7. Use prior conversation turns as context for follow-up questions.
        """.trimIndent()

        val turns = buildConversationTurns(history, userPrompt).ifEmpty {
            listOf(ConversationTurn(role = "user", text = userPrompt))
        }
        val contentsArray = JSONArray()
        for (i in turns.indices) {
            val turn = turns[i]
            val turnParts = JSONArray().apply {
                put(JSONObject().put("text", turn.text))
                if (i == turns.lastIndex && encodedImageBase64 != null) {
                    put(
                        JSONObject().put(
                            "inlineData",
                            JSONObject()
                                .put("mimeType", "image/jpeg")
                                .put("data", encodedImageBase64)
                        )
                    )
                }
            }
            contentsArray.put(
                JSONObject()
                    .put("role", turn.role)
                    .put("parts", turnParts)
            )
        }

        val payload = JSONObject().apply {
            put(
                "systemInstruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
            )
            put("contents", contentsArray)
            put(
                "generationConfig",
                JSONObject()
                    .put("temperature", 0.4)
                    .put("maxOutputTokens", 2048)
            )
        }

        try {
            conn.outputStream.use { os ->
                os.write(payload.toString().toByteArray(Charsets.UTF_8))
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

            if (code !in 200..299) {
                val errMsg = runCatching {
                    JSONObject(body).optJSONObject("error")?.optString("message")
                }.getOrNull().orEmpty().ifEmpty { "HTTP $code" }
                throw HttpStatusException(code, errMsg)
            }

            val json = JSONObject(body)
            val candidates = json.optJSONArray("candidates") ?: return null
            if (candidates.length() == 0) return null
            val parts = candidates.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts") ?: return null

            val sb = StringBuilder()
            for (i in 0 until parts.length()) {
                val partObj = parts.optJSONObject(i) ?: continue
                if (partObj.optBoolean("thought", false)) continue
                val partText = partObj.optString("text").orEmpty()
                if (partText.isNotBlank()) {
                    if (sb.isNotEmpty()) sb.append('\n')
                    sb.append(partText)
                }
            }
            val rawText = sb.toString().trim()
            if (rawText.isEmpty()) return null

            val (parsedTriage, cleanBody) = parseTriageAndBody(rawText)
            val finalTriage = enforceSafetyGuardrail(userPrompt, parsedTriage)
            return MentorReply(
                text = cleanBody
                    .replace("\u2014", ", ")
                    .replace("\u2013", "-")
                    .replace("**", ""),
                triage = finalTriage,
                isOfflineOrMissingKey = false
            )
        } finally {
            conn.disconnect()
        }
    }

    private class HttpStatusException(val code: Int, message: String) : Exception(message)
}
