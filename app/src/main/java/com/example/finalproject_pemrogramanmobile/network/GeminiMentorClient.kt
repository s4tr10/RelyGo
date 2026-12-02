package com.example.finalproject_pemrogramanmobile.network

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.data.model.SafetyTriage
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class MentorReply(
    val text: String,
    val triage: SafetyTriage,
    val isOfflineOrMissingKey: Boolean = false
)

object GeminiMentorClient {

    private val highRiskKeywords = listOf(
        "gas leak", "smell gas", "bau gas", "bocor gas", "lpg leak",
        "high voltage", "main breaker panel", "exposed live wire", "kabel telanjang", "tegangan tinggi",
        "brake line", "brakes failed", "rem blong", "rem bocor",
        "heavy bleeding", "unconscious", "chest pain", "pendarahan hebat", "pingsan", "sesak napas", "nyeri dada"
    )

    fun parseTriageAndBody(rawReply: String): Pair<SafetyTriage, String> {
        val trimmed = rawReply.trim()
        val lines = trimmed.lines()
        val firstLine = lines.firstOrNull()?.trim().orEmpty()
        val parsed = when {
            firstLine.contains("CALL_A_PRO", ignoreCase = true) -> SafetyTriage.CALL_A_PRO
            firstLine.contains("USE_CAUTION", ignoreCase = true) -> SafetyTriage.USE_CAUTION
            firstLine.contains("SAFE_DIY", ignoreCase = true) -> SafetyTriage.SAFE_DIY
            else -> SafetyTriage.USE_CAUTION
        }
        val body = if (firstLine.startsWith("[TRIAGE:", ignoreCase = true)) {
            lines.drop(1).joinToString("\n").trim()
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

    fun askMentor(
        apiKey: String,
        userPrompt: String,
        language: AppLanguage,
        imagePath: String?
    ): MentorReply {
        val cleanPrompt = userPrompt.trim()
        val safeGuard = enforceSafetyGuardrail(cleanPrompt, SafetyTriage.SAFE_DIY)

        if (apiKey.isBlank()) {
            val missingText = if (language == AppLanguage.INDONESIAN) {
                if (safeGuard == SafetyTriage.CALL_A_PRO) {
                    "Permintaan ini terlihat berisiko tinggi. Jangan kerjakan sendiri dulu. Buka tab Sekitar untuk cari ahli terdekat. AI Mentor sedang tidak aktif sementara di build ini."
                } else {
                    "Layanan AI Mentor belum aktif di build ini. Tenang, semua Panduan langkah-per-langkah dan Perkakas Saku tetap siap dipakai offline."
                }
            } else {
                if (safeGuard == SafetyTriage.CALL_A_PRO) {
                    "This sounds high-risk. Please do not tackle it alone right now. Use the Nearby tab to find a local pro. AI Mentor is temporarily unavailable in this build."
                } else {
                    "AI Mentor is temporarily unavailable right now. Meanwhile, all offline Guides and Pocket Tools remain ready to use."
                }
            }
            return MentorReply(
                text = missingText,
                triage = safeGuard,
                isOfflineOrMissingKey = true
            )
        }

        val endpointTemplate = "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent"
        val models = listOf("gemini-3.5-flash-lite", "gemini-flash-lite-latest", "gemini-flash-latest")
        var lastErrorMsg = ""

        for (model in models) {
            try {
                val endpointUrl = endpointTemplate.format(model)
                val result = callModelEndpoint(endpointUrl, apiKey, cleanPrompt, language, imagePath)
                if (result != null) return result
            } catch (e: HttpStatusException) {
                lastErrorMsg = e.message ?: "HTTP ${e.code}"
                if (e.code !in listOf(404, 429, 503)) break
            } catch (e: Exception) {
                lastErrorMsg = e.message ?: "Network error"
                break
            }
        }

        val offlineMsg = if (language == AppLanguage.INDONESIAN) {
            val base = if (safeGuard == SafetyTriage.CALL_A_PRO) {
                "Topik ini tergolong berisiko tinggi dan sebaiknya ditangani ahli. Saat ini koneksi ke AI Mentor sedang terputus ($lastErrorMsg). Kamu bisa langsung pakai tab Sekitar untuk mencari bantuan terdekat."
            } else {
                "Koneksi ke AI Mentor sedang tidak tersedia ($lastErrorMsg). Tenang, semua Panduan langkah-per-langkah dan Perkakas Saku tetap berfungsi normal tanpa internet."
            }
            base
        } else {
            if (safeGuard == SafetyTriage.CALL_A_PRO) {
                "This issue looks high-risk and belongs with a qualified pro. AI Mentor could not connect right now ($lastErrorMsg), so please use the Nearby tab to locate local help."
            } else {
                "Could not reach AI Mentor right now ($lastErrorMsg). Your offline Guides and Pocket Tools still work without internet."
            }
        }

        return MentorReply(
            text = offlineMsg,
            triage = safeGuard,
            isOfflineOrMissingKey = true
        )
    }

    private fun callModelEndpoint(
        endpointUrl: String,
        apiKey: String,
        userPrompt: String,
        language: AppLanguage,
        imagePath: String?
    ): MentorReply? {
        val url = URL(endpointUrl)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 25000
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
            You are RelyGo Mentor, a calm, supportive, non-judgmental older brother helping a young man handle practical daily tasks, home fixes, or vehicle issues.
            $langInstruction
            Rules:
            1. Never judge basic questions. Reassure briefly and give clear, numbered practical steps.
            2. Do not use emojis or em-dashes. Keep sentences concise and readable on a phone screen.
            3. Line 1 of your reply MUST be exactly one tag: [TRIAGE:SAFE_DIY], [TRIAGE:USE_CAUTION], or [TRIAGE:CALL_A_PRO].
            4. Use [TRIAGE:CALL_A_PRO] for live mains electrical panels, heavy gas leaks, brake failures, structural damage, or serious injuries.
            5. If an image is attached, describe what you observe honestly and clearly; if the image is unclear, ask for a clearer angle rather than guessing.
            6. Write plain, clean readable text without markdown bold asterisks (**) or # headings.
        """.trimIndent()

        val partsArray = JSONArray().apply {
            put(JSONObject().put("text", userPrompt))
            if (!imagePath.isNullOrBlank()) {
                val base64 = encodeImageBase64(imagePath)
                if (base64 != null) {
                    put(
                        JSONObject().put(
                            "inlineData",
                            JSONObject()
                                .put("mimeType", "image/jpeg")
                                .put("data", base64)
                        )
                    )
                }
            }
        }

        val payload = JSONObject().apply {
            put(
                "systemInstruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
            )
            put(
                "contents",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("parts", partsArray)
                )
            )
            put(
                "generationConfig",
                JSONObject()
                    .put("temperature", 0.4)
                    .put("maxOutputTokens", 900)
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
                val partText = parts.optJSONObject(i)?.optString("text").orEmpty()
                if (partText.isNotBlank()) sb.append(partText)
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

    private fun encodeImageBase64(imagePath: String): String? {
        return try {
            val rawBitmap = BitmapFactory.decodeFile(imagePath) ?: return null
            val maxSide = 1024
            val scaled = if (rawBitmap.width > maxSide || rawBitmap.height > maxSide) {
                val ratio = minOf(maxSide.toFloat() / rawBitmap.width, maxSide.toFloat() / rawBitmap.height)
                val w = (rawBitmap.width * ratio).toInt().coerceAtLeast(1)
                val h = (rawBitmap.height * ratio).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(rawBitmap, w, h, true)
            } else {
                rawBitmap
            }
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 78, out)
            if (scaled !== rawBitmap) scaled.recycle()
            rawBitmap.recycle()
            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    private class HttpStatusException(val code: Int, message: String) : Exception(message)
}
