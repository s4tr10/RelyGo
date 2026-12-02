package com.example.finalproject_pemrogramanmobile.ui.guides

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.local.GuideRepository
import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.data.model.GuideCategory
import com.example.finalproject_pemrogramanmobile.databinding.FragmentGuideOverviewBinding
import com.example.finalproject_pemrogramanmobile.databinding.ItemToolCheckRowBinding
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress

class GuideOverviewFragment : Fragment() {

    private var _binding: FragmentGuideOverviewBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGuideOverviewBinding.inflate(inflater, container, false)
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

        binding.containerOverviewTools.removeAllViews()
        guide.toolsNeeded(lang).forEach { toolName ->
            val row = ItemToolCheckRowBinding.inflate(
                layoutInflater,
                binding.containerOverviewTools,
                false
            )
            row.tvToolCheckLabel.text = toolName
            binding.containerOverviewTools.addView(row.root)
        }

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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_GUIDE_ID = "guide_id"
        fun newInstance(guideId: String): GuideOverviewFragment {
            return GuideOverviewFragment().apply {
                arguments = Bundle().apply { putString(ARG_GUIDE_ID, guideId) }
            }
        }
    }
}
