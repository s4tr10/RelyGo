package com.example.finalproject_pemrogramanmobile.ui.guides

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.local.GuideRepository
import com.example.finalproject_pemrogramanmobile.data.model.GuideCategory
import com.example.finalproject_pemrogramanmobile.databinding.FragmentAllGuidesBinding
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress

class AllGuidesFragment : Fragment() {

    private var _binding: FragmentAllGuidesBinding? = null
    private val binding get() = _binding!!
    private var selectedCategory: GuideCategory? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAllGuidesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = requireActivity() as MainActivity
        val lang = act.prefs.language
        val completedIds = act.prefs.getCompletedGuides().map { it.guideId }.toSet()

        val adapter = GuideAdapter(lang, completedIds) { item ->
            act.openGuideOverview(item.id)
        }
        binding.rvAllGuides.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAllGuides.adapter = adapter

        val catCards = listOf(
            binding.cardCatAll to null,
            binding.cardCatLook to GuideCategory.DAILY_LOOK,
            binding.cardCatHome to GuideCategory.HOME,
            binding.cardCatRoad to GuideCategory.ROAD,
            binding.cardCatHelp to GuideCategory.HELP
        )

        fun renderSelection() {
            catCards.forEach { (card, cat) ->
                card.setBackgroundResource(
                    if (cat == selectedCategory) R.drawable.bg_card_selected
                    else R.drawable.bg_card_unselected
                )
            }
            val list = GuideRepository.getByCategory(selectedCategory)
            adapter.submitList(list)
            binding.tvAllGuidesEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            binding.rvAllGuides.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
        }

        catCards.forEach { (card, cat) ->
            card.attachApplePress(scaleDown = 0.96f)
            card.setOnClickListener {
                selectedCategory = cat
                renderSelection()
            }
        }

        renderSelection()
        animateStaggerEntrance(binding.rvAllGuides)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
