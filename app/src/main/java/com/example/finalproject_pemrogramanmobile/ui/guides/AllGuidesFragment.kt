package com.example.finalproject_pemrogramanmobile.ui.guides

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.widget.doAfterTextChanged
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
    private var currentQuery: String = ""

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
            val list = GuideRepository.search(currentQuery, selectedCategory)
            adapter.submitList(list)
            binding.tvAllGuidesCount.text = list.size.toString()

            val isEmpty = list.isEmpty()
            binding.boxAllGuidesEmpty.visibility = if (isEmpty) View.VISIBLE else View.GONE
            binding.rvAllGuides.visibility = if (isEmpty) View.GONE else View.VISIBLE
            if (isEmpty) {
                binding.tvAllGuidesEmpty.text = if (currentQuery.isNotBlank()) {
                    getString(R.string.all_guides_search_empty, currentQuery.trim())
                } else {
                    getString(R.string.guides_empty)
                }
                binding.btnResetGuideSearch.visibility =
                    if (currentQuery.isNotBlank() || selectedCategory != null) View.VISIBLE else View.GONE
            }
        }

        catCards.forEach { (card, cat) ->
            card.attachApplePress(scaleDown = 0.96f)
            card.setOnClickListener {
                selectedCategory = cat
                renderSelection()
            }
        }

        binding.etGuideSearch.doAfterTextChanged { editable ->
            currentQuery = editable?.toString().orEmpty()
            binding.btnClearGuideSearch.visibility =
                if (currentQuery.isNotEmpty()) View.VISIBLE else View.GONE
            renderSelection()
        }

        binding.etGuideSearch.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                imm?.hideSoftInputFromWindow(v.windowToken, 0)
                v.clearFocus()
                true
            } else {
                false
            }
        }

        binding.btnClearGuideSearch.setOnClickListener {
            binding.etGuideSearch.setText("")
        }

        binding.btnResetGuideSearch.attachApplePress(scaleDown = 0.97f)
        binding.btnResetGuideSearch.setOnClickListener {
            selectedCategory = null
            binding.etGuideSearch.setText("")
            renderSelection()
        }

        renderSelection()
        animateStaggerEntrance(binding.boxGuideSearch, binding.rvAllGuides)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
