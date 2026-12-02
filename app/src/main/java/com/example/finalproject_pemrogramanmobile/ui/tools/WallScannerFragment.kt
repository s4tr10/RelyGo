package com.example.finalproject_pemrogramanmobile.ui.tools

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.databinding.FragmentToolWallBinding
import com.example.finalproject_pemrogramanmobile.sensors.WallScanStatus
import com.example.finalproject_pemrogramanmobile.sensors.WallScannerEngine

class WallScannerFragment : Fragment() {

    private var _binding: FragmentToolWallBinding? = null
    private val binding get() = _binding!!
    private lateinit var engine: WallScannerEngine

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentToolWallBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        engine = WallScannerEngine(requireContext())

        val fromStep = arguments?.getBoolean(ARG_FROM_STEP, false) == true
        binding.boxWallBackStep.visibility = if (fromStep) View.VISIBLE else View.GONE
        binding.btnWallBackToStep.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        binding.btnCalibrateWall.setOnClickListener {
            engine.calibrateBaseline()
        }

        if (!engine.isSupported()) {
            binding.tvWallReadout.setText(R.string.tool_sensor_unavailable)
            binding.tvWallStatus.setText(R.string.tool_sensor_unavailable)
            binding.btnCalibrateWall.isEnabled = false
        }
    }

    override fun onResume() {
        super.onResume()
        if (engine.isSupported()) {
            engine.start { totalUt, deltaUt, status ->
                if (!isAdded || _binding == null) return@start
                val ctx = requireContext()
                binding.tvWallReadout.text = getString(R.string.wall_readout_fmt, totalUt, deltaUt)
                binding.progressWall.progress = deltaUt.toInt().coerceIn(0, 100)

                val fgRes: Int
                val bgRes: Int
                val iconRes: Int
                val msgRes: Int
                when (status) {
                    WallScanStatus.CLEAR -> {
                        fgRes = R.color.rely_status_safe
                        bgRes = R.color.rely_status_safe_bg
                        iconRes = R.drawable.ic_check
                        msgRes = R.string.wall_clear
                    }
                    WallScanStatus.MILD -> {
                        fgRes = R.color.rely_status_caution
                        bgRes = R.color.rely_status_caution_bg
                        iconRes = R.drawable.ic_warning
                        msgRes = R.string.wall_mild
                    }
                    WallScanStatus.ANOMALY -> {
                        fgRes = R.color.rely_status_danger
                        bgRes = R.color.rely_status_danger_bg
                        iconRes = R.drawable.ic_warning
                        msgRes = R.string.wall_anomaly
                    }
                }
                binding.boxWallStatus.backgroundTintList = ContextCompat.getColorStateList(ctx, bgRes)
                binding.tvWallStatus.setTextColor(ContextCompat.getColor(ctx, fgRes))
                binding.tvWallStatus.setText(msgRes)
                binding.ivWallStatus.setImageResource(iconRes)
                ImageViewCompat.setImageTintList(
                    binding.ivWallStatus,
                    ContextCompat.getColorStateList(ctx, fgRes)
                )
            }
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
        fun newInstance(fromGuideStep: Boolean): WallScannerFragment {
            return WallScannerFragment().apply {
                arguments = Bundle().apply { putBoolean(ARG_FROM_STEP, fromGuideStep) }
            }
        }
    }
}
