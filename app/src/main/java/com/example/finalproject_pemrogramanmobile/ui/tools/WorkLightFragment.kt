package com.example.finalproject_pemrogramanmobile.ui.tools

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.databinding.FragmentToolLightBinding
import com.example.finalproject_pemrogramanmobile.sensors.LightStatus
import com.example.finalproject_pemrogramanmobile.sensors.SensorMath
import com.example.finalproject_pemrogramanmobile.sensors.WorkLightEngine
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress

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
        binding.btnLightBackToStep.attachApplePress(scaleDown = 0.98f)
        binding.btnLightBackToStep.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        binding.btnToggleTorch.attachApplePress(scaleDown = 0.98f)
        if (!engine.isTorchSupported()) {
            binding.btnToggleTorch.isEnabled = false
            binding.btnToggleTorch.setText(R.string.light_no_flash)
        } else {
            binding.btnToggleTorch.setOnClickListener {
                if (!engine.toggleTorch()) {
                    Toast.makeText(requireContext(), R.string.light_torch_error, Toast.LENGTH_SHORT).show()
                }
                renderTorchButton()
            }
        }

        binding.tvLuxValue.text = getString(R.string.light_lux_fmt, 0)
        if (!engine.isLightSensorSupported()) {
            binding.tvLightStatus.setText(R.string.tool_sensor_unavailable)
        }

        binding.switchAutoLight.isChecked = act.prefs.autoDarkLightBanner
        binding.switchAutoLight.setOnCheckedChangeListener { _, isChecked ->
            act.prefs.autoDarkLightBanner = isChecked
        }

        animateStaggerEntrance(binding.cardLightMain, binding.btnToggleTorch, binding.cardLightAuto)
    }

    override fun onResume() {
        super.onResume()
        renderTorchButton()
        if (engine.isTorchSupported() || engine.isLightSensorSupported()) {
            engine.start(
                listenToLight = engine.isLightSensorSupported(),
                onTorchChanged = {
                    if (isAdded && _binding != null) {
                        renderTorchButton()
                    }
                }
            ) { lux, status ->
                if (!isAdded || _binding == null) return@start
                val ctx = requireContext()
                binding.tvLuxValue.text = getString(R.string.light_lux_fmt, lux.toInt())
                binding.progressLux.progress = SensorMath.normalizeLuxProgress(lux)
                val (fgRes, bgRes, iconRes, statusRes) = when (status) {
                    LightStatus.DARK -> LightVisual(
                        R.color.rely_status_danger,
                        R.color.rely_status_danger_bg,
                        R.drawable.ic_warning,
                        R.string.light_status_dark
                    )
                    LightStatus.DIM -> LightVisual(
                        R.color.rely_status_caution,
                        R.color.rely_status_caution_bg,
                        R.drawable.ic_warning,
                        R.string.light_status_dim
                    )
                    LightStatus.BRIGHT -> LightVisual(
                        R.color.rely_status_safe,
                        R.color.rely_status_safe_bg,
                        R.drawable.ic_check,
                        R.string.light_status_bright
                    )
                }
                binding.progressLux.setIndicatorColor(ContextCompat.getColor(ctx, fgRes))
                binding.boxLightStatus.backgroundTintList = ContextCompat.getColorStateList(ctx, bgRes)
                binding.tvLightStatus.setTextColor(ContextCompat.getColor(ctx, fgRes))
                binding.tvLightStatus.setText(statusRes)
                binding.ivLightStatus.setImageResource(iconRes)
                ImageViewCompat.setImageTintList(
                    binding.ivLightStatus,
                    ContextCompat.getColorStateList(ctx, fgRes)
                )
            }
        }
    }

    override fun onPause() {
        super.onPause()
        engine.stop()
    }

    private fun renderTorchButton() {
        val ctx = requireContext()
        val on = engine.isTorchOn
        val wellBg = if (on) R.color.rely_status_caution_bg else R.color.rely_bg_surface_muted
        val iconTint = if (on) R.color.rely_status_caution else R.color.rely_brand_primary
        binding.ivLightIcon.backgroundTintList = ContextCompat.getColorStateList(ctx, wellBg)
        ImageViewCompat.setImageTintList(
            binding.ivLightIcon,
            ContextCompat.getColorStateList(ctx, iconTint)
        )
        if (on) {
            AppleMotion.animatePopIn(binding.ivLightIcon)
        }
        if (!engine.isTorchSupported()) return
        binding.btnToggleTorch.setText(
            if (on) R.string.light_btn_off else R.string.light_btn_on
        )
        binding.btnToggleTorch.backgroundTintList = ContextCompat.getColorStateList(
            ctx,
            if (on) R.color.rely_brand_accent else R.color.rely_brand_primary
        )
        binding.btnToggleTorch.setTextColor(
            ContextCompat.getColor(
                ctx,
                if (on) R.color.rely_on_brand_accent else R.color.rely_on_brand_primary
            )
        )
    }

    private data class LightVisual(
        val fgRes: Int,
        val bgRes: Int,
        val iconRes: Int,
        val msgRes: Int
    )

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
