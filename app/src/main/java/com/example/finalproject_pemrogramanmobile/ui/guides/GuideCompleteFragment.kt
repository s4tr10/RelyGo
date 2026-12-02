package com.example.finalproject_pemrogramanmobile.ui.guides

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.local.GuideRepository
import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.data.model.GuideItem
import com.example.finalproject_pemrogramanmobile.data.model.PointActionType
import com.example.finalproject_pemrogramanmobile.data.model.PointsRules
import com.example.finalproject_pemrogramanmobile.databinding.FragmentGuideCompleteBinding
import com.example.finalproject_pemrogramanmobile.notifications.ReminderNotificationHelper
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animatePointsCount
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

class GuideCompleteFragment : Fragment() {

    private var _binding: FragmentGuideCompleteBinding? = null
    private val binding get() = _binding!!

    private var pendingReminderSave: (() -> Unit)? = null

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val action = pendingReminderSave
        pendingReminderSave = null
        if (!granted && isAdded) {
            Toast.makeText(
                requireContext(),
                R.string.reminder_toast_perm_denied,
                Toast.LENGTH_SHORT
            ).show()
        }
        if (isAdded && _binding != null) {
            action?.invoke()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGuideCompleteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = requireActivity() as MainActivity
        val guideId = requireArguments().getString(ARG_GUIDE_ID).orEmpty()
        val guide = GuideRepository.getById(guideId) ?: return
        val lang = act.prefs.language
        val name = act.prefs.nickname.ifBlank { getString(R.string.guest_default_name) }

        val prevTotal = act.prefs.relyPoints
        val isFirstCompletion = !act.prefs.isGuideCompleted(guide.id)
        val guideTitle = guide.title(lang)
        val awardedPts = if (isFirstCompletion) {
            act.prefs.awardPoints(
                type = PointActionType.GUIDE_COMPLETE_FIRST,
                dedupKey = "guide_${guide.id}",
                label = getString(R.string.points_reason_guide_fmt, guideTitle)
            )
        } else {
            act.prefs.awardPoints(
                type = PointActionType.GUIDE_PRACTICE,
                dedupKey = "guide_practice_${guide.id}",
                label = getString(R.string.points_reason_guide_fmt, guideTitle)
            )
        }

        act.prefs.markGuideCompleted(guide.id, guideTitle)

        if (awardedPts > 0) {
            binding.tvCompletePointsBadge.text = getString(R.string.points_earned_badge, awardedPts)
            binding.tvCompletePointsBadge.visibility = View.VISIBLE
        } else {
            binding.tvCompletePointsBadge.visibility = View.GONE
        }

        val updatedTotal = act.prefs.relyPoints
        binding.tvCompleteTotalPoints.animatePointsCount(
            targetValue = updatedTotal,
            fromValue = prevTotal.coerceAtMost(updatedTotal),
            hidden = false
        )
        val rankRes = when (PointsRules.rankTier(updatedTotal)) {
            3 -> R.string.rank_goto
            2 -> R.string.rank_reliable
            1 -> R.string.rank_handy
            else -> R.string.rank_starter
        }
        binding.tvCompleteRankPill.setText(rankRes)

        binding.celebrationBurst.playBurst()
        if (!AppleMotion.isReducedMotion(requireContext())) {
            binding.ivCompleteBadge.scaleX = 0.72f
            binding.ivCompleteBadge.scaleY = 0.72f
            binding.ivCompleteBadge.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(380L)
                .setInterpolator(OvershootInterpolator(1.35f))
                .start()
        }

        binding.tvCompleteHeading.text = getString(R.string.complete_heading, name)
        binding.tvCompletePraise.text = "${guide.completionPraise(lang)} ${getString(R.string.complete_saved_note)}"

        if (guide.supportsReminder) {
            binding.btnSaveReminder.visibility = View.VISIBLE
            binding.btnSaveReminder.attachApplePress(scaleDown = 0.98f)
            binding.btnSaveReminder.setOnClickListener {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !ReminderNotificationHelper.hasNotificationPermission(requireContext())
                ) {
                    pendingReminderSave = { saveGuideReminder(act, guide, lang) }
                    notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    saveGuideReminder(act, guide, lang)
                }
            }
        }

        binding.btnCompleteDone.attachApplePress(scaleDown = 0.98f)
        binding.btnCompleteDone.setOnClickListener {
            act.returnToGuidesHome()
        }

        animateStaggerEntrance(
            binding.tvCompleteHeading,
            binding.tvCompletePraise,
            binding.cardCompleteSummary,
            binding.btnCompleteDone
        )
    }

    private fun saveGuideReminder(act: MainActivity, guide: GuideItem, lang: AppLanguage) {
        if (!isAdded || _binding == null) return
        val nextWeek = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 7)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val saved = act.prefs.addReminder(
            title = guide.defaultReminderTitle(lang),
            note = guide.defaultReminderNote(lang),
            scheduledAtMillis = nextWeek
        )
        ReminderNotificationHelper.scheduleReminder(requireContext(), saved)
        act.prefs.awardPoints(
            type = PointActionType.REMINDER_SAVED,
            dedupKey = "reminder_save",
            label = getString(R.string.points_reason_reminder)
        )
        binding.btnSaveReminder.isEnabled = false
        binding.btnSaveReminder.setText(R.string.complete_reminder_saved)
        if (ReminderNotificationHelper.hasNotificationPermission(requireContext())) {
            val df = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
            Toast.makeText(
                requireContext(),
                getString(R.string.reminder_toast_scheduled, df.format(Date(nextWeek))),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_GUIDE_ID = "guide_id"
        fun newInstance(guideId: String): GuideCompleteFragment {
            return GuideCompleteFragment().apply {
                arguments = Bundle().apply { putString(ARG_GUIDE_ID, guideId) }
            }
        }
    }
}
