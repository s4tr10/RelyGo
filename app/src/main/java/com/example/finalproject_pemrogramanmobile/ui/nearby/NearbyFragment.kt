package com.example.finalproject_pemrogramanmobile.ui.nearby

import android.Manifest
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.PathInterpolator
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.local.AppPreferences
import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.data.model.NavigationRoute
import com.example.finalproject_pemrogramanmobile.data.model.NearbyCategory
import com.example.finalproject_pemrogramanmobile.data.model.NearbyPlace
import com.example.finalproject_pemrogramanmobile.data.model.RouteStep
import com.example.finalproject_pemrogramanmobile.databinding.FragmentNearbyBinding
import com.example.finalproject_pemrogramanmobile.databinding.ItemRouteStepBinding
import com.example.finalproject_pemrogramanmobile.network.NearbyPlacesClient
import com.example.finalproject_pemrogramanmobile.sensors.SensorMath
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress
import java.util.Locale
import kotlin.math.roundToInt

class NearbyFragment : Fragment(), LocationListener {

    private var _binding: FragmentNearbyBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: NearbyAdapter
    private var locationManager: LocationManager? = null
    private var currentLat: Double? = null
    private var currentLon: Double? = null
    private var selectedCategory = NearbyCategory.AUTO_REPAIR

    private var isNavigationMode = false
    private var navProgress = 0f
    private var navAnimator: ValueAnimator? = null
    private var slotLeft = 0
    private var slotTop = 0
    private var slotWidth = 0
    private var slotHeight = 0

    private var activeDestination: NearbyPlace? = null
    private var activeRoute: NavigationRoute? = null
    private var activeStepIndex = 0
    private var routeRequestToken = 0
    private var placesRequestToken = 0
    private var lastAutoRerouteMs = 0L
    private var followUserGps = true
    private var voiceEnabled = false
    private var stepsExpanded = false
    private var hasArrived = false

    private var mapPageReady = false
    private val pendingMapJs = mutableListOf<String>()

    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val fluidExpandEase = PathInterpolator(0.16f, 1f, 0.3f, 1f)
    private val fluidCollapseEase = PathInterpolator(0.22f, 1f, 0.36f, 1f)

    private val navBackCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            if (isNavigationMode) {
                exitNavigationMode()
            } else {
                isEnabled = false
                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
        }
    }

    private val locationPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        renderPermissionState(granted)
        if (granted) {
            fetchGpsAndLoad()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNearbyBinding.inflate(inflater, container, false)
        return binding.root
    }

    @SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        locationManager = requireContext().getSystemService(Context.LOCATION_SERVICE) as LocationManager

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, navBackCallback)

        adapter = NearbyAdapter(
            onDirectionsClick = { place -> enterNavigationMode(place) },
            onCardClick = { place ->
                val escaped = NearbyMapHelper.escapeJsString(place.name)
                runMapJs(
                    String.format(
                        Locale.US,
                        "if(window.focusPin)window.focusPin(%.6f,%.6f,'%s');",
                        place.lat,
                        place.lon,
                        escaped
                    )
                )
            }
        )
        binding.rvNearby.layoutManager = LinearLayoutManager(requireContext())
        binding.rvNearby.adapter = adapter

        binding.webNearbyMap.apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.blockNetworkImage = false
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            val baseUa = settings.userAgentString ?: "Mozilla/5.0 (Linux; Android 14)"
            settings.userAgentString = "$baseUa RelyGo/1.0"
            addJavascriptInterface(
                object {
                    @JavascriptInterface
                    fun onUserPan() {
                        activity?.runOnUiThread {
                            if (isAdded && _binding != null && isNavigationMode && followUserGps) {
                                followUserGps = false
                                updateRecenterTint()
                            }
                        }
                    }
                },
                MAP_JS_BRIDGE_NAME
            )
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    mapPageReady = true
                    flushPendingMapJs()
                }
            }
            setOnTouchListener { v, _ ->
                v.parent?.requestDisallowInterceptTouchEvent(true)
                false
            }
        }

        val slotSyncListener = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            if (!isNavigationMode && navAnimator?.isRunning != true && navProgress <= 0.001f) {
                syncMapToSlot()
            }
        }
        binding.mapSlotPlaceholder.addOnLayoutChangeListener(slotSyncListener)
        binding.boxNearbyMain.addOnLayoutChangeListener(slotSyncListener)

        binding.btnGrantLocation.setOnClickListener { requestLocationPermissions() }
        binding.chipGroupNearby.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedCategory = when (checkedIds.firstOrNull()) {
                R.id.chipHardware -> NearbyCategory.HARDWARE_STORE
                R.id.chipGas -> NearbyCategory.GAS_STATION
                else -> NearbyCategory.AUTO_REPAIR
            }
            loadNearbyPlaces()
        }
        binding.btnNearbyRetry.setOnClickListener {
            val lat = currentLat
            val lon = currentLon
            if (lat != null && lon != null) {
                loadNearbyPlaces()
                loadWeather(lat, lon)
            } else {
                fetchGpsAndLoad()
            }
        }
        binding.btnNearbyMapsFallback.setOnClickListener { openMapsSearchFallback() }
        binding.btnRefreshNearby.attachApplePress(scaleDown = 0.94f)
        binding.btnRefreshNearby.setOnClickListener { btn ->
            if (!AppleMotion.isReducedMotion(requireContext())) {
                btn.animate().rotationBy(360f).setDuration(420L).start()
            }
            if (hasLocationPermission()) {
                val lm = locationManager
                val gpsLoc = runCatching { lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER) }.getOrNull()
                val netLoc = runCatching { lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) }.getOrNull()
                val passiveLoc = runCatching { lm?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER) }.getOrNull()
                val best = listOfNotNull(gpsLoc, netLoc, passiveLoc).maxByOrNull { it.time }
                if (best != null) {
                    currentLat = best.latitude
                    currentLon = best.longitude
                    renderMap(best.latitude, best.longitude, emptyList())
                    loadNearbyPlaces()
                    loadWeather(best.latitude, best.longitude)
                    requestGpsUpdates(5000L, 15f)
                } else {
                    fetchGpsAndLoad()
                }
            }
        }
        binding.btnShareLocation.setOnClickListener { shareCurrentCoordinates() }

        setupNavigationHudControls()

        val granted = hasLocationPermission()
        renderPermissionState(granted)
        if (granted) {
            fetchGpsAndLoad()
            animateStaggerEntrance(
                binding.cardGpsStatus,
                binding.scrollNearbyChips,
                binding.cardNearbyMap,
                binding.boxNearbyListArea
            )
        }
    }

    private fun setupNavigationHudControls() {
        binding.btnNavClose.attachApplePress(0.94f)
        binding.btnNavEnd.attachApplePress(0.96f)
        binding.btnNavRecenter.attachApplePress(0.94f)
        binding.btnNavVoice.attachApplePress(0.94f)
        binding.btnNavReroute.attachApplePress(0.94f)
        binding.btnNavExternalMaps.attachApplePress(0.96f)
        binding.btnNavStepsToggle.attachApplePress(0.97f)

        binding.btnNavClose.setOnClickListener { exitNavigationMode() }
        binding.btnNavEnd.setOnClickListener { exitNavigationMode() }
        binding.btnNavRecenter.setOnClickListener {
            followUserGps = true
            updateRecenterTint()
            runMapJs("if(window.recenterOnUser)window.recenterOnUser();")
        }
        binding.btnNavVoice.setOnClickListener {
            voiceEnabled = !voiceEnabled
            updateVoiceTint()
            if (voiceEnabled) {
                initTtsAndSpeakCurrent()
            } else {
                tts?.stop()
            }
        }
        binding.btnNavReroute.setOnClickListener { view ->
            val dest = activeDestination ?: return@setOnClickListener
            if (!AppleMotion.isReducedMotion(requireContext())) {
                view.animate().rotationBy(360f).setDuration(420L).start()
            }
            requestRouteForDestination(dest, isRecalculate = true)
        }
        binding.btnNavExternalMaps.setOnClickListener {
            val dest = activeDestination ?: return@setOnClickListener
            openDestinationInExternalMaps(dest)
        }
        binding.btnNavZoomIn.setOnClickListener {
            runMapJs("if(window.zoomBy)window.zoomBy(1);")
        }
        binding.btnNavZoomOut.setOnClickListener {
            runMapJs("if(window.zoomBy)window.zoomBy(-1);")
        }
        binding.btnNavPrevStep.setOnClickListener { previewStep(-1) }
        binding.btnNavNextStep.setOnClickListener { previewStep(1) }
        binding.btnNavStepsToggle.setOnClickListener {
            stepsExpanded = !stepsExpanded
            renderStepsDrawerVisibility()
        }
        updateRecenterTint()
        updateVoiceTint()
    }

    override fun onResume() {
        super.onResume()
        binding.webNearbyMap.onResume()
        if (hasLocationPermission()) {
            val minTime = if (isNavigationMode) 2000L else 5000L
            val minDist = if (isNavigationMode) 5f else 15f
            requestGpsUpdates(minTime, minDist)
        }
    }

    override fun onPause() {
        super.onPause()
        binding.webNearbyMap.onPause()
        try {
            locationManager?.removeUpdates(this)
        } catch (_: Exception) {
        }
    }

    private fun hasFineLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun hasLocationPermission(): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return hasFineLocationPermission() || coarse
    }

    private fun requestLocationPermissions() {
        locationPermLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    private fun renderPermissionState(granted: Boolean) {
        binding.boxNearbyPermission.visibility = if (granted) View.GONE else View.VISIBLE
        binding.boxNearbyMain.visibility = if (granted) View.VISIBLE else View.GONE
    }

    @SuppressLint("MissingPermission")
    private fun fetchGpsAndLoad() {
        if (!hasLocationPermission()) return
        val lm = locationManager ?: return

        val gpsLoc = runCatching { lm.getLastKnownLocation(LocationManager.GPS_PROVIDER) }.getOrNull()
        val netLoc = runCatching { lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) }.getOrNull()
        val passiveLoc = runCatching { lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER) }.getOrNull()
        val best = listOfNotNull(gpsLoc, netLoc, passiveLoc).maxByOrNull { it.time }

        if (best != null) {
            applyLocation(best)
        } else {
            binding.tvGpsCoords.setText(R.string.nearby_no_gps_yet)
            showStateMessage(getString(R.string.nearby_no_gps_yet))
        }

        requestGpsUpdates(5000L, 15f)
    }

    @SuppressLint("MissingPermission")
    private fun requestGpsUpdates(minTimeMs: Long, minDistMeters: Float) {
        if (!hasLocationPermission()) return
        val lm = locationManager ?: return
        runCatching { lm.removeUpdates(this) }
        if (hasFineLocationPermission()) {
            runCatching {
                if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, minTimeMs, minDistMeters, this)
                }
            }
        }
        runCatching {
            if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, minTimeMs, minDistMeters, this)
            }
        }
        runCatching {
            if (lm.isProviderEnabled(LocationManager.PASSIVE_PROVIDER)) {
                lm.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, minTimeMs, minDistMeters, this)
            }
        }
    }

    override fun onLocationChanged(location: Location) {
        applyLocation(location)
    }

    @Deprecated("Deprecated in Java")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

    private fun applyLocation(location: Location) {
        val needsReload = currentLat == null
        currentLat = location.latitude
        currentLon = location.longitude
        if (_binding != null) {
            binding.tvGpsCoords.setText(R.string.nearby_location_ready)
        }
        if (needsReload) {
            renderMap(location.latitude, location.longitude, emptyList())
            loadNearbyPlaces()
            loadWeather(location.latitude, location.longitude)
            return
        }
        if (isNavigationMode && _binding != null) {
            runMapJs(
                String.format(
                    Locale.US,
                    "if(window.updateUserPosition)window.updateUserPosition(%.6f,%.6f,%s);",
                    location.latitude,
                    location.longitude,
                    if (followUserGps) "true" else "false"
                )
            )
            updateLiveNavigationProgress(location.latitude, location.longitude)
        } else if (_binding != null) {
            runMapJs(
                String.format(
                    Locale.US,
                    "if(window.updateUserPosition)window.updateUserPosition(%.6f,%.6f,false);",
                    location.latitude,
                    location.longitude
                )
            )
        }
    }

    private fun loadWeather(lat: Double, lon: Double) {
        Thread {
            val brief = NearbyPlacesClient.fetchWeatherBrief(lat, lon) ?: return@Thread
            activity?.runOnUiThread {
                if (!isAdded || _binding == null) return@runOnUiThread
                val condition = if (brief.isRaining) {
                    getString(R.string.nearby_weather_rain)
                } else {
                    getString(R.string.nearby_weather_clear)
                }
                binding.tvWeatherBrief.text = getString(
                    R.string.nearby_weather_fmt,
                    brief.tempCelsius,
                    condition
                )
                binding.tvWeatherBrief.visibility = View.VISIBLE
            }
        }.start()
    }

    private fun loadNearbyPlaces() {
        val lat = currentLat
        val lon = currentLon
        if (lat == null || lon == null) {
            showStateMessage(getString(R.string.nearby_no_gps_yet))
            return
        }

        binding.boxNearbyLoading.visibility = View.VISIBLE
        binding.rvNearby.visibility = View.GONE
        binding.boxNearbyState.visibility = View.GONE

        val category = selectedCategory
        val token = ++placesRequestToken
        Thread {
            val result = NearbyPlacesClient.fetchNearbyPlaces(lat, lon, category)
            activity?.runOnUiThread {
                if (!isAdded || _binding == null || token != placesRequestToken || category != selectedCategory) {
                    return@runOnUiThread
                }
                binding.boxNearbyLoading.visibility = View.GONE
                result.onSuccess { list ->
                    if (!isNavigationMode) {
                        renderMap(lat, lon, list)
                    }
                    if (list.isEmpty()) {
                        showStateMessage(getString(R.string.nearby_empty))
                    } else {
                        binding.boxNearbyState.visibility = View.GONE
                        binding.rvNearby.visibility = View.VISIBLE
                        adapter.submitList(list)
                    }
                }.onFailure {
                    if (!isNavigationMode) {
                        renderMap(lat, lon, emptyList())
                    }
                    showStateMessage(getString(R.string.nearby_error_offline))
                }
            }
        }.start()
    }

    private fun isDarkModeActive(): Boolean {
        val mode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return mode == Configuration.UI_MODE_NIGHT_YES
    }

    private fun renderMap(centerLat: Double, centerLon: Double, places: List<NearbyPlace>) {
        if (_binding == null) return
        pendingMapJs.clear()
        mapPageReady = false
        val html = NearbyMapHelper.buildMapHtml(
            userLat = centerLat,
            userLon = centerLon,
            places = places,
            darkMode = isDarkModeActive()
        )
        binding.webNearbyMap.loadDataWithBaseURL(
            "https://relygo.app/",
            html,
            "text/html",
            "UTF-8",
            null
        )
    }

    private fun runMapJs(script: String) {
        if (_binding == null) return
        if (mapPageReady) {
            binding.webNearbyMap.evaluateJavascript(script, null)
        } else {
            pendingMapJs.add(script)
        }
    }

    private fun flushPendingMapJs() {
        if (_binding == null || pendingMapJs.isEmpty()) return
        val queued = pendingMapJs.toList()
        pendingMapJs.clear()
        for (script in queued) {
            binding.webNearbyMap.evaluateJavascript(script, null)
        }
    }

    private fun enterNavigationMode(place: NearbyPlace) {
        if (_binding == null) return
        binding.cardNearbyMap.animate().cancel()
        binding.cardNearbyMap.alpha = 1f
        binding.cardNearbyMap.translationY = 0f
        captureSlotBounds()

        isNavigationMode = true
        activeDestination = place
        activeRoute = null
        navBackCallback.isEnabled = true

        binding.tvNavDestination.text = place.name
        binding.ivNavManeuver.setImageResource(R.drawable.ic_nav_straight)
        binding.tvNavStepDistance.text = formatDistance(place.distanceMeters)
        binding.tvNavStepInstruction.text = getString(R.string.nav_calculating)

        requestGpsUpdates(2000L, 5f)
        animateNavigationTransition(expand = true)
        requestRouteForDestination(place, isRecalculate = false)
    }

    private fun requestRouteForDestination(place: NearbyPlace, isRecalculate: Boolean) {
        if (_binding == null) return
        activeStepIndex = 0
        followUserGps = true
        stepsExpanded = false
        hasArrived = false

        updateRecenterTint()
        binding.tvNavCalculatingLabel.setText(
            if (isRecalculate) R.string.nav_recalculating else R.string.nav_calculating
        )
        binding.boxNavCalculating.visibility = View.VISIBLE
        binding.boxNavMetrics.visibility = View.GONE
        binding.tvNavFallbackBadge.visibility = View.GONE
        binding.btnNavStepsToggle.visibility = View.GONE
        binding.scrollNavSteps.visibility = View.GONE
        binding.tvNavStepCounter.visibility = View.GONE

        val originLat = currentLat ?: place.lat
        val originLon = currentLon ?: place.lon
        val lang = AppPreferences(requireContext()).language
        val token = ++routeRequestToken

        Thread {
            val route = NearbyPlacesClient.fetchRoute(
                originLat = originLat,
                originLon = originLon,
                destLat = place.lat,
                destLon = place.lon,
                destName = place.name,
                language = lang
            )
            activity?.runOnUiThread {
                if (!isAdded || _binding == null || !isNavigationMode || token != routeRequestToken) {
                    return@runOnUiThread
                }
                applyFetchedRoute(place, route)
            }
        }.start()
    }

    private fun applyFetchedRoute(place: NearbyPlace, route: NavigationRoute) {
        activeRoute = route
        activeStepIndex = 0
        binding.boxNavCalculating.visibility = View.GONE
        binding.boxNavMetrics.visibility = View.VISIBLE
        binding.tvNavFallbackBadge.visibility =
            if (route.isStraightLineFallback) View.VISIBLE else View.GONE

        binding.tvNavEta.text = formatEta(route.totalDurationSeconds)
        binding.tvNavDistance.text = formatDistance(route.totalDistanceMeters)

        populateRouteSteps(route.steps)
        binding.btnNavStepsToggle.visibility = if (route.steps.isNotEmpty()) View.VISIBLE else View.GONE
        renderStepsDrawerVisibility()
        renderBannerStep(0)

        val ptsJson = NearbyMapHelper.buildRoutePointsJson(route.points)
        val escapedName = NearbyMapHelper.escapeJsString(place.name)
        val js = String.format(
            Locale.US,
            "if(window.setRoute)window.setRoute(%s,%.6f,%.6f,'%s',%s);",
            ptsJson,
            place.lat,
            place.lon,
            escapedName,
            if (route.isStraightLineFallback) "true" else "false"
        )
        runMapJs(js)
        binding.cardNavSheet.post { updateWebNavPadding() }

        if (voiceEnabled && route.steps.isNotEmpty()) {
            speakText(route.steps[0].instruction)
        }
    }

    private fun exitNavigationMode() {
        if (!isNavigationMode && navProgress <= 0.001f) return
        isNavigationMode = false
        navBackCallback.isEnabled = false
        routeRequestToken++
        activeRoute = null
        activeDestination = null
        stepsExpanded = false
        tts?.stop()

        requestGpsUpdates(5000L, 15f)
        runMapJs("if(window.setNavMode)window.setNavMode(false,0,0);if(window.clearRoute)window.clearRoute();")
        animateNavigationTransition(expand = false)
    }

    private fun captureSlotBounds() {
        val density = resources.displayMetrics.density
        val placeholder = binding.mapSlotPlaceholder
        if (placeholder.width > 0 && placeholder.height > 0) {
            slotLeft = placeholder.left
            slotTop = placeholder.top
            slotWidth = placeholder.width
            slotHeight = placeholder.height
        } else {
            val side = (16f * density).roundToInt()
            slotLeft = side
            slotTop = (144f * density).roundToInt()
            slotWidth = (binding.boxNearbyMain.width - side * 2).coerceAtLeast(1)
            slotHeight = (196f * density).roundToInt()
        }
    }

    private fun syncMapToSlot() {
        if (_binding == null) return
        val placeholder = binding.mapSlotPlaceholder
        if (placeholder.width <= 0 || placeholder.height <= 0) return
        val lp = binding.cardNearbyMap.layoutParams as FrameLayout.LayoutParams
        val changed = lp.width != placeholder.width ||
            lp.height != placeholder.height ||
            lp.leftMargin != placeholder.left ||
            lp.topMargin != placeholder.top
        if (changed) {
            lp.width = placeholder.width
            lp.height = placeholder.height
            lp.leftMargin = placeholder.left
            lp.topMargin = placeholder.top
            lp.rightMargin = 0
            binding.cardNearbyMap.layoutParams = lp
        }
        binding.cardNearbyMap.radius = dp(22f)
    }

    private fun animateNavigationTransition(expand: Boolean) {
        navAnimator?.cancel()
        val target = if (expand) 1f else 0f
        if (AppleMotion.isReducedMotion(requireContext())) {
            applyNavigationFrame(target)
            if (expand) {
                binding.cardNavSheet.post { updateWebNavPadding() }
            }
            return
        }
        navAnimator = ValueAnimator.ofFloat(navProgress, target).apply {
            duration = if (expand) 520L else 440L
            interpolator = if (expand) fluidExpandEase else fluidCollapseEase
            addUpdateListener { anim ->
                if (_binding == null) return@addUpdateListener
                applyNavigationFrame(anim.animatedValue as Float)
            }
            start()
        }
        if (expand) {
            binding.cardNavSheet.postDelayed({
                if (_binding != null && isNavigationMode) {
                    updateWebNavPadding()
                }
            }, 340L)
        }
    }

    private fun applyNavigationFrame(rawProgress: Float) {
        val f = rawProgress.coerceIn(0f, 1f)
        navProgress = f

        (activity as? MainActivity)?.applyImmersiveChromeProgress(f)

        val browseAlpha = (1f - f * 2.1f).coerceIn(0f, 1f)
        binding.cardGpsStatus.alpha = browseAlpha
        binding.cardGpsStatus.translationY = -dp(24f) * f
        binding.scrollNearbyChips.alpha = browseAlpha
        binding.scrollNearbyChips.translationY = -dp(16f) * f
        binding.boxNearbyListArea.alpha = browseAlpha
        binding.boxNearbyListArea.translationY = dp(44f) * f
        binding.boxNearbyBrowse.visibility = if (f >= 0.999f) View.INVISIBLE else View.VISIBLE

        val containerW = binding.boxNearbyMain.width
        val containerH = binding.boxNearbyMain.height
        if (containerW > 0 && containerH > 0 && slotWidth > 0 && slotHeight > 0) {
            val lp = binding.cardNearbyMap.layoutParams as FrameLayout.LayoutParams
            if (f >= 0.999f) {
                lp.width = FrameLayout.LayoutParams.MATCH_PARENT
                lp.height = FrameLayout.LayoutParams.MATCH_PARENT
                lp.leftMargin = 0
                lp.topMargin = 0
                lp.rightMargin = 0
            } else {
                lp.width = lerpInt(slotWidth, containerW, f)
                lp.height = lerpInt(slotHeight, containerH, f)
                lp.leftMargin = lerpInt(slotLeft, 0, f)
                lp.topMargin = lerpInt(slotTop, 0, f)
                lp.rightMargin = 0
            }
            binding.cardNearbyMap.layoutParams = lp
        }
        binding.cardNearbyMap.radius = dp(22f) * (1f - f)

        if (f > 0.25f) {
            val hudF = ((f - 0.35f) / 0.65f).coerceIn(0f, 1f)
            binding.cardNavBanner.visibility = View.VISIBLE
            binding.boxNavFloatingActions.visibility = View.VISIBLE
            binding.cardNavSheet.visibility = View.VISIBLE

            binding.cardNavBanner.alpha = hudF
            binding.cardNavBanner.translationY = -dp(28f) * (1f - hudF)

            binding.boxNavFloatingActions.alpha = hudF
            binding.boxNavFloatingActions.translationX = dp(20f) * (1f - hudF)

            binding.cardNavSheet.alpha = hudF
            binding.cardNavSheet.translationY = dp(52f) * (1f - hudF)
        } else {
            binding.cardNavBanner.visibility = View.GONE
            binding.boxNavFloatingActions.visibility = View.GONE
            binding.cardNavSheet.visibility = View.GONE
        }

        if (f <= 0.001f) {
            syncMapToSlot()
        }
    }

    private fun updateWebNavPadding() {
        if (_binding == null || !isNavigationMode) return
        val density = resources.displayMetrics.density.coerceAtLeast(1f)
        val bannerBottom = if (binding.cardNavBanner.height > 0) {
            binding.cardNavBanner.bottom / density
        } else {
            116f
        }
        val sheetHeight = if (binding.cardNavSheet.height > 0) {
            (binding.boxNearbyMain.height - binding.cardNavSheet.top) / density
        } else {
            190f
        }
        runMapJs(
            String.format(
                Locale.US,
                "if(window.setNavMode)window.setNavMode(true,%.0f,%.0f);",
                bannerBottom + 8f,
                sheetHeight + 8f
            )
        )
    }

    private fun updateLiveNavigationProgress(userLat: Double, userLon: Double) {
        val route = activeRoute ?: return
        val dest = activeDestination ?: return
        val directDestMeters = SensorMath.haversineDistanceMeters(userLat, userLon, dest.lat, dest.lon)
        val remainingMeters = if (!route.isStraightLineFallback && route.points.size >= 2) {
            NearbyMapHelper.computeRemainingRouteMeters(userLat, userLon, route.points)
        } else {
            directDestMeters
        }

        binding.tvNavDistance.text = formatDistance(remainingMeters)
        val estRatio = if (route.totalDistanceMeters > 10.0) {
            (remainingMeters / route.totalDistanceMeters).coerceIn(0.05, 1.5)
        } else {
            1.0
        }
        binding.tvNavEta.text = formatEta(route.totalDurationSeconds * estRatio)

        if (directDestMeters <= 35.0 && !hasArrived) {
            hasArrived = true
            binding.ivNavManeuver.setImageResource(R.drawable.ic_check)
            binding.tvNavStepDistance.text = getString(R.string.nav_arrived_title)
            binding.tvNavStepInstruction.text = getString(R.string.nav_arrived_body_fmt, dest.name)
            if (voiceEnabled) {
                speakText(getString(R.string.nav_arrived_body_fmt, dest.name))
            }
            return
        }

        if (!route.isStraightLineFallback && !hasArrived && route.points.size >= 2) {
            val offRouteMeters = NearbyMapHelper.distanceToRouteMeters(userLat, userLon, route.points)
            val nowMs = SystemClock.elapsedRealtime()
            if (offRouteMeters > 90.0 && nowMs - lastAutoRerouteMs >= 15_000L) {
                lastAutoRerouteMs = nowMs
                Toast.makeText(requireContext(), R.string.nav_off_route_rerouting, Toast.LENGTH_SHORT).show()
                requestRouteForDestination(dest, isRecalculate = true)
                return
            }
        }

        val steps = route.steps
        if (steps.isNotEmpty()) {
            val nextIdx = NearbyMapHelper.findBestStepIndex(userLat, userLon, steps, activeStepIndex)
            if (nextIdx != activeStepIndex) {
                activeStepIndex = nextIdx
                renderBannerStep(activeStepIndex)
                if (voiceEnabled) {
                    speakText(steps[activeStepIndex].instruction)
                }
            }
            if (!hasArrived) {
                val liveStepDist = if (activeStepIndex < steps.lastIndex) {
                    val target = steps[activeStepIndex + 1]
                    SensorMath.haversineDistanceMeters(userLat, userLon, target.lat, target.lon)
                } else {
                    directDestMeters
                }
                binding.tvNavStepDistance.text = formatDistance(liveStepDist)
            }
        }
    }

    private fun populateRouteSteps(steps: List<RouteStep>) {
        binding.boxNavStepsContainer.removeAllViews()
        val inflater = LayoutInflater.from(requireContext())
        steps.forEachIndexed { index, step ->
            val rowBinding = ItemRouteStepBinding.inflate(inflater, binding.boxNavStepsContainer, false)
            rowBinding.ivRouteStepIcon.setImageResource(maneuverIconRes(step))
            rowBinding.tvRouteStepInstruction.text = step.instruction
            rowBinding.tvRouteStepDist.text = if (step.distanceMeters >= 1.0) {
                formatDistance(step.distanceMeters)
            } else {
                ""
            }
            rowBinding.root.setOnClickListener {
                activeStepIndex = index
                followUserGps = false
                updateRecenterTint()
                renderBannerStep(index)
                focusCoordinate(step.lat, step.lon)
                if (voiceEnabled) {
                    speakText(step.instruction)
                }
            }
            binding.boxNavStepsContainer.addView(rowBinding.root)
        }
    }

    private fun renderStepsDrawerVisibility() {
        val count = activeRoute?.steps?.size ?: 0
        binding.scrollNavSteps.visibility = if (stepsExpanded && count > 0) View.VISIBLE else View.GONE
        binding.btnNavStepsToggle.text = if (stepsExpanded) {
            getString(R.string.nav_steps_hide)
        } else {
            getString(R.string.nav_steps_show_fmt, count)
        }
        binding.cardNavSheet.post { updateWebNavPadding() }
    }

    private fun previewStep(delta: Int) {
        val steps = activeRoute?.steps ?: return
        if (steps.isEmpty()) return
        val nextIdx = (activeStepIndex + delta).coerceIn(0, steps.lastIndex)
        activeStepIndex = nextIdx
        followUserGps = false
        updateRecenterTint()
        renderBannerStep(nextIdx)
        val step = steps[nextIdx]
        focusCoordinate(step.lat, step.lon)
        if (voiceEnabled) {
            speakText(step.instruction)
        }
    }

    private fun renderBannerStep(index: Int) {
        val steps = activeRoute?.steps ?: return
        if (index !in steps.indices) return
        val step = steps[index]
        binding.ivNavManeuver.setImageResource(maneuverIconRes(step))
        binding.tvNavStepDistance.text = if (step.distanceMeters >= 1.0) {
            formatDistance(step.distanceMeters)
        } else {
            getString(R.string.nav_arrived_title)
        }
        binding.tvNavStepInstruction.text = step.instruction
        binding.tvNavStepCounter.text = getString(R.string.nav_step_counter_fmt, index + 1, steps.size)
        binding.tvNavStepCounter.visibility = View.VISIBLE
        binding.btnNavPrevStep.alpha = if (index > 0) 1f else 0.35f
        binding.btnNavNextStep.alpha = if (index < steps.lastIndex) 1f else 0.35f
    }

    private fun focusCoordinate(lat: Double, lon: Double) {
        runMapJs(
            String.format(
                Locale.US,
                "if(window.focusPin)window.focusPin(%.6f,%.6f,'');",
                lat,
                lon
            )
        )
    }

    private fun maneuverIconRes(step: RouteStep): Int {
        if (step.maneuverType == "arrive") return R.drawable.ic_location
        return when {
            step.modifier.contains("uturn") -> R.drawable.ic_nav_uturn
            step.modifier.contains("left") -> R.drawable.ic_nav_left
            step.modifier.contains("right") -> R.drawable.ic_nav_right
            else -> R.drawable.ic_nav_straight
        }
    }

    private fun updateRecenterTint() {
        val colorRes = if (followUserGps) R.color.rely_brand_accent else R.color.rely_text_primary
        ImageViewCompat.setImageTintList(
            binding.btnNavRecenter,
            ColorStateList.valueOf(ContextCompat.getColor(requireContext(), colorRes))
        )
    }

    private fun updateVoiceTint() {
        val colorRes = if (voiceEnabled) R.color.rely_brand_accent else R.color.rely_text_primary
        ImageViewCompat.setImageTintList(
            binding.btnNavVoice,
            ColorStateList.valueOf(ContextCompat.getColor(requireContext(), colorRes))
        )
    }

    private fun initTtsAndSpeakCurrent() {
        if (tts != null) {
            val step = activeRoute?.steps?.getOrNull(activeStepIndex)
            if (step != null && ttsReady) speakText(step.instruction)
            return
        }
        tts = TextToSpeech(requireContext().applicationContext) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (!ttsReady) return@TextToSpeech
            val lang = if (isAdded) {
                AppPreferences(requireContext()).language
            } else {
                AppLanguage.ENGLISH
            }
            val locale = if (lang == AppLanguage.INDONESIAN) Locale.forLanguageTag("id-ID") else Locale.US
            tts?.language = locale
            if (voiceEnabled && isAdded && _binding != null) {
                activeRoute?.steps?.getOrNull(activeStepIndex)?.let { speakText(it.instruction) }
            }
        }
    }

    private fun speakText(text: String) {
        if (!voiceEnabled || !ttsReady) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "nav_step")
    }

    private fun formatDistance(meters: Double): String {
        return if (meters < 1000.0) {
            "${meters.roundToInt()} m"
        } else {
            String.format(Locale.US, "%.1f km", meters / 1000.0)
        }
    }

    private fun formatEta(seconds: Double): String {
        val mins = (seconds / 60.0).roundToInt().coerceAtLeast(1)
        return if (mins >= 60) {
            getString(R.string.nav_eta_hour_min_fmt, mins / 60, mins % 60)
        } else {
            getString(R.string.nav_eta_min_fmt, mins)
        }
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density

    private fun lerpInt(start: Int, end: Int, t: Float): Int {
        return (start + (end - start) * t).roundToInt()
    }

    private fun showStateMessage(msg: String) {
        binding.rvNearby.visibility = View.GONE
        binding.boxNearbyLoading.visibility = View.GONE
        binding.boxNearbyState.visibility = View.VISIBLE
        binding.tvNearbyStateMsg.text = msg
    }

    private fun launchExternalIntentSafely(intent: Intent): Boolean {
        return try {
            startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    private fun openMapsSearchFallback() {
        val isId = (activity as? MainActivity)?.prefs?.language == AppLanguage.INDONESIAN
        val query = when (selectedCategory) {
            NearbyCategory.AUTO_REPAIR -> if (isId) "bengkel mobil" else "auto repair"
            NearbyCategory.HARDWARE_STORE -> if (isId) "toko bangunan" else "hardware store"
            NearbyCategory.GAS_STATION -> if (isId) "SPBU" else "gas station"
        }
        val lat = currentLat
        val lon = currentLon
        val geoUri = if (lat != null && lon != null) {
            Uri.parse("geo:$lat,$lon?q=${Uri.encode(query)}")
        } else {
            Uri.parse("geo:0,0?q=${Uri.encode(query)}")
        }
        if (launchExternalIntentSafely(Intent(Intent.ACTION_VIEW, geoUri))) return

        val webUrl = if (lat != null && lon != null) {
            "https://www.google.com/maps/search/${Uri.encode(query)}/@$lat,$lon,14z"
        } else {
            "https://www.google.com/maps/search/${Uri.encode(query)}"
        }
        if (!launchExternalIntentSafely(Intent(Intent.ACTION_VIEW, Uri.parse(webUrl)))) {
            Toast.makeText(requireContext(), R.string.nearby_no_maps_app, Toast.LENGTH_SHORT).show()
        }
    }

    private fun openDestinationInExternalMaps(place: NearbyPlace) {
        val navIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("google.navigation:q=${place.lat},${place.lon}")
        )
        if (launchExternalIntentSafely(navIntent)) return

        val geoIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("geo:${place.lat},${place.lon}?q=${place.lat},${place.lon}(${Uri.encode(place.name)})")
        )
        if (launchExternalIntentSafely(geoIntent)) return

        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${place.lat},${place.lon}")
        )
        if (!launchExternalIntentSafely(webIntent)) {
            Toast.makeText(requireContext(), R.string.nearby_no_maps_app, Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareCurrentCoordinates() {
        val lat = currentLat
        val lon = currentLon
        val text = if (lat != null && lon != null) {
            getString(R.string.nearby_share_message, lat, lon)
        } else {
            getString(R.string.nearby_no_gps_yet)
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, getString(R.string.nearby_share_location)))
    }

    override fun onDestroyView() {
        navAnimator?.cancel()
        navAnimator = null
        val wasNavigating = isNavigationMode || navProgress > 0f
        isNavigationMode = false
        navProgress = 0f
        followUserGps = true
        navBackCallback.isEnabled = false
        if (wasNavigating) {
            (activity as? MainActivity)?.resetImmersiveChrome()
        }
        tts?.stop()
        tts?.shutdown()
        tts = null
        ttsReady = false

        val webView: WebView = binding.webNearbyMap
        webView.removeJavascriptInterface(MAP_JS_BRIDGE_NAME)
        webView.stopLoading()
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.destroy()
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val MAP_JS_BRIDGE_NAME = "RelyMapBridge"
    }
}
