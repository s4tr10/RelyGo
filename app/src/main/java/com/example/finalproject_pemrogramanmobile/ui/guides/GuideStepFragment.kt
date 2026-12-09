package com.example.finalproject_pemrogramanmobile.ui.guides

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.PathInterpolator
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.local.GuideRepository
import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.data.model.GuideItem
import com.example.finalproject_pemrogramanmobile.data.model.SensorToolType
import com.example.finalproject_pemrogramanmobile.data.model.SlopeToolMode
import com.example.finalproject_pemrogramanmobile.data.model.StepVisualId
import com.example.finalproject_pemrogramanmobile.data.model.StepVisualRegistry
import com.example.finalproject_pemrogramanmobile.databinding.DialogStepImageZoomBinding
import com.example.finalproject_pemrogramanmobile.databinding.DialogWorkLightOfferBinding
import com.example.finalproject_pemrogramanmobile.databinding.FragmentGuideStepBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.finalproject_pemrogramanmobile.sensors.LightStatus
import com.example.finalproject_pemrogramanmobile.sensors.WaveControlEngine
import com.example.finalproject_pemrogramanmobile.sensors.WorkLightEngine
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress
import java.util.Locale

class GuideStepFragment : Fragment(), TextToSpeech.OnInitListener {

    private var _binding: FragmentGuideStepBinding? = null
    private val binding get() = _binding!!

    private var guide: GuideItem? = null
    private var stepIndex = 0
    private var tipExpanded = false
    private var currentVisualId: StepVisualId = StepVisualId.TIE_1_DRAPE
    private var zoomDialog: Dialog? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var isSpeaking = false

    private var waveEngine: WaveControlEngine? = null
    private var lightEngine: WorkLightEngine? = null
    private var lastLux = 0
    private var lastLightStatus = LightStatus.BRIGHT

    private var lightOfferDialog: AlertDialog? = null
    private var lightOfferBinding: DialogWorkLightOfferBinding? = null
    private val offeredLightStepNumbers = mutableSetOf<Int>()
    private var pendingLightOfferRunnable: Runnable? = null
    private var pendingDarkOfferRunnable: Runnable? = null
    private var waveRunningForPopupOnly = false
    private var resumedAtMs = 0L
    private var lightOfferShownAtMs = 0L

    private val appleEase = PathInterpolator(0.22f, 1f, 0.36f, 1f)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            stepIndex = savedInstanceState.getInt(KEY_STEP_INDEX, 0)
            tipExpanded = savedInstanceState.getBoolean(KEY_TIP_EXPANDED, false)
            savedInstanceState.getIntArray(KEY_OFFERED_LIGHT_STEPS)?.forEach {
                offeredLightStepNumbers.add(it)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGuideStepBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val guideId = requireArguments().getString(ARG_GUIDE_ID).orEmpty()
        guide = GuideRepository.getById(guideId)
        val loadedGuide = guide ?: return
        if (stepIndex !in loadedGuide.steps.indices) {
            stepIndex = 0
        }

        tts = TextToSpeech(requireContext().applicationContext, this)
        waveEngine = WaveControlEngine(requireContext().applicationContext)
        lightEngine = WorkLightEngine(requireContext().applicationContext)

        binding.btnStepPrev.attachApplePress(scaleDown = 0.98f)
        binding.btnStepNext.attachApplePress(scaleDown = 0.98f)
        binding.btnStepTool.attachApplePress(scaleDown = 0.98f)
        binding.cardStuckMentor.attachApplePress(scaleDown = 0.98f)
        binding.btnStepSpeak.attachApplePress(scaleDown = 0.96f)
        binding.btnStepVoiceToggle.attachApplePress(scaleDown = 0.94f)
        binding.btnStepQuickTorch.attachApplePress(scaleDown = 0.94f)
        binding.tvWaveBadge.attachApplePress(scaleDown = 0.95f)
        binding.boxStepVisual.attachApplePress(scaleDown = 0.985f)
        binding.boxStepVisual.setOnClickListener {
            val g = guide ?: return@setOnClickListener
            val act = activity as? MainActivity ?: return@setOnClickListener
            val step = g.steps[stepIndex]
            showStepZoomDialog(step.stepNumber, step.title(act.prefs.language), currentVisualId)
        }
        binding.tvWaveBadge.setOnClickListener {
            (activity as? MainActivity)?.openTool(
                type = SensorToolType.WAVE_CONTROL,
                fromGuideStep = true
            )
        }

        binding.btnStepPrev.setOnClickListener {
            stopSpeaking()
            if (stepIndex > 0) {
                stepIndex--
                tipExpanded = false
                renderStep(speakIfAuto = false, animateCard = true)
                binding.scrollGuideStep.post { _binding?.scrollGuideStep?.scrollTo(0, 0) }
            } else {
                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
        }

        binding.btnStepNext.setOnClickListener {
            stopSpeaking()
            advanceStep(speakIfAuto = false)
        }

        binding.btnToggleTipRow.setOnClickListener {
            tipExpanded = !tipExpanded
            renderTipState()
        }

        binding.btnStepSpeak.setOnClickListener {
            if (isSpeaking || tts?.isSpeaking == true) {
                stopSpeaking()
            } else {
                speakCurrentStep()
            }
        }

        binding.btnStepVoiceToggle.setOnClickListener {
            val act = activity as? MainActivity ?: return@setOnClickListener
            val newEnabled = !act.prefs.autoTtsOnWave
            act.prefs.autoTtsOnWave = newEnabled
            if (!newEnabled) {
                stopSpeaking()
            }
            renderVoiceControls()
            Toast.makeText(
                requireContext(),
                if (newEnabled) R.string.step_voice_enabled_toast else R.string.step_voice_muted_toast,
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnStepQuickTorch.setOnClickListener {
            val engine = lightEngine ?: return@setOnClickListener
            if (!engine.toggleTorch()) {
                Toast.makeText(requireContext(), R.string.light_torch_error, Toast.LENGTH_SHORT).show()
            }
            renderLightBanner()
        }

        binding.btnBannerLight.setOnClickListener {
            val engine = lightEngine ?: return@setOnClickListener
            if (!engine.toggleTorch()) {
                Toast.makeText(requireContext(), R.string.light_torch_error, Toast.LENGTH_SHORT).show()
            }
            renderLightBanner()
        }

        binding.cardStuckMentor.setOnClickListener {
            stopSpeaking()
            val act = requireActivity() as MainActivity
            val g = guide ?: return@setOnClickListener
            val step = g.steps[stepIndex]
            val prompt = getString(
                R.string.step_mentor_context,
                step.stepNumber,
                step.title(act.prefs.language),
                g.title(act.prefs.language)
            )
            act.openMentorWithContext(prompt)
        }

        renderStep(speakIfAuto = false, animateCard = false)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_STEP_INDEX, stepIndex)
        outState.putBoolean(KEY_TIP_EXPANDED, tipExpanded)
        outState.putIntArray(KEY_OFFERED_LIGHT_STEPS, offeredLightStepNumbers.toIntArray())
    }

    override fun onResume() {
        super.onResume()
        resumedAtMs = SystemClock.elapsedRealtime()
        val act = requireActivity() as MainActivity
        val g = guide ?: return
        val title = g.title(act.prefs.language)
        act.setTopBarTitle(title)
        binding.root.post {
            if (isAdded && _binding != null) {
                act.setTopBarTitle(title)
            }
        }

        startWaveEngineIfNeeded()
        renderVoiceControls()

        val lEngine = lightEngine
        if (lEngine != null && lEngine.isTorchSupported()) {
            val listenLight = act.prefs.autoDarkLightBanner && lEngine.isLightSensorSupported()
            renderLightBanner()
            lEngine.start(
                listenToLight = listenLight,
                onTorchChanged = {
                    if (isAdded && _binding != null) {
                        renderLightBanner()
                    }
                }
            ) { lux, status ->
                if (!isAdded || _binding == null) return@start
                lastLux = lux.toInt()
                lastLightStatus = status
                renderLightBanner()
                if (status == LightStatus.DARK) {
                    val elapsedSinceResume = SystemClock.elapsedRealtime() - resumedAtMs
                    if (elapsedSinceResume >= 320L) {
                        maybeShowLightOfferDialog(darkLux = lastLux)
                    } else {
                        scheduleDarkLightOffer(lastLux, (320L - elapsedSinceResume).coerceAtLeast(60L))
                    }
                }
            }
        } else {
            binding.cardDarkBanner.visibility = View.GONE
        }

        scheduleLightOfferForCurrentStep()
    }

    private fun startWaveEngineIfNeeded(forceForPopup: Boolean = false) {
        val act = activity as? MainActivity ?: return
        val wEngine = waveEngine ?: return
        val popupVisible = forceForPopup || lightOfferDialog?.isShowing == true
        val waveForSteps = act.prefs.waveControlEnabled

        if (wEngine.isSupported() && (waveForSteps || popupVisible)) {
            if (waveForSteps) {
                binding.tvWaveBadge.visibility = View.VISIBLE
                binding.tvWaveBadge.setBackgroundResource(R.drawable.bg_pill_muted)
                binding.tvWaveBadge.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.rely_text_secondary)
                )
            } else {
                binding.tvWaveBadge.visibility = View.GONE
            }
            waveRunningForPopupOnly = !waveForSteps
            wEngine.start(
                onNext = {
                    if (!isAdded || _binding == null) return@start
                    if (lightOfferDialog?.isShowing == true) {
                        if (SystemClock.elapsedRealtime() - lightOfferShownAtMs < 550L) return@start
                        acceptLightOfferFromHandsFree()
                    } else if (zoomDialog?.isShowing != true && act.prefs.waveControlEnabled) {
                        advanceStep(speakIfAuto = act.prefs.autoTtsOnWave)
                    }
                },
                onRepeat = {
                    if (!isAdded || _binding == null) return@start
                    if (lightOfferDialog?.isShowing == true) {
                        if (SystemClock.elapsedRealtime() - lightOfferShownAtMs < 550L) return@start
                        lightOfferDialog?.dismiss()
                    } else if (zoomDialog?.isShowing != true && act.prefs.waveControlEnabled && act.prefs.autoTtsOnWave) {
                        speakCurrentStep()
                    }
                },
                onNearChanged = { near ->
                    if (!isAdded || _binding == null) return@start
                    val ctx = requireContext()
                    if (act.prefs.waveControlEnabled) {
                        binding.tvWaveBadge.setBackgroundResource(
                            if (near) R.drawable.bg_pill_points else R.drawable.bg_pill_muted
                        )
                        binding.tvWaveBadge.setTextColor(
                            ContextCompat.getColor(
                                ctx,
                                if (near) R.color.rely_points_text else R.color.rely_text_secondary
                            )
                        )
                        if (near) {
                            AppleMotion.animatePopIn(binding.tvWaveBadge)
                        }
                    }
                    val offerBinding = lightOfferBinding
                    if (lightOfferDialog?.isShowing == true && offerBinding != null) {
                        offerBinding.tvLightOfferWaveHint.setText(
                            if (near) R.string.step_light_offer_wave_near
                            else R.string.step_light_offer_wave_hint
                        )
                        if (near) {
                            AppleMotion.animatePopIn(offerBinding.boxLightOfferWaveHint)
                        }
                    }
                }
            )
        } else {
            waveRunningForPopupOnly = false
            binding.tvWaveBadge.visibility = View.GONE
        }
    }

    private fun scheduleLightOfferForCurrentStep() {
        val root = _binding?.root ?: return
        pendingLightOfferRunnable?.let { root.removeCallbacks(it) }
        pendingDarkOfferRunnable?.let { root.removeCallbacks(it) }
        pendingDarkOfferRunnable = null
        val step = guide?.steps?.getOrNull(stepIndex) ?: return
        if (!step.requiresWorkLight()) return
        val runnable = Runnable {
            pendingLightOfferRunnable = null
            maybeShowLightOfferDialog(darkLux = null)
        }
        pendingLightOfferRunnable = runnable
        root.postDelayed(runnable, 320L)
    }

    private fun scheduleDarkLightOffer(lux: Int, delayMs: Long) {
        val root = _binding?.root ?: return
        if (pendingDarkOfferRunnable != null) return
        val runnable = Runnable {
            pendingDarkOfferRunnable = null
            if (isAdded && _binding != null && lastLightStatus == LightStatus.DARK) {
                maybeShowLightOfferDialog(darkLux = lux)
            }
        }
        pendingDarkOfferRunnable = runnable
        root.postDelayed(runnable, delayMs)
    }

    private fun maybeShowLightOfferDialog(darkLux: Int?) {
        if (!isAdded || _binding == null) return
        val act = activity as? MainActivity ?: return
        if (!act.prefs.autoDarkLightBanner) return
        val lEngine = lightEngine ?: return
        if (!lEngine.isTorchSupported() || lEngine.isTorchOn) return
        if (lightOfferDialog?.isShowing == true || zoomDialog?.isShowing == true) return
        val step = guide?.steps?.getOrNull(stepIndex) ?: return
        if (step.stepNumber in offeredLightStepNumbers) return
        val isLightStep = step.requiresWorkLight()
        if (!isLightStep && darkLux == null) return

        offeredLightStepNumbers.add(step.stepNumber)
        showWorkLightOfferDialog(isLightStep = isLightStep, darkLux = darkLux)
    }

    private fun showWorkLightOfferDialog(isLightStep: Boolean, darkLux: Int?) {
        if (!isAdded || _binding == null) return
        val dlgBinding = DialogWorkLightOfferBinding.inflate(LayoutInflater.from(requireContext()))
        dlgBinding.tvLightOfferMessage.text = if (isLightStep) {
            getString(R.string.step_light_offer_step_body)
        } else {
            getString(R.string.step_light_offer_dark_body, darkLux ?: lastLux)
        }
        val waveSupported = waveEngine?.isSupported() == true
        dlgBinding.boxLightOfferWaveHint.visibility = if (waveSupported) View.VISIBLE else View.GONE
        dlgBinding.btnLightOfferTurnOn.attachApplePress(scaleDown = 0.98f)
        dlgBinding.btnLightOfferDismiss.attachApplePress(scaleDown = 0.98f)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dlgBinding.root)
            .setCancelable(true)
            .create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dlgBinding.btnLightOfferTurnOn.setOnClickListener {
            acceptLightOfferManual()
        }
        dlgBinding.btnLightOfferDismiss.setOnClickListener {
            dialog.dismiss()
        }
        dialog.setOnDismissListener {
            if (lightOfferDialog === dialog) {
                lightOfferDialog = null
                lightOfferBinding = null
            }
            if (waveRunningForPopupOnly) {
                waveEngine?.stop()
                waveRunningForPopupOnly = false
            }
        }

        lightOfferDialog = dialog
        lightOfferBinding = dlgBinding
        val act = activity as? MainActivity
        if (waveSupported && act?.prefs?.waveControlEnabled != true) {
            startWaveEngineIfNeeded(forceForPopup = true)
        } else {
            waveEngine?.resetGestureState()
        }
        lightOfferShownAtMs = SystemClock.elapsedRealtime()
        dialog.show()
    }

    private fun acceptLightOfferManual() {
        val lEngine = lightEngine
        if (lEngine != null && !lEngine.setTorch(true)) {
            Toast.makeText(requireContext(), R.string.light_torch_error, Toast.LENGTH_SHORT).show()
        }
        lightOfferDialog?.dismiss()
        renderLightBanner()
    }

    private fun acceptLightOfferFromHandsFree() {
        val act = activity as? MainActivity
        val lEngine = lightEngine
        val turnedOn = lEngine?.setTorch(true) == true
        if (!turnedOn) {
            Toast.makeText(requireContext(), R.string.light_torch_error, Toast.LENGTH_SHORT).show()
        }
        lightOfferDialog?.dismiss()
        renderLightBanner()
        if (turnedOn && act?.prefs?.autoTtsOnWave == true && ttsReady) {
            tts?.speak(
                getString(R.string.step_light_offer_turned_on_tts),
                TextToSpeech.QUEUE_FLUSH,
                null,
                "light_on"
            )
        }
    }

    private fun renderVoiceControls() {
        val act = activity as? MainActivity ?: return
        val b = _binding ?: return
        val enabled = act.prefs.autoTtsOnWave
        val ctx = requireContext()
        b.btnStepVoiceToggle.setImageResource(
            if (enabled) R.drawable.ic_speaker else R.drawable.ic_speaker_off
        )
        b.btnStepVoiceToggle.backgroundTintList = ContextCompat.getColorStateList(
            ctx,
            if (enabled) R.color.rely_bg_surface else R.color.rely_bg_surface_muted
        )
        ImageViewCompat.setImageTintList(
            b.btnStepVoiceToggle,
            ContextCompat.getColorStateList(
                ctx,
                if (enabled) R.color.rely_brand_primary else R.color.rely_text_secondary
            )
        )
        b.btnStepVoiceToggle.contentDescription = getString(
            if (enabled) R.string.cd_step_voice_mute else R.string.cd_step_voice_unmute
        )
        b.btnStepSpeak.visibility = if (enabled) View.VISIBLE else View.GONE
    }

    private fun renderLightBanner() {
        val act = activity as? MainActivity ?: return
        val lEngine = lightEngine ?: return
        if (_binding == null || !lEngine.isTorchSupported()) return
        binding.btnStepQuickTorch.visibility = if (lEngine.isTorchOn) View.VISIBLE else View.GONE
        val stepNeedsLight = guide?.steps?.getOrNull(stepIndex)?.requiresWorkLight() == true
        val autoOffer = act.prefs.autoDarkLightBanner &&
            (lastLightStatus == LightStatus.DARK || stepNeedsLight)
        val show = lEngine.isTorchOn || autoOffer
        binding.cardDarkBanner.visibility = if (show) View.VISIBLE else View.GONE
        if (!show) return
        if (lEngine.isTorchOn) {
            binding.tvDarkBanner.setText(R.string.step_torch_active_text)
            binding.btnBannerLight.setText(R.string.step_dark_turn_off)
        } else if (lastLightStatus == LightStatus.DARK) {
            binding.tvDarkBanner.text = getString(R.string.step_dark_banner_text, lastLux)
            binding.btnBannerLight.setText(R.string.step_dark_turn_on)
        } else {
            binding.tvDarkBanner.setText(R.string.step_light_step_banner_text)
            binding.btnBannerLight.setText(R.string.step_dark_turn_on)
        }
    }

    override fun onPause() {
        super.onPause()
        pendingLightOfferRunnable?.let { _binding?.root?.removeCallbacks(it) }
        pendingLightOfferRunnable = null
        pendingDarkOfferRunnable?.let { _binding?.root?.removeCallbacks(it) }
        pendingDarkOfferRunnable = null
        waveEngine?.stop()
        waveRunningForPopupOnly = false
        lightEngine?.stop()
        stopSpeaking()
    }

    override fun onDestroyView() {
        pendingLightOfferRunnable?.let { _binding?.root?.removeCallbacks(it) }
        pendingLightOfferRunnable = null
        pendingDarkOfferRunnable?.let { _binding?.root?.removeCallbacks(it) }
        pendingDarkOfferRunnable = null
        lightOfferDialog?.dismiss()
        lightOfferDialog = null
        lightOfferBinding = null
        zoomDialog?.dismiss()
        zoomDialog = null
        tts?.stop()
        tts?.shutdown()
        tts = null
        ttsReady = false
        isSpeaking = false
        super.onDestroyView()
        _binding = null
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val act = activity as? MainActivity
            val lang = act?.prefs?.language ?: AppLanguage.ENGLISH
            val targetLocale = if (lang == AppLanguage.INDONESIAN) {
                Locale.forLanguageTag("id-ID")
            } else {
                Locale.US
            }
            tts?.language = targetLocale
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit
                override fun onDone(utteranceId: String?) {
                    activity?.runOnUiThread {
                        if (_binding != null) {
                            isSpeaking = false
                            binding.tvStepSpeakLabel.setText(R.string.step_read_aloud)
                        }
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    activity?.runOnUiThread {
                        if (_binding != null) {
                            isSpeaking = false
                            binding.tvStepSpeakLabel.setText(R.string.step_read_aloud)
                        }
                    }
                }
            })
            ttsReady = true
        }
    }

    private fun advanceStep(speakIfAuto: Boolean) {
        val g = guide ?: return
        if (stepIndex < g.steps.lastIndex) {
            stepIndex++
            tipExpanded = false
            renderStep(speakIfAuto = speakIfAuto, animateCard = true)
            binding.scrollGuideStep.post { _binding?.scrollGuideStep?.scrollTo(0, 0) }
        } else {
            (requireActivity() as MainActivity).openGuideComplete(g.id)
        }
    }

    private fun renderStep(speakIfAuto: Boolean, animateCard: Boolean) {
        val act = requireActivity() as MainActivity
        val g = guide ?: return
        val lang = act.prefs.language
        val step = g.steps[stepIndex]

        act.setTopBarTitle(g.title(lang))
        binding.tvStepProgress.text = getString(R.string.step_progress, step.stepNumber, g.steps.size)
        binding.tvStepNumberPill.text = "%02d".format(Locale.US, step.stepNumber)
        binding.progressStep.max = g.steps.size
        binding.progressStep.progress = step.stepNumber

        val visualId = StepVisualRegistry.resolve(g.id, step.stepNumber)
        currentVisualId = visualId
        val editorialRes = StepIllustrationRegistry.drawableResFor(visualId)
        binding.boxStepVisual.setBackgroundResource(R.drawable.bg_illustration_frame)
        binding.ivStepIllustration.setImageResource(editorialRes)
        binding.boxStepVisual.contentDescription = getString(R.string.cd_step_visual_zoom, step.title(lang))

        binding.tvStepTitle.text = step.title(lang)
        binding.tvStepInstruction.text = step.instruction(lang)
        binding.tvStepTip.text = step.tip(lang)
        renderTipState()

        val toolType = step.toolType
        val toolLabel = step.toolActionLabel(lang)
        if (toolType != null && toolType != SensorToolType.WORK_LIGHT && !toolLabel.isNullOrBlank()) {
            binding.btnStepTool.visibility = View.VISIBLE
            binding.btnStepTool.text = toolLabel
            binding.btnStepTool.setOnClickListener {
                act.openTool(
                    type = toolType,
                    fromGuideStep = true,
                    slopeMode = step.slopeMode ?: SlopeToolMode.ROAD_SLOPE
                )
            }
        } else {
            binding.btnStepTool.visibility = View.GONE
        }

        renderLightBanner()

        binding.btnStepNext.setText(
            if (stepIndex == g.steps.lastIndex) R.string.action_finish else R.string.action_next
        )

        if (animateCard && !AppleMotion.isReducedMotion(requireContext())) {
            val shiftPx = 10f * resources.displayMetrics.density
            binding.cardStepMain.animate().cancel()
            binding.cardStepMain.alpha = 0.6f
            binding.cardStepMain.translationY = shiftPx
            binding.cardStepMain.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(200L)
                .setInterpolator(appleEase)
                .start()
        }

        if (speakIfAuto) {
            speakCurrentStep()
        }

        if (isResumed) {
            scheduleLightOfferForCurrentStep()
        }
    }

    private fun showStepZoomDialog(stepNumber: Int, stepTitle: String, visualId: StepVisualId) {
        if (!isAdded || _binding == null) return
        zoomDialog?.dismiss()

        val dialog = Dialog(requireContext(), android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val dialogBinding = DialogStepImageZoomBinding.inflate(LayoutInflater.from(requireContext()))
        dialog.setContentView(dialogBinding.root)

        dialog.window?.let { window ->
            WindowCompat.setDecorFitsSystemWindows(window, false)
            WindowInsetsControllerCompat(window, window.decorView).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(dialogBinding.rootZoomDialog) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        dialogBinding.tvZoomStepPill.text = "%02d".format(Locale.US, stepNumber)
        dialogBinding.tvZoomTitle.text = stepTitle
        dialogBinding.ivZoomPhoto.contentDescription = stepTitle

        dialogBinding.ivZoomPhoto.setImageResource(StepIllustrationRegistry.drawableResFor(visualId))

        dialogBinding.ivZoomPhoto.onZoomChanged = { isZoomed ->
            dialogBinding.btnZoomReset.visibility = if (isZoomed) View.VISIBLE else View.GONE
        }
        dialogBinding.btnZoomReset.setOnClickListener {
            dialogBinding.ivZoomPhoto.resetZoom()
        }
        dialogBinding.btnZoomClose.setOnClickListener {
            dialog.dismiss()
        }
        dialog.setOnDismissListener {
            dialogBinding.ivZoomPhoto.setImageDrawable(null)
            if (zoomDialog === dialog) {
                zoomDialog = null
            }
        }

        zoomDialog = dialog
        dialog.show()
    }

    private fun renderTipState() {
        binding.tvStepTip.visibility = if (tipExpanded) View.VISIBLE else View.GONE
        binding.tvToggleTipLabel.setText(
            if (tipExpanded) R.string.step_hide_tip else R.string.step_show_tip
        )
        val targetAngle = if (tipExpanded) 90f else 0f
        if (AppleMotion.isReducedMotion(requireContext())) {
            binding.ivTipChevron.rotation = targetAngle
        } else {
            binding.ivTipChevron.animate()
                .rotation(targetAngle)
                .setDuration(180L)
                .setInterpolator(appleEase)
                .start()
        }
    }

    private fun speakCurrentStep() {
        val g = guide ?: return
        val act = activity as? MainActivity ?: return
        val lang = act.prefs.language
        val step = g.steps[stepIndex]
        if (ttsReady) {
            isSpeaking = true
            binding.tvStepSpeakLabel.setText(R.string.step_stop_reading)
            val speech = "${step.title(lang)}. ${step.instruction(lang)}"
            tts?.speak(speech, TextToSpeech.QUEUE_FLUSH, null, "step_${step.stepNumber}")
        }
    }

    private fun stopSpeaking() {
        tts?.stop()
        isSpeaking = false
        if (_binding != null) {
            binding.tvStepSpeakLabel.setText(R.string.step_read_aloud)
        }
    }

    companion object {
        private const val ARG_GUIDE_ID = "guide_id"
        private const val KEY_STEP_INDEX = "step_index"
        private const val KEY_TIP_EXPANDED = "tip_expanded"
        private const val KEY_OFFERED_LIGHT_STEPS = "offered_light_steps"
        fun newInstance(guideId: String): GuideStepFragment {
            return GuideStepFragment().apply {
                arguments = Bundle().apply { putString(ARG_GUIDE_ID, guideId) }
            }
        }
    }
}
