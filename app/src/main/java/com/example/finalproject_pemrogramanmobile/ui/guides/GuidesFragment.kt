package com.example.finalproject_pemrogramanmobile.ui.guides

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSnapHelper
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.local.GuideRepository
import com.example.finalproject_pemrogramanmobile.data.model.PointActionType
import com.example.finalproject_pemrogramanmobile.data.model.PointsRules
import com.example.finalproject_pemrogramanmobile.databinding.FragmentGuidesBinding
import com.example.finalproject_pemrogramanmobile.databinding.ItemActivityRowBinding
import com.example.finalproject_pemrogramanmobile.databinding.SheetPointsInfoBinding
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animatePointsCount
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress
import com.google.android.material.bottomsheet.BottomSheetDialog
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

class GuidesFragment : Fragment() {

    private var _binding: FragmentGuidesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGuidesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = requireActivity() as MainActivity
        val lang = act.prefs.language
        val name = act.prefs.nickname.ifBlank { getString(R.string.guest_default_name) }

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greetingRes = when (PointsRules.greetingPeriod(hour)) {
            0 -> R.string.greeting_morning
            1 -> R.string.greeting_afternoon
            else -> R.string.greeting_evening
        }
        binding.tvGreeting.text = getString(greetingRes, name)

        binding.dotReminders.visibility =
            if (act.prefs.getReminders().isNotEmpty()) View.VISIBLE else View.GONE
        binding.btnRemindersBell.attachApplePress(scaleDown = 0.94f)
        binding.btnRemindersBell.setOnClickListener {
            act.openReminders()
        }

        var isHidden = act.prefs.hidePointsBalance
        val totalPoints = act.prefs.relyPoints
        val rankRes = when (PointsRules.rankTier(totalPoints)) {
            3 -> R.string.rank_goto
            2 -> R.string.rank_reliable
            1 -> R.string.rank_handy
            else -> R.string.rank_starter
        }
        binding.tvHomeRankPill.setText(rankRes)

        fun updateBalanceDisplay(animate: Boolean) {
            binding.btnTogglePoints.setImageResource(
                if (isHidden) R.drawable.ic_eye_off else R.drawable.ic_eye
            )
            if (animate && !isHidden) {
                binding.tvPointsBalance.animatePointsCount(totalPoints, fromValue = 0, hidden = false)
            } else {
                binding.tvPointsBalance.text = PointsRules.formatPointsDisplay(totalPoints, isHidden)
            }
        }
        updateBalanceDisplay(animate = true)

        binding.btnTogglePoints.setOnClickListener {
            isHidden = !isHidden
            act.prefs.hidePointsBalance = isHidden
            updateBalanceDisplay(animate = false)
        }

        binding.btnPointsInfoChip.attachApplePress(scaleDown = 0.95f)
        binding.btnPointsInfoChip.setOnClickListener {
            showPointsInfoSheet(totalPoints)
        }

        val completedIds = act.prefs.getCompletedGuides().map { it.guideId }.toSet()
        val allGuides = GuideRepository.getAllGuides()
        binding.tvHomeSkillsProgress.text = getString(
            R.string.home_skills_progress_fmt,
            completedIds.size,
            allGuides.size
        )
        binding.progressHomeSkills.progress = if (allGuides.isNotEmpty()) {
            (completedIds.size * 100) / allGuides.size
        } else {
            0
        }
        val nextGuide = allGuides.firstOrNull { !completedIds.contains(it.id) } ?: allGuides.first()
        binding.btnPointsCta.setText(
            if (completedIds.size < allGuides.size) R.string.points_cta_next_guide
            else R.string.points_cta_explore
        )
        binding.btnPointsCta.attachApplePress(scaleDown = 0.98f)
        binding.btnPointsCta.setOnClickListener {
            if (completedIds.size < allGuides.size) {
                act.openGuideOverview(nextGuide.id)
            } else {
                act.openAllGuides()
            }
        }

        val featuredList = (allGuides.filterNot { completedIds.contains(it.id) } +
            allGuides.filter { completedIds.contains(it.id) }).take(5)
        val showcaseAdapter = FeaturedGuideAdapter(lang, completedIds) { item ->
            act.openGuideOverview(item.id)
        }
        binding.rvFeaturedGuides.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvFeaturedGuides.adapter = showcaseAdapter
        if (binding.rvFeaturedGuides.onFlingListener == null) {
            LinearSnapHelper().attachToRecyclerView(binding.rvFeaturedGuides)
        }
        showcaseAdapter.submitList(featuredList)

        binding.btnSeeAllGuides.setOnClickListener {
            act.openAllGuides()
        }

        binding.btnSeeAllActivity.setOnClickListener {
            act.openActivityLog()
        }
        renderRecentActivity(act)

        animateStaggerEntrance(
            binding.boxHomeHeader,
            binding.cardBalanceHero,
            binding.boxQuickGuidesHeader,
            binding.rvFeaturedGuides,
            binding.cardRecentActivity
        )
    }

    private fun renderRecentActivity(act: MainActivity) {
        val recent = act.prefs.getPointHistory().take(3)
        binding.containerRecentActivity.removeAllViews()
        if (recent.isEmpty()) {
            binding.tvRecentEmpty.visibility = View.VISIBLE
            return
        }
        binding.tvRecentEmpty.visibility = View.GONE
        val df = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        recent.forEach { tx ->
            val row = ItemActivityRowBinding.inflate(
                layoutInflater,
                binding.containerRecentActivity,
                false
            )
            row.tvActivityTitle.text = tx.label
            row.tvActivityDate.text = df.format(Date(tx.timestampMillis))
            row.tvActivityPoints.text = getString(R.string.points_delta_fmt, tx.points)
            val (iconRes, wellBgRes, tintRes) = when (tx.type) {
                PointActionType.DAILY_CHECKIN -> Triple(
                    R.drawable.ic_spark,
                    R.color.rely_bg_surface_muted,
                    R.color.rely_brand_primary
                )
                PointActionType.GUIDE_COMPLETE_FIRST,
                PointActionType.GUIDE_PRACTICE -> Triple(
                    R.drawable.ic_check,
                    R.color.rely_points_bg,
                    R.color.rely_points_text
                )
                PointActionType.TOOL_USED -> Triple(
                    R.drawable.ic_nav_tools,
                    R.color.rely_accent_tint,
                    R.color.rely_brand_accent
                )
                PointActionType.MENTOR_ASKED -> Triple(
                    R.drawable.ic_nav_mentor,
                    R.color.rely_tool_sound_start,
                    R.color.rely_tool_sound_icon
                )
                PointActionType.REMINDER_SAVED -> Triple(
                    R.drawable.ic_bell,
                    R.color.rely_status_caution_bg,
                    R.color.rely_status_caution
                )
            }
            val ctx = requireContext()
            row.ivActivityIcon.setImageResource(iconRes)
            row.ivActivityIcon.backgroundTintList = ContextCompat.getColorStateList(ctx, wellBgRes)
            ImageViewCompat.setImageTintList(
                row.ivActivityIcon,
                ContextCompat.getColorStateList(ctx, tintRes)
            )
            binding.containerRecentActivity.addView(row.root)
        }
    }

    private fun showPointsInfoSheet(totalPoints: Int) {
        val dialog = BottomSheetDialog(requireContext(), R.style.ThemeOverlay_RelyGo_BottomSheet)
        val sheetBinding = SheetPointsInfoBinding.inflate(layoutInflater)
        sheetBinding.tvSheetPointsTotal.text = PointsRules.formatPointsDisplay(totalPoints, hidden = false)
        sheetBinding.btnSheetClose.attachApplePress(scaleDown = 0.98f)
        sheetBinding.btnSheetClose.setOnClickListener {
            dialog.dismiss()
        }
        dialog.setContentView(sheetBinding.root)
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
