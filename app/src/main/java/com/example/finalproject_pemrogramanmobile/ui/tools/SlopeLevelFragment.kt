package com.example.finalproject_pemrogramanmobile.ui.tools

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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

class SlopeLevelFragment : Fragment() {

    private var _binding: FragmentToolSlopeBinding? = null
    private val binding get() = _binding!!

    private lateinit var engine: SlopeLevelEngine
    private var mode = SlopeToolMode.ROAD_SLOPE
    private var lastPitch = 0f
    private var lastRoll = 0f
    private var lastTotal = 0f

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
        val initialMode = arguments?.getString(ARG_MODE)?.let {
            runCatching { SlopeToolMode.valueOf(it) }.getOrNull()
        } ?: SlopeToolMode.ROAD_SLOPE
        mode = initialMode

        binding.boxSlopeBackStep.visibility = if (fromStep) View.VISIBLE else View.GONE
        binding.btnSlopeBackToStep.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        binding.toggleSlopeMode.check(
            if (mode == SlopeToolMode.SPIRIT_LEVEL) R.id.btnSlopeSpirit else R.id.btnSlopeRoad
        )
        binding.toggleSlopeMode.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            mode = if (checkedId == R.id.btnSlopeSpirit) {
                SlopeToolMode.SPIRIT_LEVEL
            } else {
                SlopeToolMode.ROAD_SLOPE
            }
            renderState(lastPitch, lastRoll, lastTotal)
        }

        binding.btnCalibrateZero.setOnClickListener { engine.calibrateZero() }
        binding.btnResetZero.setOnClickListener { engine.resetCalibration() }

        if (!engine.isSupported()) {
            binding.tvSlopeStatus.setText(R.string.tool_sensor_unavailable)
        }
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
        binding.tvSlopeDegrees.text = String.format("%.1f deg", total)
        if (mode == SlopeToolMode.SPIRIT_LEVEL) {
            binding.tvSlopeAxes.visibility = View.VISIBLE
            binding.tvSlopeAxes.text = String.format("Pitch: %.1f deg  |  Roll: %.1f deg", pitch, roll)
        } else {
            binding.tvSlopeAxes.visibility = View.GONE
        }

        val fgRes: Int
        val bgRes: Int
        val iconRes: Int
        val msgRes: Int

        if (mode == SlopeToolMode.ROAD_SLOPE) {
            when (SensorMath.evaluateRoadSlope(total)) {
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
            when (SensorMath.evaluateSpiritLevel(pitch, roll)) {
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

        binding.levelGauge.updateAngles(pitch, roll, fgRes)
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
