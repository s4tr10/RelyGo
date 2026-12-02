package com.example.finalproject_pemrogramanmobile.ui.tools

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.databinding.FragmentToolWaveBinding
import com.example.finalproject_pemrogramanmobile.sensors.WaveControlEngine

class WaveControlFragment : Fragment() {

    private var _binding: FragmentToolWaveBinding? = null
    private val binding get() = _binding!!
    private lateinit var engine: WaveControlEngine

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

        if (!engine.isSupported()) {
            binding.tvWaveLastEvent.setText(R.string.tool_sensor_unavailable)
        }
    }

    override fun onResume() {
        super.onResume()
        if (engine.isSupported()) {
            engine.start(
                onNext = {
                    if (isAdded && _binding != null) {
                        binding.tvWaveLastEvent.setText(R.string.wave_last_next)
                    }
                },
                onRepeat = {
                    if (isAdded && _binding != null) {
                        binding.tvWaveLastEvent.setText(R.string.wave_last_repeat)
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
        fun newInstance(fromGuideStep: Boolean): WaveControlFragment {
            return WaveControlFragment().apply {
                arguments = Bundle().apply { putBoolean(ARG_FROM_STEP, fromGuideStep) }
            }
        }
    }
}
