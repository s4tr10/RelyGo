package com.example.finalproject_pemrogramanmobile.ui.tools

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.databinding.FragmentToolSoundBinding
import com.example.finalproject_pemrogramanmobile.sensors.SoundCheckEngine
import com.example.finalproject_pemrogramanmobile.sensors.SoundStatus
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress

class SoundCheckFragment : Fragment() {

    private var _binding: FragmentToolSoundBinding? = null
    private val binding get() = _binding!!
    private val engine = SoundCheckEngine()

    private val micPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            renderPermissionUi(true)
            startListening()
        } else {
            renderPermissionUi(false)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentToolSoundBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val fromStep = arguments?.getBoolean(ARG_FROM_STEP, false) == true
        binding.boxSoundBackStep.visibility = if (fromStep) View.VISIBLE else View.GONE
        binding.btnSoundBackToStep.attachApplePress(scaleDown = 0.98f)
        binding.btnSoundBackToStep.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        binding.tvSoundHz.text = getString(R.string.sound_hz_fmt, 0f)

        binding.btnGrantMic.attachApplePress(scaleDown = 0.98f)
        binding.btnGrantMic.setOnClickListener {
            micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }

        binding.btnToggleSound.attachApplePress(scaleDown = 0.98f)
        binding.btnToggleSound.setOnClickListener {
            if (engine.isRunning) {
                stopListening()
            } else if (hasMicPermission()) {
                startListening()
            } else {
                micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }

        renderPermissionUi(hasMicPermission())
        animateStaggerEntrance(binding.cardSoundMeter, binding.btnToggleSound)
    }

    override fun onResume() {
        super.onResume()
        renderPermissionUi(hasMicPermission())
    }

    override fun onPause() {
        super.onPause()
        stopListening()
    }

    private fun hasMicPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun renderPermissionUi(granted: Boolean) {
        binding.cardSoundPermission.visibility = if (granted) View.GONE else View.VISIBLE
        binding.cardSoundMeter.visibility = if (granted) View.VISIBLE else View.GONE
        binding.btnToggleSound.visibility = if (granted) View.VISIBLE else View.GONE
    }

    private fun startListening() {
        binding.btnToggleSound.setText(R.string.sound_stop)
        engine.start(
            onReading = { db, peakHz, status ->
                if (!isAdded || _binding == null) return@start
                val ctx = requireContext()
                binding.tvSoundDb.text = getString(R.string.sound_db_fmt, db)
                binding.tvSoundHz.text = getString(R.string.sound_hz_fmt, peakHz)
                binding.progressSound.progress = ((db - 20f) / 90f * 100f).toInt().coerceIn(0, 100)
                val (fgRes, bgRes, iconRes, statusRes) = when (status) {
                    SoundStatus.QUIET -> SoundVisual(
                        R.color.rely_status_safe,
                        R.color.rely_status_safe_bg,
                        R.drawable.ic_check,
                        R.string.sound_quiet
                    )
                    SoundStatus.NORMAL -> SoundVisual(
                        R.color.rely_tool_sound_icon,
                        R.color.rely_tool_sound_start,
                        R.drawable.ic_tool_sound,
                        R.string.sound_normal
                    )
                    SoundStatus.LOUD_OR_HUM -> SoundVisual(
                        R.color.rely_status_danger,
                        R.color.rely_status_danger_bg,
                        R.drawable.ic_warning,
                        R.string.sound_loud
                    )
                }
                binding.soundWaveView.pushLevel(db, fgRes)
                binding.progressSound.setIndicatorColor(ContextCompat.getColor(ctx, fgRes))
                binding.boxSoundStatus.backgroundTintList = ContextCompat.getColorStateList(ctx, bgRes)
                binding.tvSoundStatus.setTextColor(ContextCompat.getColor(ctx, fgRes))
                binding.tvSoundStatus.setText(statusRes)
                binding.ivSoundStatus.setImageResource(iconRes)
                ImageViewCompat.setImageTintList(
                    binding.ivSoundStatus,
                    ContextCompat.getColorStateList(ctx, fgRes)
                )
            },
            onError = {
                if (!isAdded || _binding == null) return@start
                binding.btnToggleSound.setText(R.string.sound_start)
                binding.tvSoundStatus.setText(R.string.tool_sensor_unavailable)
            }
        )
    }

    private fun stopListening() {
        engine.stop()
        if (_binding != null) {
            binding.btnToggleSound.setText(R.string.sound_start)
            binding.soundWaveView.reset()
        }
    }

    private data class SoundVisual(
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
        fun newInstance(fromGuideStep: Boolean): SoundCheckFragment {
            return SoundCheckFragment().apply {
                arguments = Bundle().apply { putBoolean(ARG_FROM_STEP, fromGuideStep) }
            }
        }
    }
}
