package com.example.finalproject_pemrogramanmobile.ui.guides

import android.app.Dialog
import android.graphics.Bitmap
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.PathInterpolator
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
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
import com.example.finalproject_pemrogramanmobile.databinding.FragmentGuideStepBinding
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

    private val appleEase = PathInterpolator(0.22f, 1f, 0.36f, 1f)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            stepIndex = savedInstanceState.getInt(KEY_STEP_INDEX, 0)
            tipExpanded = savedInstanceState.getBoolean(KEY_TIP_EXPANDED, false)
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
                binding.scrollGuideStep.scrollTo(0, 0)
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

        binding.btnBannerLight.setOnClickListener {
            val engine = lightEngine ?: return@setOnClickListener
            if (!engine.toggleTorch()) {
                Toast.makeText(requireContext(), R.string.light_torch_error, Toast.LENGTH_SHORT).show()
            }
            binding.btnBannerLight.setText(
                if (engine.isTorchOn) R.string.step_dark_turn_off else R.string.step_dark_turn_on
            )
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
    }

    override fun onResume() {
        super.onResume()
        val act = requireActivity() as MainActivity
        val g = guide ?: return
        val title = g.title(act.prefs.language)
        act.setTopBarTitle(title)
        binding.root.post {
            if (isAdded && _binding != null) {
                act.setTopBarTitle(title)
            }
        }

        val wEngine = waveEngine
        if (act.prefs.waveControlEnabled && wEngine != null && wEngine.isSupported()) {
            binding.tvWaveBadge.visibility = View.VISIBLE
            binding.tvWaveBadge.setBackgroundResource(R.drawable.bg_pill_muted)
            binding.tvWaveBadge.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.rely_text_secondary)
            )
            wEngine.start(
                onNext = {
                    if (isAdded && _binding != null && zoomDialog?.isShowing != true) {
                        advanceStep(speakIfAuto = act.prefs.autoTtsOnWave)
                    }
                },
                onRepeat = {
                    if (isAdded && _binding != null && zoomDialog?.isShowing != true) {
                        speakCurrentStep()
                    }
                },
                onNearChanged = { near ->
                    if (isAdded && _binding != null) {
                        val ctx = requireContext()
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
                }
            )
        } else {
            binding.tvWaveBadge.visibility = View.GONE
        }

        val lEngine = lightEngine
        if (act.prefs.autoDarkLightBanner && lEngine != null && lEngine.isLightSensorSupported()) {
            lEngine.start { lux, status ->
                if (!isAdded || _binding == null) return@start
                val show = (status == LightStatus.DARK || lEngine.isTorchOn) && lEngine.isTorchSupported()
                binding.cardDarkBanner.visibility = if (show) View.VISIBLE else View.GONE
                binding.tvDarkBanner.text = getString(R.string.step_dark_banner_text, lux.toInt())
                binding.btnBannerLight.setText(
                    if (lEngine.isTorchOn) R.string.step_dark_turn_off else R.string.step_dark_turn_on
                )
            }
        } else {
            binding.cardDarkBanner.visibility = View.GONE
        }
    }

    override fun onPause() {
        super.onPause()
        waveEngine?.stop()
        lightEngine?.stop()
        lightEngine?.setTorch(false)
        stopSpeaking()
    }

    override fun onDestroyView() {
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
            binding.scrollGuideStep.scrollTo(0, 0)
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
        val editorialRes = StepIllustrationRegistry.drawableResForOrNull(visualId)
        if (editorialRes != null) {
            binding.boxStepVisual.setBackgroundResource(R.drawable.bg_illustration_frame)
            binding.ivStepIllustration.setImageResource(editorialRes)
            binding.ivStepIllustration.visibility = View.VISIBLE
            binding.stepDiagramView.visibility = View.GONE
        } else {
            binding.boxStepVisual.setBackgroundResource(R.drawable.bg_input_box)
            binding.ivStepIllustration.setImageDrawable(null)
            binding.ivStepIllustration.visibility = View.GONE
            binding.stepDiagramView.setVisual(visualId)
            binding.stepDiagramView.visibility = View.VISIBLE
        }
        binding.boxStepVisual.contentDescription = getString(R.string.cd_step_visual_zoom, step.title(lang))

        binding.tvStepTitle.text = step.title(lang)
        binding.tvStepInstruction.text = step.instruction(lang)
        binding.tvStepTip.text = step.tip(lang)
        renderTipState()

        val toolType = step.toolType
        val toolLabel = step.toolActionLabel(lang)
        if (toolType != null && !toolLabel.isNullOrBlank()) {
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

        var snapshotBitmap: Bitmap? = null
        val editorialRes = StepIllustrationRegistry.drawableResForOrNull(visualId)
        if (editorialRes != null) {
            dialogBinding.ivZoomPhoto.setImageResource(editorialRes)
        } else {
            binding.stepDiagramView.setVisual(visualId)
            snapshotBitmap = binding.stepDiagramView.renderSnapshotBitmap(1280, 720)
            dialogBinding.ivZoomPhoto.setImageBitmap(snapshotBitmap)
        }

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
            snapshotBitmap?.let { bmp ->
                if (!bmp.isRecycled) bmp.recycle()
            }
            snapshotBitmap = null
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
        fun newInstance(guideId: String): GuideStepFragment {
            return GuideStepFragment().apply {
                arguments = Bundle().apply { putString(ARG_GUIDE_ID, guideId) }
            }
        }
    }
}
