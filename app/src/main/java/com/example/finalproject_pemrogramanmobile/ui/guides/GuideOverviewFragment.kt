package com.example.finalproject_pemrogramanmobile.ui.guides

import android.graphics.Paint
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.local.GuideRepository
import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.data.model.GuideCategory
import com.example.finalproject_pemrogramanmobile.databinding.FragmentGuideOverviewBinding
import com.example.finalproject_pemrogramanmobile.databinding.ItemToolCheckRowBinding
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress

class GuideOverviewFragment : Fragment() {

    private var _binding: FragmentGuideOverviewBinding? = null
    private val binding get() = _binding!!
    private val checkedToolIndices = mutableSetOf<Int>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGuideOverviewBinding.inflate(inflater, container, false)
        savedInstanceState?.getIntArray(KEY_CHECKED_TOOLS)?.let { restored ->
            checkedToolIndices.clear()
            restored.forEach { checkedToolIndices.add(it) }
        }
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = requireActivity() as MainActivity
        val guideId = requireArguments().getString(ARG_GUIDE_ID).orEmpty()
        val guide = GuideRepository.getById(guideId) ?: return
        val lang = act.prefs.language

        val (catIconRes, catLabelRes) = when (guide.category) {
            GuideCategory.DAILY_LOOK -> R.drawable.ic_cat_look to R.string.guides_cat_look
            GuideCategory.HOME -> R.drawable.ic_cat_home to R.string.guides_cat_home
            GuideCategory.ROAD -> R.drawable.ic_cat_road to R.string.guides_cat_road
            GuideCategory.HELP -> R.drawable.ic_cat_help to R.string.guides_cat_help
        }
        binding.ivOverviewCatIcon.setImageResource(catIconRes)
        binding.tvOverviewCat.setText(catLabelRes)

        val completed = act.prefs.isGuideCompleted(guide.id)
        binding.tvOverviewBadge.setText(
            if (completed) R.string.guides_featured_done_label else R.string.overview_points_reward
        )

        binding.tvOverviewTitle.text = guide.title(lang)
        binding.tvOverviewSummary.text = guide.summary(lang)

        val unitMin = if (lang == AppLanguage.INDONESIAN) "menit" else "min"
        binding.tvMetaMinutes.text = "${guide.minutes} $unitMin"
        binding.tvMetaDifficulty.text = guide.difficulty(lang)
        binding.tvMetaSteps.text = getString(R.string.overview_steps_count, guide.steps.size)

        val tools = guide.toolsNeeded(lang)
        var wasAllReady = checkedToolIndices.size == tools.size && tools.isNotEmpty()

        fun renderToolRowState(row: ItemToolCheckRowBinding, checked: Boolean) {
            val ctx = requireContext()
            if (checked) {
                row.ivToolCheckBox.setBackgroundResource(R.drawable.bg_check_circle_checked)
                row.ivToolCheckBox.setImageResource(R.drawable.ic_check)
                ImageViewCompat.setImageTintList(
                    row.ivToolCheckBox,
                    ContextCompat.getColorStateList(ctx, R.color.rely_points_text)
                )
                row.tvToolCheckLabel.setTextColor(ContextCompat.getColor(ctx, R.color.rely_text_secondary))
                row.tvToolCheckLabel.paintFlags =
                    row.tvToolCheckLabel.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                ViewCompat.setStateDescription(row.root, getString(R.string.cd_tool_checked))
            } else {
                row.ivToolCheckBox.setBackgroundResource(R.drawable.bg_check_circle_unchecked)
                row.ivToolCheckBox.setImageDrawable(null)
                row.tvToolCheckLabel.setTextColor(ContextCompat.getColor(ctx, R.color.rely_text_primary))
                row.tvToolCheckLabel.paintFlags =
                    row.tvToolCheckLabel.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                ViewCompat.setStateDescription(row.root, getString(R.string.cd_tool_unchecked))
            }
        }

        fun updateToolsCounter(animateAllReady: Boolean) {
            val ctx = requireContext()
            val allReady = tools.isNotEmpty() && checkedToolIndices.size == tools.size
            if (allReady) {
                binding.tvToolsReadyCount.setText(R.string.overview_tools_all_ready)
                binding.tvToolsReadyCount.setBackgroundResource(R.drawable.bg_pill_points)
                binding.tvToolsReadyCount.setTextColor(ContextCompat.getColor(ctx, R.color.rely_points_text))
                if (animateAllReady && !wasAllReady) {
                    AppleMotion.animatePopIn(binding.tvToolsReadyCount)
                }
            } else {
                binding.tvToolsReadyCount.text = getString(
                    R.string.overview_tools_ready_fmt,
                    checkedToolIndices.size,
                    tools.size
                )
                binding.tvToolsReadyCount.setBackgroundResource(R.drawable.bg_pill_muted)
                binding.tvToolsReadyCount.setTextColor(ContextCompat.getColor(ctx, R.color.rely_text_secondary))
            }
            wasAllReady = allReady
        }

        binding.containerOverviewTools.removeAllViews()
        tools.forEachIndexed { index, toolName ->
            val row = ItemToolCheckRowBinding.inflate(
                layoutInflater,
                binding.containerOverviewTools,
                false
            )
            row.tvToolCheckLabel.text = toolName
            renderToolRowState(row, checkedToolIndices.contains(index))
            row.root.setOnClickListener { view ->
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                val nowChecked = if (checkedToolIndices.contains(index)) {
                    checkedToolIndices.remove(index)
                    false
                } else {
                    checkedToolIndices.add(index)
                    true
                }
                renderToolRowState(row, nowChecked)
                if (nowChecked) {
                    AppleMotion.animatePopIn(row.ivToolCheckBox)
                }
                updateToolsCounter(animateAllReady = true)
            }
            binding.containerOverviewTools.addView(row.root)
        }
        updateToolsCounter(animateAllReady = false)

        binding.tvOverviewSafety.text = guide.safetyNote(lang)

        binding.btnStartSteps.attachApplePress(scaleDown = 0.98f)
        binding.btnStartSteps.setOnClickListener {
            act.openGuideSteps(guide.id)
        }

        animateStaggerEntrance(
            binding.cardOverviewHero,
            binding.cardOverviewTools,
            binding.cardOverviewSafety
        )
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putIntArray(KEY_CHECKED_TOOLS, checkedToolIndices.toIntArray())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_GUIDE_ID = "guide_id"
        private const val KEY_CHECKED_TOOLS = "checked_tools"
        fun newInstance(guideId: String): GuideOverviewFragment {
            return GuideOverviewFragment().apply {
                arguments = Bundle().apply { putString(ARG_GUIDE_ID, guideId) }
            }
        }
    }
}
