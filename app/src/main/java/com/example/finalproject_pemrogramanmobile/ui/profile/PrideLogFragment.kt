package com.example.finalproject_pemrogramanmobile.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.data.local.GuideRepository
import com.example.finalproject_pemrogramanmobile.databinding.FragmentProfilePrideBinding
import com.example.finalproject_pemrogramanmobile.databinding.ItemPrideRecordBinding
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress
import java.text.DateFormat
import java.util.Date

class PrideLogFragment : Fragment() {

    private var _binding: FragmentProfilePrideBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfilePrideBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = requireActivity() as MainActivity
        val records = act.prefs.getCompletedGuides()
        binding.containerPrideLog.removeAllViews()

        binding.btnPrideExploreGuides.attachApplePress(scaleDown = 0.97f)
        binding.btnPrideExploreGuides.setOnClickListener {
            act.openAllGuides()
        }

        if (records.isEmpty()) {
            binding.boxPrideEmpty.visibility = View.VISIBLE
            animateStaggerEntrance(binding.boxPrideEmpty)
            return
        }
        binding.boxPrideEmpty.visibility = View.GONE
        val df = DateFormat.getDateInstance(DateFormat.MEDIUM)
        val renderedViews = mutableListOf<View>()
        records.forEach { rec ->
            val itemBinding = ItemPrideRecordBinding.inflate(
                layoutInflater,
                binding.containerPrideLog,
                false
            )
            itemBinding.tvPrideTitle.text = rec.titleSnapshot
            itemBinding.tvPrideDate.text = df.format(Date(rec.completedAtMillis))
            itemBinding.root.attachApplePress(scaleDown = 0.98f)
            itemBinding.root.setOnClickListener {
                if (GuideRepository.getById(rec.guideId) != null) {
                    act.openGuideOverview(rec.guideId)
                }
            }
            binding.containerPrideLog.addView(itemBinding.root)
            renderedViews.add(itemBinding.root)
        }
        animateStaggerEntrance(*renderedViews.toTypedArray())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
