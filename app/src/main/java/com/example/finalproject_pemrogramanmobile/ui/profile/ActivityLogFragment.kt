package com.example.finalproject_pemrogramanmobile.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.model.PointActionType
import com.example.finalproject_pemrogramanmobile.data.model.PointsRules
import com.example.finalproject_pemrogramanmobile.databinding.FragmentActivityLogBinding
import com.example.finalproject_pemrogramanmobile.databinding.ItemActivityRowBinding
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animatePointsCount
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import java.text.DateFormat
import java.util.Date

class ActivityLogFragment : Fragment() {

    private var _binding: FragmentActivityLogBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentActivityLogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = requireActivity() as MainActivity
        val total = act.prefs.relyPoints
        binding.tvActivityTotal.animatePointsCount(total, fromValue = 0, hidden = false)

        val rankRes = when (PointsRules.rankTier(total)) {
            3 -> R.string.rank_goto
            2 -> R.string.rank_reliable
            1 -> R.string.rank_handy
            else -> R.string.rank_starter
        }
        binding.tvActivityRank.setText(rankRes)

        val history = act.prefs.getPointHistory()
        binding.containerActivityLog.removeAllViews()
        if (history.isEmpty()) {
            binding.tvActivityEmpty.visibility = View.VISIBLE
        } else {
            binding.tvActivityEmpty.visibility = View.GONE
            val df = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
            val ctx = requireContext()
            history.forEach { tx ->
                val row = ItemActivityRowBinding.inflate(layoutInflater, binding.containerActivityLog, false)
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
                row.ivActivityIcon.setImageResource(iconRes)
                row.ivActivityIcon.backgroundTintList = ContextCompat.getColorStateList(ctx, wellBgRes)
                ImageViewCompat.setImageTintList(
                    row.ivActivityIcon,
                    ContextCompat.getColorStateList(ctx, tintRes)
                )
                binding.containerActivityLog.addView(row.root)
            }
        }
        animateStaggerEntrance(binding.cardActivitySummary, binding.cardActivityHistory)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
