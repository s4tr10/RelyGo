package com.example.finalproject_pemrogramanmobile.ui.tools

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.databinding.FragmentToolLightBinding
import com.example.finalproject_pemrogramanmobile.sensors.LightStatus
import com.example.finalproject_pemrogramanmobile.sensors.WorkLightEngine

class WorkLightFragment : Fragment() {

    private var _binding: FragmentToolLightBinding? = null
    private val binding get() = _binding!!
    private lateinit var engine: WorkLightEngine

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentToolLightBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = requireActivity() as MainActivity
        engine = WorkLightEngine(requireContext())

        val fromStep = arguments?.getBoolean(ARG_FROM_STEP, false) == true
        binding.boxLightBackStep.visibility = if (fromStep) View.VISIBLE else View.GONE
        binding.btnLightBackToStep.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        if (!engine.isTorchSupported()) {
            binding.btnToggleTorch.isEnabled = false
            binding.btnToggleTorch.setText(R.string.light_no_flash)
        } else {
            binding.btnToggleTorch.setOnClickListener {
                engine.toggleTorch()
                renderTorchButton()
            }
        }

        if (!engine.isLightSensorSupported()) {
            binding.tvLightStatus.setText(R.string.tool_sensor_unavailable)
        }

        binding.switchAutoLight.isChecked = act.prefs.autoDarkLightBanner
        binding.switchAutoLight.setOnCheckedChangeListener { _, isChecked ->
            act.prefs.autoDarkLightBanner = isChecked
        }
    }

    override fun onResume() {
        super.onResume()
        renderTorchButton()
        if (engine.isLightSensorSupported()) {
            engine.start { lux, status ->
                if (!isAdded || _binding == null) return@start
                binding.tvLuxValue.text = getString(R.string.light_lux_fmt, lux.toInt())
                val statusRes = when (status) {
                    LightStatus.DARK -> R.string.light_status_dark
                    LightStatus.DIM -> R.string.light_status_dim
                    LightStatus.BRIGHT -> R.string.light_status_bright
                }
                binding.tvLightStatus.setText(statusRes)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        engine.stop()
        engine.setTorch(false)
    }

    private fun renderTorchButton() {
        if (!engine.isTorchSupported()) return
        binding.btnToggleTorch.setText(
            if (engine.isTorchOn) R.string.light_btn_off else R.string.light_btn_on
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_FROM_STEP = "from_step"
        fun newInstance(fromGuideStep: Boolean): WorkLightFragment {
            return WorkLightFragment().apply {
                arguments = Bundle().apply { putBoolean(ARG_FROM_STEP, fromGuideStep) }
            }
        }
    }
}
