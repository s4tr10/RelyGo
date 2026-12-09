package com.example.finalproject_pemrogramanmobile

import android.animation.Animator
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.finalproject_pemrogramanmobile.data.local.AppPreferences
import com.example.finalproject_pemrogramanmobile.data.local.LocaleHelper
import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.data.model.PointActionType
import com.example.finalproject_pemrogramanmobile.data.model.SensorToolType
import com.example.finalproject_pemrogramanmobile.data.model.SlopeToolMode
import com.example.finalproject_pemrogramanmobile.databinding.ActivityMainBinding
import com.example.finalproject_pemrogramanmobile.notifications.ReminderNotificationHelper
import com.example.finalproject_pemrogramanmobile.sensors.WorkLightEngine
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion
import com.example.finalproject_pemrogramanmobile.ui.guides.AllGuidesFragment
import com.example.finalproject_pemrogramanmobile.ui.guides.GuideCompleteFragment
import com.example.finalproject_pemrogramanmobile.ui.guides.GuideOverviewFragment
import com.example.finalproject_pemrogramanmobile.ui.guides.GuidesFragment
import com.example.finalproject_pemrogramanmobile.ui.guides.GuideStepFragment
import com.example.finalproject_pemrogramanmobile.ui.mentor.MentorFragment
import com.example.finalproject_pemrogramanmobile.ui.nearby.NearbyFragment
import com.example.finalproject_pemrogramanmobile.ui.onboarding.AuthFragment
import com.example.finalproject_pemrogramanmobile.ui.onboarding.LanguageSelectFragment
import com.example.finalproject_pemrogramanmobile.ui.profile.ActivityLogFragment
import com.example.finalproject_pemrogramanmobile.ui.profile.PrideLogFragment
import com.example.finalproject_pemrogramanmobile.ui.profile.ProfileFragment
import com.example.finalproject_pemrogramanmobile.ui.profile.RemindersFragment
import com.example.finalproject_pemrogramanmobile.ui.profile.SettingsFragment
import com.example.finalproject_pemrogramanmobile.ui.tools.SlopeLevelFragment
import com.example.finalproject_pemrogramanmobile.ui.tools.SoundCheckFragment
import com.example.finalproject_pemrogramanmobile.ui.tools.ToolsFragment
import com.example.finalproject_pemrogramanmobile.ui.tools.WallScannerFragment
import com.example.finalproject_pemrogramanmobile.ui.tools.WaveControlFragment
import com.example.finalproject_pemrogramanmobile.ui.tools.WorkLightFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    lateinit var prefs: AppPreferences
        private set

    private var suppressTabListener = false
    private var cachedTopBarHeight = 0
    private var cachedBottomNavHeight = 0
    private var shouldShowBottomNav = false
    private var immersiveChromeActive = false
    private var imeVisibleNow = false
    private var launchSplashAnimator: Animator? = null

    companion object {
        private var hasPlayedLaunchSplash = false
    }

    override fun attachBaseContext(newBase: Context) {
        val localPrefs = AppPreferences(newBase)
        val wrapped = LocaleHelper.wrapContext(newBase, localPrefs.language)
        super.attachBaseContext(wrapped)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        prefs = AppPreferences(this)
        prefs.applyThemeMode()
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            splashScreen.setOnExitAnimationListener { splashScreenView ->
                splashScreenView.remove()
            }
        }
        enableEdgeToEdge()
        val isDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        applySystemBarAppearance(darkCanvas = isDark)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            val imeVisible = insets.isVisible(WindowInsetsCompat.Type.ime()) && ime.bottom > systemBars.bottom
            imeVisibleNow = imeVisible
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                maxOf(systemBars.bottom, ime.bottom)
            )
            if (!immersiveChromeActive && shouldShowBottomNav) {
                binding.bottomNav.visibility = if (imeVisible) View.GONE else View.VISIBLE
            }
            insets
        }

        binding.btnTopBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            if (suppressTabListener) return@setOnItemSelectedListener true
            when (item.itemId) {
                R.id.nav_guides -> switchRootTab(GuidesFragment())
                R.id.nav_tools -> switchRootTab(ToolsFragment())
                R.id.nav_mentor -> switchRootTab(MentorFragment.newInstance(null, fromGuideStep = false))
                R.id.nav_nearby -> switchRootTab(NearbyFragment())
                R.id.nav_profile -> switchRootTab(ProfileFragment())
                else -> false
            }
        }

        supportFragmentManager.addOnBackStackChangedListener {
            syncChromeWithTopFragment()
        }

        if (savedInstanceState == null) {
            ReminderNotificationHelper.ensureChannel(this)
            ReminderNotificationHelper.rescheduleAll(this)
            if (!prefs.hasSelectedLanguage) {
                showRootOnboarding(LanguageSelectFragment())
            } else if (!prefs.isLoggedIn) {
                showRootOnboarding(AuthFragment())
            } else {
                prefs.recordDailyCheckIn(getString(R.string.points_reason_daily))
                switchRootTab(GuidesFragment())
                handleNotificationIntent(intent)
            }
        } else {
            syncChromeWithTopFragment()
        }

        if (savedInstanceState == null && !hasPlayedLaunchSplash) {
            hasPlayedLaunchSplash = true
            applySystemBarAppearance(darkCanvas = true)
            launchSplashAnimator = AppleMotion.playBouncyLaunchSplash(
                overlay = binding.splashOverlay,
                logo = binding.ivSplashLogo,
                onExitStart = {
                    if (!isDestroyed && !isFinishing) {
                        applySystemBarAppearance(darkCanvas = isDark)
                    }
                },
                onFinished = {
                    launchSplashAnimator = null
                }
            )
        } else {
            binding.splashOverlay.visibility = View.GONE
        }
    }

    private fun applySystemBarAppearance(darkCanvas: Boolean) {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = !darkCanvas
            isAppearanceLightNavigationBars = !darkCanvas
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(incoming: Intent?) {
        val openReminders = incoming?.getBooleanExtra(
            ReminderNotificationHelper.EXTRA_OPEN_REMINDERS,
            false
        ) == true
        if (openReminders && prefs.isLoggedIn) {
            incoming?.removeExtra(ReminderNotificationHelper.EXTRA_OPEN_REMINDERS)
            val current = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
            if (current !is RemindersFragment) {
                openReminders()
            }
        }
    }

    private fun showRootOnboarding(fragment: Fragment) {
        if (!supportFragmentManager.isStateSaved) {
            supportFragmentManager.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commitNow()
            fragment.view?.let { AppleMotion.animateSmoothFadeIn(it) }
        } else {
            supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commitAllowingStateLoss()
        }
        syncChromeFor(fragment)
    }

    private fun switchRootTab(fragment: Fragment): Boolean {
        if (!supportFragmentManager.isStateSaved) {
            supportFragmentManager.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commitNow()
            fragment.view?.let { AppleMotion.animateSmoothFadeIn(it) }
        } else {
            supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commitAllowingStateLoss()
        }
        syncChromeFor(fragment)
        return true
    }

    private fun pushFragment(fragment: Fragment, backStackName: String) {
        if (supportFragmentManager.isStateSaved) return
        val backCount = supportFragmentManager.backStackEntryCount
        if (backCount > 0 &&
            supportFragmentManager.getBackStackEntryAt(backCount - 1).name == backStackName
        ) {
            return
        }
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.apple_slide_in_right,
                R.anim.apple_slide_out_left,
                R.anim.apple_slide_in_left,
                R.anim.apple_slide_out_right
            )
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(backStackName)
            .commit()
        syncChromeFor(fragment)
    }

    fun openLanguageSelect() {
        val current = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
        if (current is AuthFragment) {
            pushFragment(LanguageSelectFragment(), "language_select")
        } else {
            showRootOnboarding(LanguageSelectFragment())
        }
    }

    fun onLanguageChosen(language: AppLanguage) {
        val changed = prefs.language != language
        prefs.language = language
        prefs.hasSelectedLanguage = true
        LocaleHelper.applyAppLanguage(language)
        showRootOnboarding(AuthFragment())
        if (changed) {
            recreate()
        }
    }

    fun onAuthCompleted() {
        ReminderNotificationHelper.rescheduleAll(this)
        prefs.recordDailyCheckIn(getString(R.string.points_reason_daily))
        returnToGuidesHome()
    }

    fun onLoggedOut() {
        ReminderNotificationHelper.cancelAllForCurrentUser(this)
        prefs.logout()
        showRootOnboarding(AuthFragment())
    }

    fun openAllGuides() {
        pushFragment(AllGuidesFragment(), "all_guides")
    }

    fun openActivityLog() {
        pushFragment(ActivityLogFragment(), "activity_log")
    }

    fun openGuideOverview(guideId: String) {
        pushFragment(GuideOverviewFragment.newInstance(guideId), "overview_$guideId")
    }

    fun openGuideSteps(guideId: String) {
        pushFragment(GuideStepFragment.newInstance(guideId), "steps_$guideId")
    }

    fun openGuideComplete(guideId: String) {
        pushFragment(GuideCompleteFragment.newInstance(guideId), "complete_$guideId")
    }

    fun returnToGuidesHome() {
        suppressTabListener = true
        binding.bottomNav.selectedItemId = R.id.nav_guides
        suppressTabListener = false
        switchRootTab(GuidesFragment())
    }

    fun openTool(
        type: SensorToolType,
        fromGuideStep: Boolean = false,
        slopeMode: SlopeToolMode = SlopeToolMode.ROAD_SLOPE
    ) {
        val titleRes = when (type) {
            SensorToolType.SLOPE_LEVEL -> R.string.tool_slope_title
            SensorToolType.WALL_SCANNER -> R.string.tool_wall_title
            SensorToolType.WORK_LIGHT -> R.string.tool_light_title
            SensorToolType.SOUND_CHECK -> R.string.tool_sound_title
            SensorToolType.WAVE_CONTROL -> R.string.tool_wave_title
        }
        prefs.awardPoints(
            type = PointActionType.TOOL_USED,
            dedupKey = "tool_${type.name}",
            label = getString(R.string.points_reason_tool_fmt, getString(titleRes))
        )

        val fragment: Fragment = when (type) {
            SensorToolType.SLOPE_LEVEL -> SlopeLevelFragment.newInstance(fromGuideStep, slopeMode)
            SensorToolType.WALL_SCANNER -> WallScannerFragment.newInstance(fromGuideStep)
            SensorToolType.WORK_LIGHT -> WorkLightFragment.newInstance(fromGuideStep)
            SensorToolType.SOUND_CHECK -> SoundCheckFragment.newInstance(fromGuideStep)
            SensorToolType.WAVE_CONTROL -> WaveControlFragment.newInstance(fromGuideStep)
        }
        pushFragment(fragment, "tool_${type.name}")
    }

    fun openMentorWithContext(contextPrompt: String?) {
        pushFragment(
            MentorFragment.newInstance(contextPrompt, fromGuideStep = true),
            "mentor_help"
        )
    }

    fun openNearbyFromMentor() {
        suppressTabListener = true
        binding.bottomNav.selectedItemId = R.id.nav_nearby
        suppressTabListener = false
        switchRootTab(NearbyFragment())
    }

    fun openProfile() {
        val current = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
        if (current is ProfileFragment) return
        suppressTabListener = true
        binding.bottomNav.selectedItemId = R.id.nav_profile
        suppressTabListener = false
        switchRootTab(ProfileFragment())
    }

    fun openPrideLog() {
        pushFragment(PrideLogFragment(), "pride_log")
    }

    fun openReminders() {
        pushFragment(RemindersFragment(), "reminders")
    }

    fun openSettings() {
        pushFragment(SettingsFragment(), "settings")
    }

    fun applyLanguageAndReload(language: AppLanguage) {
        prefs.language = language
        LocaleHelper.applyAppLanguage(language)
        recreate()
    }

    fun applyThemeAndReload(mode: String) {
        prefs.themeMode = mode
        prefs.applyThemeMode()
        recreate()
    }

    fun setTopBarTitle(title: String) {
        binding.tvTopTitle.text = title
    }

    fun setTopBarAction(iconRes: Int, contentDesc: String, onClick: () -> Unit) {
        binding.btnTopAction.setImageResource(iconRes)
        binding.btnTopAction.contentDescription = contentDesc
        binding.btnTopAction.visibility = View.VISIBLE
        binding.btnTopAction.setOnClickListener { onClick() }
    }

    fun setTopBarTextAction(
        label: String,
        isDestructive: Boolean = false,
        onClick: () -> Unit
    ) {
        val colorRes = if (isDestructive) R.color.rely_status_danger else R.color.rely_brand_accent
        binding.btnTopTextAction.setTextColor(ContextCompat.getColor(this, colorRes))
        binding.btnTopTextAction.text = label
        binding.btnTopTextAction.visibility = View.VISIBLE
        binding.btnTopTextAction.setOnClickListener { onClick() }
    }

    fun clearTopBarActions() {
        binding.btnTopAction.visibility = View.GONE
        binding.btnTopAction.setOnClickListener(null)
        binding.btnTopTextAction.visibility = View.GONE
        binding.btnTopTextAction.setOnClickListener(null)
    }

    private fun syncChromeWithTopFragment() {
        val current = supportFragmentManager.findFragmentById(R.id.fragmentContainer) ?: return
        syncChromeFor(current)
    }

    private fun syncChromeFor(current: Fragment) {
        clearTopBarActions()
        when (current) {
            is LanguageSelectFragment, is AuthFragment -> updateChrome(
                showTopBar = false,
                showBack = false,
                showBottomNav = false,
                title = getString(R.string.app_name)
            )
            is GuidesFragment -> updateChrome(
                showTopBar = false,
                showBack = false,
                showBottomNav = true,
                title = getString(R.string.nav_home)
            )
            is ProfileFragment -> updateChrome(
                showTopBar = false,
                showBack = false,
                showBottomNav = true,
                title = getString(R.string.profile_title)
            )
            is ToolsFragment -> updateChrome(
                showTopBar = true,
                showBack = false,
                showBottomNav = true,
                title = getString(R.string.tools_title)
            )
            is MentorFragment -> {
                val fromStep = current.isOpenedFromGuideStep()
                updateChrome(
                    showTopBar = true,
                    showBack = fromStep,
                    showBottomNav = !fromStep,
                    title = getString(R.string.nav_mentor)
                )
            }
            is NearbyFragment -> updateChrome(
                showTopBar = true,
                showBack = false,
                showBottomNav = true,
                title = getString(R.string.nav_nearby)
            )
            is AllGuidesFragment -> updateChrome(
                showTopBar = true,
                showBack = true,
                showBottomNav = false,
                title = getString(R.string.all_guides_title)
            )
            is ActivityLogFragment -> updateChrome(
                showTopBar = true,
                showBack = true,
                showBottomNav = false,
                title = getString(R.string.activity_title)
            )
            is GuideOverviewFragment -> updateChrome(
                showTopBar = true,
                showBack = true,
                showBottomNav = false,
                title = getString(R.string.nav_guides)
            )
            is GuideStepFragment -> updateChrome(
                showTopBar = true,
                showBack = true,
                showBottomNav = false,
                title = getString(R.string.nav_guides)
            )
            is GuideCompleteFragment -> updateChrome(
                showTopBar = false,
                showBack = false,
                showBottomNav = false,
                title = getString(R.string.app_name)
            )
            is SlopeLevelFragment -> updateChrome(
                showTopBar = true,
                showBack = true,
                showBottomNav = false,
                title = getString(R.string.tool_slope_title)
            )
            is WallScannerFragment -> updateChrome(
                showTopBar = true,
                showBack = true,
                showBottomNav = false,
                title = getString(R.string.tool_wall_title)
            )
            is WorkLightFragment -> updateChrome(
                showTopBar = true,
                showBack = true,
                showBottomNav = false,
                title = getString(R.string.tool_light_title)
            )
            is SoundCheckFragment -> updateChrome(
                showTopBar = true,
                showBack = true,
                showBottomNav = false,
                title = getString(R.string.tool_sound_title)
            )
            is WaveControlFragment -> updateChrome(
                showTopBar = true,
                showBack = true,
                showBottomNav = false,
                title = getString(R.string.tool_wave_title)
            )
            is PrideLogFragment -> updateChrome(
                showTopBar = true,
                showBack = true,
                showBottomNav = false,
                title = getString(R.string.profile_pride_heading)
            )
            is RemindersFragment -> updateChrome(
                showTopBar = true,
                showBack = true,
                showBottomNav = false,
                title = getString(R.string.profile_reminders_heading)
            )
            is SettingsFragment -> updateChrome(
                showTopBar = true,
                showBack = true,
                showBottomNav = false,
                title = getString(R.string.profile_settings_heading)
            )
        }
    }

    fun applyImmersiveChromeProgress(progress: Float) {
        val p = progress.coerceIn(0f, 1f)
        immersiveChromeActive = p > 0.001f
        val density = resources.displayMetrics.density
        if (binding.topBar.height > 0) cachedTopBarHeight = binding.topBar.height
        if (binding.bottomNav.height > 0) cachedBottomNavHeight = binding.bottomNav.height
        val topH = if (cachedTopBarHeight > 0) cachedTopBarHeight else (64f * density).toInt()
        val botH = if (cachedBottomNavHeight > 0) cachedBottomNavHeight else (80f * density).toInt()

        val topLp = binding.topBar.layoutParams as ViewGroup.MarginLayoutParams
        val botLp = binding.bottomNav.layoutParams as ViewGroup.MarginLayoutParams

        if (p >= 0.999f) {
            binding.topBar.visibility = View.GONE
            binding.topBar.alpha = 0f
            topLp.topMargin = 0
            binding.bottomNav.visibility = View.GONE
            binding.bottomNav.alpha = 0f
            botLp.bottomMargin = 0
        } else {
            val fadeAlpha = (1f - p * 1.35f).coerceIn(0f, 1f)
            binding.topBar.visibility = View.VISIBLE
            binding.topBar.alpha = fadeAlpha
            topLp.topMargin = -(topH * p).toInt()
            binding.bottomNav.visibility = View.VISIBLE
            binding.bottomNav.alpha = fadeAlpha
            botLp.bottomMargin = -(botH * p).toInt()
        }
        binding.topBar.layoutParams = topLp
        binding.bottomNav.layoutParams = botLp
    }

    fun resetImmersiveChrome() {
        immersiveChromeActive = false
        syncChromeWithTopFragment()
    }

    private fun updateChrome(
        showTopBar: Boolean,
        showBack: Boolean,
        showBottomNav: Boolean,
        title: String
    ) {
        immersiveChromeActive = false
        shouldShowBottomNav = showBottomNav
        val topLp = binding.topBar.layoutParams as ViewGroup.MarginLayoutParams
        if (topLp.topMargin != 0) {
            topLp.topMargin = 0
            binding.topBar.layoutParams = topLp
        }
        binding.topBar.alpha = 1f
        binding.topBar.visibility = if (showTopBar) View.VISIBLE else View.GONE

        binding.btnTopBack.visibility = if (showBack) View.VISIBLE else View.GONE
        binding.tvTopTitle.text = title

        val botLp = binding.bottomNav.layoutParams as ViewGroup.MarginLayoutParams
        if (botLp.bottomMargin != 0) {
            botLp.bottomMargin = 0
            binding.bottomNav.layoutParams = botLp
        }
        binding.bottomNav.alpha = 1f
        binding.bottomNav.visibility = if (showBottomNav && !imeVisibleNow) View.VISIBLE else View.GONE
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            WorkLightEngine.turnOffTorchIfActive(this)
        }
    }

    override fun onDestroy() {
        launchSplashAnimator?.cancel()
        launchSplashAnimator = null
        super.onDestroy()
    }
}
