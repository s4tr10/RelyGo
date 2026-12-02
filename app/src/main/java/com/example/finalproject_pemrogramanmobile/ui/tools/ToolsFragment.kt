package com.example.finalproject_pemrogramanmobile.ui.tools

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.data.model.SensorToolType
import com.example.finalproject_pemrogramanmobile.databinding.FragmentToolsBinding
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress

class ToolsFragment : Fragment() {

    private var _binding: FragmentToolsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentToolsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = requireActivity() as MainActivity

        binding.cardToolSlope.attachApplePress(scaleDown = 0.97f)
        binding.cardToolWall.attachApplePress(scaleDown = 0.96f)
        binding.cardToolLight.attachApplePress(scaleDown = 0.96f)
        binding.cardToolSound.attachApplePress(scaleDown = 0.96f)
        binding.cardToolWave.attachApplePress(scaleDown = 0.96f)

        binding.cardToolSlope.setOnClickListener { act.openTool(SensorToolType.SLOPE_LEVEL) }
        binding.cardToolWall.setOnClickListener { act.openTool(SensorToolType.WALL_SCANNER) }
        binding.cardToolLight.setOnClickListener { act.openTool(SensorToolType.WORK_LIGHT) }
        binding.cardToolSound.setOnClickListener { act.openTool(SensorToolType.SOUND_CHECK) }
        binding.cardToolWave.setOnClickListener { act.openTool(SensorToolType.WAVE_CONTROL) }

        animateStaggerEntrance(
            binding.cardToolSlope,
            binding.cardToolWall,
            binding.cardToolLight,
            binding.cardToolSound,
            binding.cardToolWave
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
