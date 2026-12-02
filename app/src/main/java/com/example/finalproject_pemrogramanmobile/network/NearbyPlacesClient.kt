package com.example.finalproject_pemrogramanmobile.network

import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.data.model.NavigationRoute
import com.example.finalproject_pemrogramanmobile.data.model.NearbyCategory
import com.example.finalproject_pemrogramanmobile.data.model.NearbyPlace
import com.example.finalproject_pemrogramanmobile.data.model.RoutePoint
import com.example.finalproject_pemrogramanmobile.data.model.RouteStep
import com.example.finalproject_pemrogramanmobile.data.model.WeatherBrief
import com.example.finalproject_pemrogramanmobile.sensors.SensorMath
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

object NearbyPlacesClient {

    private val overpassEndpoints = listOf(
        "https://overpass-api.de/api/interpreter",
        "https://overpass.kumi.systems/api/interpreter"
    )

    private val osrmRouteBases = listOf(
        "https://router.project-osrm.org/route/v1/driving",
        "https://routing.openstreetmap.de/routed-car/route/v1/driving"
    )

    fun fetchNearbyPlaces(
        lat: Double,
        lon: Double,
        category: NearbyCategory,
        radiusMeters: Int = 4000
    ): Result<List<NearbyPlace>> {
        val queryFilter = when (category) {
            NearbyCategory.AUTO_REPAIR -> """
                nwr["shop"~"^(car_repair|motorcycle_repair|tyres)$"](around:$radiusMeters,$lat,$lon);
                nwr["amenity"="car_repair"](around:$radiusMeters,$lat,$lon);
            """.trimIndent()

            NearbyCategory.HARDWARE_STORE -> """
                nwr["shop"~"^(hardware|doityourself|trade)$"](around:$radiusMeters,$lat,$lon);
            """.trimIndent()

            NearbyCategory.GAS_STATION -> """
                nwr["amenity"="fuel"](around:$radiusMeters,$lat,$lon);
            """.trimIndent()
        }

        val overpassQuery = "[out:json][timeout:10];($queryFilter);out center 20;"
        var lastError: Exception? = null

        for (endpoint in overpassEndpoints) {
            try {
                val responseText = postOverpass(endpoint, overpassQuery)
                val parsed = parseOverpassJson(responseText, lat, lon, category)
                if (parsed.isNotEmpty()) {
                    return Result.success(parsed)
                }
            } catch (e: Exception) {
                lastError = e
            }
        }

        try {
            val photonResults = fetchFromPhotonFallback(lat, lon, category)
            if (photonResults.isNotEmpty() || lastError == null) {
                return Result.success(photonResults)
            }
        } catch (e: Exception) {
            if (lastError == null) lastError = e
        }

        return Result.failure(lastError ?: Exception("Unable to load nearby places"))
    }

    private fun postOverpass(endpoint: String, overpassQuery: String): String {
        val url = URL(endpoint)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 9000
            readTimeout = 12000
            doOutput = true
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
            setRequestProperty("User-Agent", "RelyGoAndroidApp/1.0")
        }
        val body = "data=${URLEncoder.encode(overpassQuery, "UTF-8")}"
        return try {
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode !in 200..299) {
                throw Exception("HTTP ${conn.responseCode}")
            }
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun fetchFromPhotonFallback(
        lat: Double,
        lon: Double,
        category: NearbyCategory
    ): List<NearbyPlace> {
        val queries = when (category) {
            NearbyCategory.AUTO_REPAIR -> listOf("auto repair", "bengkel")
            NearbyCategory.HARDWARE_STORE -> listOf("hardware store", "toko bangunan")
            NearbyCategory.GAS_STATION -> listOf("gas station", "spbu")
        }
        val combined = mutableListOf<NearbyPlace>()
        val seen = HashSet<String>()
        for (q in queries) {
            val encoded = URLEncoder.encode(q, "UTF-8")
            val url = URL("https://photon.komoot.io/api/?q=$encoded&lat=$lat&lon=$lon&limit=12")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 10000
                setRequestProperty("User-Agent", "RelyGoAndroidApp/1.0")
            }
            val text = try {
                if (conn.responseCode !in 200..299) continue
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } finally {
                conn.disconnect()
            }
            for (place in parsePhotonJson(text, lat, lon, category)) {
                val key = "${place.name.lowercase(Locale.US)}_${"%.4f".format(Locale.US, place.lat)}_${"%.4f".format(Locale.US, place.lon)}"
                if (seen.add(key)) {
                    combined.add(place)
                }
            }
        }
        return combined.sortedBy { it.distanceMeters }.take(15)
    }

    @Suppress("UNCHECKED_CAST")
    fun parseOverpassJson(
        responseText: String,
        originLat: Double,
        originLon: Double,
        category: NearbyCategory
    ): List<NearbyPlace> {
        val root = JsonMini.parseObject(responseText)
        val elements = root["elements"] as? List<*> ?: return emptyList()
        val seen = HashSet<String>()
        val results = mutableListOf<NearbyPlace>()
        val defaultName = defaultLabel(category)

        for (rawEl in elements) {
            val el = rawEl as? Map<*, *> ?: continue
            val tags = (el["tags"] as? Map<*, *>) ?: emptyMap<String, Any?>()
            val center = el["center"] as? Map<*, *>
            val pLat = (center?.get("lat") as? Number)?.toDouble()
                ?: (el["lat"] as? Number)?.toDouble()
                ?: Double.NaN
            val pLon = (center?.get("lon") as? Number)?.toDouble()
                ?: (el["lon"] as? Number)?.toDouble()
                ?: Double.NaN
            if (pLat.isNaN() || pLon.isNaN()) continue

            val name = (tags["name"] as? String)?.trim().orEmpty().ifEmpty { defaultName }
            val key = "${name.lowercase(Locale.US)}_${"%.4f".format(Locale.US, pLat)}_${"%.4f".format(Locale.US, pLon)}"
            if (!seen.add(key)) continue

            val street = (tags["addr:street"] as? String)?.trim().orEmpty()
            val city = (tags["addr:city"] as? String)?.trim().orEmpty()
            val address = listOf(street, city).filter { it.isNotEmpty() }.joinToString(", ")
            val dist = SensorMath.haversineDistanceMeters(originLat, originLon, pLat, pLon)

            results.add(
                NearbyPlace(
                    name = name,
                    categoryLabel = defaultName,
                    lat = pLat,
                    lon = pLon,
                    distanceMeters = dist,
                    addressHint = address
                )
            )
        }
        return results.sortedBy { it.distanceMeters }.take(15)
    }

    fun parsePhotonJson(
        responseText: String,
        originLat: Double,
        originLon: Double,
        category: NearbyCategory,
        maxDistanceMeters: Double = 25000.0
    ): List<NearbyPlace> {
        val root = JsonMini.parseObject(responseText)
        val features = root["features"] as? List<*> ?: return emptyList()
        val seen = HashSet<String>()
        val results = mutableListOf<NearbyPlace>()
        val defaultName = defaultLabel(category)

        for (rawFeat in features) {
            val feat = rawFeat as? Map<*, *> ?: continue
            val geom = feat["geometry"] as? Map<*, *> ?: continue
            val coords = geom["coordinates"] as? List<*> ?: continue
            if (coords.size < 2) continue
            val pLon = (coords[0] as? Number)?.toDouble() ?: Double.NaN
            val pLat = (coords[1] as? Number)?.toDouble() ?: Double.NaN
            if (pLat.isNaN() || pLon.isNaN()) continue

            val dist = SensorMath.haversineDistanceMeters(originLat, originLon, pLat, pLon)
            if (dist > maxDistanceMeters) continue

            val props = (feat["properties"] as? Map<*, *>) ?: emptyMap<String, Any?>()
            val name = (props["name"] as? String)?.trim().orEmpty().ifEmpty { defaultName }
            val key = "${name.lowercase(Locale.US)}_${"%.4f".format(Locale.US, pLat)}_${"%.4f".format(Locale.US, pLon)}"
            if (!seen.add(key)) continue

            val street = (props["street"] as? String)?.trim().orEmpty()
            val city = (props["city"] as? String)?.trim().orEmpty()
            val address = listOf(street, city).filter { it.isNotEmpty() }.joinToString(", ")

            results.add(
                NearbyPlace(
                    name = name,
                    categoryLabel = defaultName,
                    lat = pLat,
                    lon = pLon,
                    distanceMeters = dist,
                    addressHint = address
                )
            )
        }
        return results.sortedBy { it.distanceMeters }.take(15)
    }

    private fun defaultLabel(category: NearbyCategory): String = when (category) {
        NearbyCategory.AUTO_REPAIR -> "Auto Repair"
        NearbyCategory.HARDWARE_STORE -> "Hardware Store"
        NearbyCategory.GAS_STATION -> "Gas Station"
    }

    fun fetchWeatherBrief(lat: Double, lon: Double): WeatherBrief? {
        return try {
            val url = URL(
                "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
            }
            val response = try {
                if (conn.responseCode !in 200..299) return null
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } finally {
                conn.disconnect()
            }
            val current = JSONObject(response).optJSONObject("current") ?: return null
            val temp = current.optDouble("temperature_2m", Double.NaN)
            val code = current.optInt("weather_code", 0)
            if (temp.isNaN()) return null
            val raining = code in 51..99
            WeatherBrief(tempCelsius = temp, weatherCode = code, isRaining = raining)
        } catch (_: Exception) {
            null
        }
    }

    fun fetchRoute(
        originLat: Double,
        originLon: Double,
        destLat: Double,
        destLon: Double,
        destName: String,
        language: AppLanguage
    ): NavigationRoute {
        val oLat = "%.6f".format(Locale.US, originLat)
        val oLon = "%.6f".format(Locale.US, originLon)
        val dLat = "%.6f".format(Locale.US, destLat)
        val dLon = "%.6f".format(Locale.US, destLon)

        for (base in osrmRouteBases) {
            try {
                val url = URL("$base/$oLon,$oLat;$dLon,$dLat?overview=full&geometries=geojson&steps=true")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 10000
                    setRequestProperty("User-Agent", "RelyGoAndroidApp/1.0")
                }
                val responseText = try {
                    if (conn.responseCode !in 200..299) continue
                    conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                } finally {
                    conn.disconnect()
                }
                val parsed = parseOsrmRouteJson(responseText, language)
                if (parsed != null && parsed.points.size >= 2) {
                    return parsed
                }
            } catch (_: Exception) {
            }
        }
        return buildFallbackRoute(originLat, originLon, destLat, destLon, destName, language)
    }

    fun parseOsrmRouteJson(
        responseText: String,
        language: AppLanguage
    ): NavigationRoute? {
        val root = runCatching { JsonMini.parseObject(responseText) }.getOrNull() ?: return null
        val routes = root["routes"] as? List<*> ?: return null
        val route = routes.firstOrNull() as? Map<*, *> ?: return null

        val totalDistance = (route["distance"] as? Number)?.toDouble() ?: 0.0
        val totalDuration = (route["duration"] as? Number)?.toDouble() ?: 0.0

        val geometry = route["geometry"] as? Map<*, *> ?: return null
        val rawCoords = geometry["coordinates"] as? List<*> ?: return null
        val points = ArrayList<RoutePoint>(rawCoords.size)
        for (rawPt in rawCoords) {
            val pair = rawPt as? List<*> ?: continue
            if (pair.size < 2) continue
            val lon = (pair[0] as? Number)?.toDouble() ?: continue
            val lat = (pair[1] as? Number)?.toDouble() ?: continue
            if (!lat.isNaN() && !lon.isNaN()) {
                points.add(RoutePoint(lat = lat, lon = lon))
            }
        }
        if (points.size < 2) return null

        val steps = ArrayList<RouteStep>()
        val legs = route["legs"] as? List<*> ?: emptyList<Any?>()
        for (rawLeg in legs) {
            val leg = rawLeg as? Map<*, *> ?: continue
            val rawSteps = leg["steps"] as? List<*> ?: continue
            for (rawStep in rawSteps) {
                val st = rawStep as? Map<*, *> ?: continue
                val stepDist = (st["distance"] as? Number)?.toDouble() ?: 0.0
                val roadName = (st["name"] as? String)?.trim().orEmpty()
                val maneuver = st["maneuver"] as? Map<*, *> ?: emptyMap<String, Any?>()
                val type = (maneuver["type"] as? String)?.trim().orEmpty().lowercase(Locale.US)
                val modifier = (maneuver["modifier"] as? String)?.trim().orEmpty().lowercase(Locale.US)
                val loc = maneuver["location"] as? List<*>
                val sLon = (loc?.getOrNull(0) as? Number)?.toDouble() ?: points.first().lon
                val sLat = (loc?.getOrNull(1) as? Number)?.toDouble() ?: points.first().lat
                val instruction = formatManeuverInstruction(type, modifier, roadName, language)

                val prev = steps.lastOrNull()
                val isDuplicateZero = prev != null &&
                    prev.instruction == instruction &&
                    prev.maneuverType == type &&
                    stepDist < 1.0
                if (!isDuplicateZero) {
                    steps.add(
                        RouteStep(
                            instruction = instruction,
                            maneuverType = type,
                            modifier = modifier,
                            distanceMeters = stepDist,
                            lat = sLat,
                            lon = sLon
                        )
                    )
                }
            }
        }

        if (steps.isEmpty()) {
            val startPt = points.first()
            val endPt = points.last()
            steps.add(
                RouteStep(
                    instruction = formatManeuverInstruction("depart", "straight", "", language),
                    maneuverType = "depart",
                    modifier = "straight",
                    distanceMeters = totalDistance,
                    lat = startPt.lat,
                    lon = startPt.lon
                )
            )
            steps.add(
                RouteStep(
                    instruction = formatManeuverInstruction("arrive", "", "", language),
                    maneuverType = "arrive",
                    modifier = "",
                    distanceMeters = 0.0,
                    lat = endPt.lat,
                    lon = endPt.lon
                )
            )
        }

        return NavigationRoute(
            points = points,
            steps = steps,
            totalDistanceMeters = totalDistance,
            totalDurationSeconds = totalDuration,
            isStraightLineFallback = false
        )
    }

    fun formatManeuverInstruction(
        type: String,
        modifier: String,
        roadName: String,
        language: AppLanguage
    ): String {
        val cleanRoad = roadName.trim()
        val isId = language == AppLanguage.INDONESIAN
        if (type == "arrive") {
            return if (isId) "Tiba di tujuan" else "Arrive at destination"
        }
        val baseAction = when {
            type == "depart" -> if (isId) "Mulai berkendara" else "Start driving"
            type == "roundabout" || type == "rotary" -> {
                if (isId) "Masuk bundaran" else "Enter the roundabout"
            }
            modifier == "uturn" -> if (isId) "Putar balik" else "Make a U-turn"
            modifier == "left" || modifier == "sharp left" -> {
                if (isId) "Belok kiri" else "Turn left"
            }
            modifier == "slight left" -> {
                if (isId) "Ambil jalur kiri" else "Keep slightly left"
            }
            modifier == "right" || modifier == "sharp right" -> {
                if (isId) "Belok kanan" else "Turn right"
            }
            modifier == "slight right" -> {
                if (isId) "Ambil jalur kanan" else "Keep slightly right"
            }
            else -> if (isId) "Lanjutkan lurus" else "Continue straight"
        }
        if (cleanRoad.isEmpty()) return baseAction
        val connector = when {
            type == "depart" && isId -> "di"
            type == "depart" -> "on"
            isId -> "ke"
            else -> "onto"
        }
        return "$baseAction $connector $cleanRoad"
    }

    fun buildFallbackRoute(
        originLat: Double,
        originLon: Double,
        destLat: Double,
        destLon: Double,
        destName: String,
        language: AppLanguage
    ): NavigationRoute {
        val dist = SensorMath.haversineDistanceMeters(originLat, originLon, destLat, destLon)
        val estSeconds = (dist / 8.33).coerceAtLeast(60.0)
        val isId = language == AppLanguage.INDONESIAN
        val departText = if (isId) "Menuju $destName" else "Head toward $destName"
        val arriveText = if (isId) "Tiba di $destName" else "Arrive at $destName"
        return NavigationRoute(
            points = listOf(RoutePoint(originLat, originLon), RoutePoint(destLat, destLon)),
            steps = listOf(
                RouteStep(
                    instruction = departText,
                    maneuverType = "depart",
                    modifier = "straight",
                    distanceMeters = dist,
                    lat = originLat,
                    lon = originLon
                ),
                RouteStep(
                    instruction = arriveText,
                    maneuverType = "arrive",
                    modifier = "",
                    distanceMeters = 0.0,
                    lat = destLat,
                    lon = destLon
                )
            ),
            totalDistanceMeters = dist,
            totalDurationSeconds = estSeconds,
            isStraightLineFallback = true
        )
    }
}
