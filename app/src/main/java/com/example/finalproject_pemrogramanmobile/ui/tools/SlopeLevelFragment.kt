package com.example.finalproject_pemrogramanmobile.ui.tools

import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.model.SlopeToolMode
import com.example.finalproject_pemrogramanmobile.databinding.FragmentToolSlopeBinding
import com.example.finalproject_pemrogramanmobile.sensors.RoadSlopeStatus
import com.example.finalproject_pemrogramanmobile.sensors.SensorMath
import com.example.finalproject_pemrogramanmobile.sensors.SlopeLevelEngine
import com.example.finalproject_pemrogramanmobile.sensors.SpiritLevelStatus
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress

class SlopeLevelFragment : Fragment() {

    private var _binding: FragmentToolSlopeBinding? = null
    private val binding get() = _binding!!

    private lateinit var engine: SlopeLevelEngine
    private var mode = SlopeToolMode.ROAD_SLOPE
    private var lastPitch = 0f
    private var lastRoll = 0f
    private var lastTotal = 0f
    private var wasSpiritLevel = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialMode = arguments?.getString(ARG_MODE)?.let {
            runCatching { SlopeToolMode.valueOf(it) }.getOrNull()
        } ?: SlopeToolMode.ROAD_SLOPE
        mode = savedInstanceState?.getString(KEY_MODE)?.let {
            runCatching { SlopeToolMode.valueOf(it) }.getOrNull()
        } ?: initialMode
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentToolSlopeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        engine = SlopeLevelEngine(requireContext())

        val fromStep = arguments?.getBoolean(ARG_FROM_STEP, false) == true

        binding.boxSlopeBackStep.visibility = if (fromStep) View.VISIBLE else View.GONE
        binding.btnSlopeBackToStep.attachApplePress(scaleDown = 0.98f)
        binding.btnSlopeBackToStep.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        fun renderModeSegment() {
            val ctx = requireContext()
            val activeColor = ContextCompat.getColor(ctx, R.color.rely_text_primary)
            val inactiveColor = ContextCompat.getColor(ctx, R.color.rely_text_secondary)
            val isSpirit = mode == SlopeToolMode.SPIRIT_LEVEL
            if (isSpirit) {
                binding.btnSlopeSpirit.setBackgroundResource(R.drawable.bg_segmented_active)
                binding.btnSlopeSpirit.setTextColor(activeColor)
                binding.btnSlopeRoad.background = null
                binding.btnSlopeRoad.setTextColor(inactiveColor)
            } else {
                binding.btnSlopeRoad.setBackgroundResource(R.drawable.bg_segmented_active)
                binding.btnSlopeRoad.setTextColor(activeColor)
                binding.btnSlopeSpirit.background = null
                binding.btnSlopeSpirit.setTextColor(inactiveColor)
            }
        }

        renderModeSegment()
        binding.btnSlopeRoad.attachApplePress(scaleDown = 0.97f)
        binding.btnSlopeSpirit.attachApplePress(scaleDown = 0.97f)
        binding.btnCalibrateZero.attachApplePress(scaleDown = 0.98f)
        binding.btnResetZero.attachApplePress(scaleDown = 0.98f)

        binding.btnSlopeRoad.setOnClickListener {
            if (mode != SlopeToolMode.ROAD_SLOPE) {
                mode = SlopeToolMode.ROAD_SLOPE
                renderModeSegment()
                renderState(lastPitch, lastRoll, lastTotal)
            }
        }
        binding.btnSlopeSpirit.setOnClickListener {
            if (mode != SlopeToolMode.SPIRIT_LEVEL) {
                mode = SlopeToolMode.SPIRIT_LEVEL
                renderModeSegment()
                renderState(lastPitch, lastRoll, lastTotal)
            }
        }

        binding.tvSlopeDegrees.text = getString(R.string.slope_degrees_fmt, 0f)
        binding.btnResetZero.isEnabled = engine.isCalibrated

        binding.btnCalibrateZero.setOnClickListener {
            if (engine.calibrateZero()) {
                it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                binding.btnResetZero.isEnabled = true
                Toast.makeText(requireContext(), R.string.slope_calibrated_toast, Toast.LENGTH_SHORT).show()
            }
        }
        binding.btnResetZero.setOnClickListener {
            engine.resetCalibration()
            it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            binding.btnResetZero.isEnabled = false
            Toast.makeText(requireContext(), R.string.slope_reset_toast, Toast.LENGTH_SHORT).show()
        }

        if (!engine.isSupported()) {
            binding.tvSlopeStatus.setText(R.string.tool_sensor_unavailable)
        }

        animateStaggerEntrance(binding.boxSlopeSegment, binding.cardSlopeMain, binding.boxSlopeActions)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_MODE, mode.name)
    }

    override fun onResume() {
        super.onResume()
        if (engine.isSupported()) {
            engine.start { pitch, roll, total ->
                if (!isAdded || _binding == null) return@start
                lastPitch = pitch
                lastRoll = roll
                lastTotal = total
                renderState(pitch, roll, total)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        engine.stop()
    }

    private fun renderState(pitch: Float, roll: Float, total: Float) {
        val ctx = requireContext()
        binding.tvSlopeDegrees.text = getString(R.string.slope_degrees_fmt, total)
        if (mode == SlopeToolMode.SPIRIT_LEVEL) {
            binding.tvSlopeAxes.visibility = View.VISIBLE
            binding.tvSlopeAxes.text = getString(R.string.slope_axes_fmt, pitch, roll)
        } else if (engine.isCalibrated) {
            binding.tvSlopeAxes.visibility = View.VISIBLE
            binding.tvSlopeAxes.setText(R.string.slope_road_calibrated_warn)
        } else {
            binding.tvSlopeAxes.visibility = View.GONE
        }

        val fgRes: Int
        val bgRes: Int
        val iconRes: Int
        val msgRes: Int
        val safeThresh: Float
        val cautionThresh: Float
        val maxScale: Float
        val isLocked: Boolean

        if (mode == SlopeToolMode.ROAD_SLOPE) {
            wasSpiritLevel = false
            safeThresh = 3.5f
            cautionThresh = 5.0f
            maxScale = 10f
            val roadStatus = SensorMath.evaluateRoadSlope(total)
            isLocked = roadStatus == RoadSlopeStatus.SAFE
            when (roadStatus) {
                RoadSlopeStatus.SAFE -> {
                    fgRes = R.color.rely_status_safe
                    bgRes = R.color.rely_status_safe_bg
                    iconRes = R.drawable.ic_check
                    msgRes = R.string.slope_road_safe
                }
                RoadSlopeStatus.CAUTION -> {
                    fgRes = R.color.rely_status_caution
                    bgRes = R.color.rely_status_caution_bg
                    iconRes = R.drawable.ic_warning
                    msgRes = R.string.slope_road_caution
                }
                RoadSlopeStatus.UNSAFE -> {
                    fgRes = R.color.rely_status_danger
                    bgRes = R.color.rely_status_danger_bg
                    iconRes = R.drawable.ic_warning
                    msgRes = R.string.slope_road_unsafe
                }
            }
        } else {
            safeThresh = 0.8f
            cautionThresh = 2.5f
            maxScale = 6f
            val spiritStatus = SensorMath.evaluateSpiritLevel(pitch, roll)
            isLocked = spiritStatus == SpiritLevelStatus.LEVEL
            if (isLocked && !wasSpiritLevel) {
                binding.levelGauge.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            }
            wasSpiritLevel = isLocked
            when (spiritStatus) {
                SpiritLevelStatus.LEVEL -> {
                    fgRes = R.color.rely_status_safe
                    bgRes = R.color.rely_status_safe_bg
                    iconRes = R.drawable.ic_check
                    msgRes = R.string.slope_spirit_level
                }
                SpiritLevelStatus.NEAR -> {
                    fgRes = R.color.rely_status_caution
                    bgRes = R.color.rely_status_caution_bg
                    iconRes = R.drawable.ic_warning
                    msgRes = R.string.slope_spirit_near
                }
                SpiritLevelStatus.TILTED -> {
                    fgRes = R.color.rely_status_danger
                    bgRes = R.color.rely_status_danger_bg
                    iconRes = R.drawable.ic_warning
                    msgRes = R.string.slope_spirit_tilted
                }
            }
        }

        binding.levelGauge.updateAngles(
            pitch = pitch,
            roll = roll,
            indicatorColorRes = fgRes,
            safeThresholdDeg = safeThresh,
            cautionThresholdDeg = cautionThresh,
            maxScaleDeg = maxScale,
            locked = isLocked
        )
        binding.boxSlopeStatus.backgroundTintList = ContextCompat.getColorStateList(ctx, bgRes)
        binding.tvSlopeStatus.setTextColor(ContextCompat.getColor(ctx, fgRes))
        binding.tvSlopeStatus.setText(msgRes)
        binding.ivSlopeStatus.setImageResource(iconRes)
        ImageViewCompat.setImageTintList(
            binding.ivSlopeStatus,
            ContextCompat.getColorStateList(ctx, fgRes)
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_FROM_STEP = "from_step"
        private const val ARG_MODE = "mode"
        private const val KEY_MODE = "saved_mode"
        fun newInstance(fromGuideStep: Boolean, mode: SlopeToolMode): SlopeLevelFragment {
            return SlopeLevelFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(ARG_FROM_STEP, fromGuideStep)
                    putString(ARG_MODE, mode.name)
                }
            }
        }
    }
}
