package com.example.finalproject_pemrogramanmobile

import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.data.model.NearbyCategory
import com.example.finalproject_pemrogramanmobile.data.model.NearbyPlace
import com.example.finalproject_pemrogramanmobile.data.model.RoutePoint
import com.example.finalproject_pemrogramanmobile.data.model.RouteStep
import com.example.finalproject_pemrogramanmobile.network.NearbyPlacesClient
import com.example.finalproject_pemrogramanmobile.ui.nearby.NearbyMapHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NearbyPlacesParserTest {

    @Test
    fun parsesOverpassNodesAndWaysSortedByDistanceAndDeduplicated() {
        val json = """
            {
              "elements": [
                {
                  "type": "node",
                  "lat": -6.2100,
                  "lon": 106.8200,
                  "tags": { "name": "Far Hardware", "addr:street": "Jl. Sudirman" }
                },
                {
                  "type": "way",
                  "center": { "lat": -6.2010, "lon": 106.8170 },
                  "tags": { "name": "Near Hardware", "addr:street": "Jl. Thamrin", "addr:city": "Jakarta" }
                },
                {
                  "type": "node",
                  "lat": -6.2010,
                  "lon": 106.8170,
                  "tags": { "name": "Near Hardware" }
                }
              ]
            }
        """.trimIndent()

        val places = NearbyPlacesClient.parseOverpassJson(
            responseText = json,
            originLat = -6.2000,
            originLon = 106.8166,
            category = NearbyCategory.HARDWARE_STORE
        )

        assertEquals(2, places.size)
        assertEquals("Near Hardware", places[0].name)
        assertEquals("Jl. Thamrin, Jakarta", places[0].addressHint)
        assertEquals("Far Hardware", places[1].name)
        assertTrue(places[0].distanceMeters < places[1].distanceMeters)
    }

    @Test
    fun parsesPhotonGeoJsonAndFiltersBeyondRadius() {
        val json = """
            {
              "features": [
                {
                  "geometry": { "coordinates": [106.8180, -6.2020] },
                  "properties": { "name": "Bengkel Jaya", "street": "Jl. Melati", "city": "Jakarta" }
                },
                {
                  "geometry": { "coordinates": [107.6000, -6.9000] },
                  "properties": { "name": "Too Far Workshop" }
                }
              ]
            }
        """.trimIndent()

        val places = NearbyPlacesClient.parsePhotonJson(
            responseText = json,
            originLat = -6.2000,
            originLon = 106.8166,
            category = NearbyCategory.AUTO_REPAIR,
            maxDistanceMeters = 25000.0
        )

        assertEquals(1, places.size)
        assertEquals("Bengkel Jaya", places[0].name)
        assertEquals(-6.2020, places[0].lat, 0.0001)
        assertEquals(106.8180, places[0].lon, 0.0001)
    }

    @Test
    fun computesMapZoomAndCenterToKeepNearestPlaceVisible() {
        assertEquals(14, NearbyMapHelper.computeInitialZoom(null))
        assertEquals(14, NearbyMapHelper.computeInitialZoom(500.0))
        assertEquals(11, NearbyMapHelper.computeInitialZoom(6000.0))
        assertEquals(9, NearbyMapHelper.computeInitialZoom(18000.0))

        val userCenter = NearbyMapHelper.computeInitialCenter(-6.2000, 106.8166, null)
        assertEquals(-6.2000, userCenter.first, 0.0001)
        assertEquals(106.8166, userCenter.second, 0.0001)

        val place6Km = NearbyPlace(
            name = "Shell Gas Station",
            categoryLabel = "Gas Station",
            lat = -6.2500,
            lon = 106.8500,
            distanceMeters = 6000.0,
            addressHint = "Jl. Sudirman"
        )
        val midpoint = NearbyMapHelper.computeInitialCenter(-6.2000, 106.8166, place6Km)
        assertEquals(-6.2250, midpoint.first, 0.0001)
        assertEquals(106.8333, midpoint.second, 0.0001)
    }

    @Test
    fun buildsMapHtmlWithEsriTilesAndNoCartoDependency() {
        val place = NearbyPlace(
            name = "Bengkel \"Maju\"",
            categoryLabel = "Auto Repair",
            lat = -6.2400,
            lon = 106.8400,
            distanceMeters = 6000.0,
            addressHint = "Jl. Melati"
        )
        val html = NearbyMapHelper.buildMapHtml(-6.2000, 106.8166, listOf(place))

        assertTrue(html.contains("server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/"))
        assertTrue(html.contains("World_Topo_Map/MapServer/tile/"))
        assertTrue(html.contains("tile.openstreetmap.org/"))
        assertTrue(html.contains("+zm+'/'+ty+'/'+tx"))
        assertFalse(html.contains("cartocdn"))
        assertTrue(html.contains("Bengkel \\\"Maju\\\""))
    }

    @Test
    fun parsesOsrmRouteGeoJsonWithBilingualManeuvers() {
        val osrmJson = """
            {
              "code": "Ok",
              "routes": [
                {
                  "distance": 1420.5,
                  "duration": 185.0,
                  "geometry": {
                    "type": "LineString",
                    "coordinates": [
                      [106.8166, -6.2000],
                      [106.8200, -6.2010],
                      [106.8240, -6.1980]
                    ]
                  },
                  "legs": [
                    {
                      "steps": [
                        {
                          "distance": 320.0,
                          "name": "Jl. Sudirman",
                          "maneuver": { "type": "depart", "modifier": "straight", "location": [106.8166, -6.2000] }
                        },
                        {
                          "distance": 650.0,
                          "name": "Jl. Thamrin",
                          "maneuver": { "type": "turn", "modifier": "right", "location": [106.8200, -6.2010] }
                        },
                        {
                          "distance": 450.5,
                          "name": "Jl. Kebon Kacang",
                          "maneuver": { "type": "roundabout", "modifier": "left", "location": [106.8220, -6.1995] }
                        },
                        {
                          "distance": 0.0,
                          "name": "Jl. Kebon Kacang",
                          "maneuver": { "type": "arrive", "modifier": "", "location": [106.8240, -6.1980] }
                        }
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val idRoute = NearbyPlacesClient.parseOsrmRouteJson(osrmJson, AppLanguage.INDONESIAN)
        assertNotNull(idRoute)
        idRoute!!
        assertFalse(idRoute.isStraightLineFallback)
        assertEquals(1420.5, idRoute.totalDistanceMeters, 0.01)
        assertEquals(185.0, idRoute.totalDurationSeconds, 0.01)
        assertEquals(3, idRoute.points.size)
        assertEquals(-6.2000, idRoute.points[0].lat, 0.0001)
        assertEquals(106.8166, idRoute.points[0].lon, 0.0001)
        assertEquals(4, idRoute.steps.size)
        assertEquals("Mulai berkendara di Jl. Sudirman", idRoute.steps[0].instruction)
        assertEquals("Belok kanan ke Jl. Thamrin", idRoute.steps[1].instruction)
        assertEquals("Masuk bundaran ke Jl. Kebon Kacang", idRoute.steps[2].instruction)
        assertEquals("Tiba di tujuan", idRoute.steps[3].instruction)

        val enRoute = NearbyPlacesClient.parseOsrmRouteJson(osrmJson, AppLanguage.ENGLISH)!!
        assertEquals("Start driving on Jl. Sudirman", enRoute.steps[0].instruction)
        assertEquals("Turn right onto Jl. Thamrin", enRoute.steps[1].instruction)
        assertEquals("Arrive at destination", enRoute.steps[3].instruction)
    }

    @Test
    fun buildsOfflineFallbackRouteWithHaversineDistance() {
        val fallback = NearbyPlacesClient.buildFallbackRoute(
            originLat = -6.2000,
            originLon = 106.8166,
            destLat = -6.2100,
            destLon = 106.8200,
            destName = "Bengkel Jaya",
            language = AppLanguage.INDONESIAN
        )

        assertTrue(fallback.isStraightLineFallback)
        assertEquals(2, fallback.points.size)
        assertEquals(2, fallback.steps.size)
        assertTrue(fallback.totalDistanceMeters > 1000.0)
        assertTrue(fallback.totalDurationSeconds >= 60.0)
        assertTrue(fallback.steps[0].instruction.contains("Bengkel Jaya"))
        assertTrue(fallback.steps[1].instruction.contains("Bengkel Jaya"))
    }

    @Test
    fun buildsMapHtmlWithLiveSvgRouteBridgeAndTilePool() {
        val html = NearbyMapHelper.buildMapHtml(-6.2000, 106.8166, emptyList())
        assertTrue(html.contains("id=\"routeSvg\""))
        assertTrue(html.contains("window.setRoute="))
        assertTrue(html.contains("window.updateUserPosition="))
        assertTrue(html.contains("window.clearRoute="))
        assertTrue(html.contains("window.setNavMode="))
        assertTrue(html.contains("activeTiles"))

        val routeJson = NearbyMapHelper.buildRoutePointsJson(
            listOf(RoutePoint(-6.2000, 106.8166), RoutePoint(-6.2100, 106.8200))
        )
        assertEquals("[[-6.200000,106.816600],[-6.210000,106.820000]]", routeJson)
    }

    @Test
    fun buildsDarkModeMapHtmlWithNightCanvasAndTileFilter() {
        val html = NearbyMapHelper.buildMapHtml(-6.2000, 106.8166, emptyList(), darkMode = true)
        assertTrue(html.contains("#121417"))
        assertTrue(html.contains("body.dark #tiles"))
        assertTrue(html.contains("<body class=\"dark\">"))
        assertTrue(html.contains("#3898FF"))
        assertFalse(html.contains("cartocdn"))
    }

    @Test
    fun computesOffRouteDistanceRemainingPolylineAndBestStep() {
        val polyline = listOf(
            RoutePoint(-6.2000, 106.8100),
            RoutePoint(-6.2000, 106.8200),
            RoutePoint(-6.2100, 106.8200)
        )
        // Point sitting right on midpoint of first segment
        val onRouteDist = NearbyMapHelper.distanceToRouteMeters(-6.2000, 106.8150, polyline)
        assertTrue("Expected near-zero on-route distance, got $onRouteDist", onRouteDist < 5.0)

        val remainingHalfway = NearbyMapHelper.computeRemainingRouteMeters(-6.2000, 106.8150, polyline)
        assertTrue("Expected ~1.67km remaining along L-route, got $remainingHalfway", remainingHalfway in 1550.0..1800.0)

        // ~220m north of the east-west segment
        val offRouteDist = NearbyMapHelper.distanceToRouteMeters(-6.1980, 106.8150, polyline)
        assertTrue("Expected >180m off-route distance, got $offRouteDist", offRouteDist in 180.0..260.0)

        val steps = listOf(
            RouteStep("Start", "depart", "straight", 500.0, -6.2000, 106.8100),
            RouteStep("Turn right", "turn", "right", 600.0, -6.2000, 106.8200),
            RouteStep("Arrive", "arrive", "", 0.0, -6.2100, 106.8200)
        )
        // User skipped step 1 and is already 15m from step 2
        val bestIdx = NearbyMapHelper.findBestStepIndex(-6.2099, 106.8200, steps, currentIndex = 0)
        assertEquals(2, bestIdx)
    }

    @Test
    fun buildsMapHtmlWithPinchZoomAndPanBridge() {
        val html = NearbyMapHelper.buildMapHtml(-6.2000, 106.8166, emptyList())
        assertTrue(html.contains("RelyMapBridge"))
        assertTrue(html.contains("pinchStartDist"))
        assertTrue(html.contains("pairDist"))
    }
}
