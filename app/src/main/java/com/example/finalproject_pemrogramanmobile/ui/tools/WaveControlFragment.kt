package com.example.finalproject_pemrogramanmobile.ui.tools

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.databinding.FragmentToolWaveBinding
import com.example.finalproject_pemrogramanmobile.sensors.WaveControlEngine
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress

class WaveControlFragment : Fragment() {

    private var _binding: FragmentToolWaveBinding? = null
    private val binding get() = _binding!!
    private lateinit var engine: WaveControlEngine
    private var waveCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            waveCount = savedInstanceState.getInt(KEY_WAVE_COUNT, 0)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentToolWaveBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = requireActivity() as MainActivity
        engine = WaveControlEngine(requireContext())

        val fromStep = arguments?.getBoolean(ARG_FROM_STEP, false) == true
        binding.boxWaveBackStep.visibility = if (fromStep) View.VISIBLE else View.GONE
        binding.btnWaveBackToStep.attachApplePress(scaleDown = 0.98f)
        binding.btnWaveBackToStep.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        binding.switchWaveEnabled.isChecked = act.prefs.waveControlEnabled
        binding.switchWaveEnabled.setOnCheckedChangeListener { _, isChecked ->
            act.prefs.waveControlEnabled = isChecked
        }

        binding.switchAutoTts.isChecked = act.prefs.autoTtsOnWave
        binding.switchAutoTts.setOnCheckedChangeListener { _, isChecked ->
            act.prefs.autoTtsOnWave = isChecked
        }

        val statusRes = when {
            (engine.hasProximitySensor() || engine.hasLightSensor()) && engine.hasAccelerometerSensor() ->
                R.string.wave_sensors_both
            engine.hasProximitySensor() && engine.hasLightSensor() -> R.string.wave_sensors_both
            engine.hasProximitySensor() -> R.string.wave_sensors_prox
            engine.hasLightSensor() -> R.string.wave_sensors_light
            engine.hasAccelerometerSensor() -> R.string.wave_sensors_shake
            else -> R.string.tool_sensor_unavailable
        }
        binding.tvWaveSensorStatus.setText(statusRes)

        if (!engine.isSupported()) {
            binding.tvWaveLastEvent.setText(R.string.tool_sensor_unavailable)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_WAVE_COUNT, waveCount)
    }

    override fun onResume() {
        super.onResume()
        if (engine.isSupported()) {
            engine.start(
                onNext = {
                    if (isAdded && _binding != null) {
                        waveCount++
                        binding.tvWaveLastEvent.text = getString(R.string.wave_last_next_count, waveCount)
                        binding.tvWaveLastEvent.setTextColor(
                            ContextCompat.getColor(requireContext(), R.color.rely_points_text)
                        )
                        AppleMotion.animatePopIn(binding.tvWaveLastEvent)
                    }
                },
                onRepeat = {
                    if (isAdded && _binding != null) {
                        waveCount++
                        binding.tvWaveLastEvent.text = getString(R.string.wave_last_repeat_count, waveCount)
                        binding.tvWaveLastEvent.setTextColor(
                            ContextCompat.getColor(requireContext(), R.color.rely_brand_accent)
                        )
                        AppleMotion.animatePopIn(binding.tvWaveLastEvent)
                    }
                },
                onNearChanged = { near ->
                    if (isAdded && _binding != null) {
                        val ctx = requireContext()
                        val wellBg = if (near) R.color.rely_points_bg else R.color.rely_bg_surface_muted
                        val tintColor = if (near) R.color.rely_points_text else R.color.rely_brand_primary
                        binding.ivWaveIndicator.backgroundTintList =
                            ContextCompat.getColorStateList(ctx, wellBg)
                        ImageViewCompat.setImageTintList(
                            binding.ivWaveIndicator,
                            ContextCompat.getColorStateList(ctx, tintColor)
                        )
                        if (near) {
                            binding.tvWaveLastEvent.setText(R.string.wave_hand_detected)
                            binding.tvWaveLastEvent.setTextColor(
                                ContextCompat.getColor(ctx, R.color.rely_text_primary)
                            )
                        }
                    }
                }
            )
        }
    }

    override fun onPause() {
        super.onPause()
        engine.stop()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_FROM_STEP = "from_step"
        private const val KEY_WAVE_COUNT = "saved_wave_count"
        fun newInstance(fromGuideStep: Boolean): WaveControlFragment {
            return WaveControlFragment().apply {
                arguments = Bundle().apply { putBoolean(ARG_FROM_STEP, fromGuideStep) }
            }
        }
    }
}
