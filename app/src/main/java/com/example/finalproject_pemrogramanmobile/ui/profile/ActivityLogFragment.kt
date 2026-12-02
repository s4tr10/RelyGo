package com.example.finalproject_pemrogramanmobile.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.model.PointActionType
import com.example.finalproject_pemrogramanmobile.data.model.PointsRules
import com.example.finalproject_pemrogramanmobile.databinding.FragmentActivityLogBinding
import com.example.finalproject_pemrogramanmobile.databinding.ItemActivityRowBinding
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animatePointsCount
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
            return
        }
        binding.tvActivityEmpty.visibility = View.GONE
        val df = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        history.forEach { tx ->
            val row = ItemActivityRowBinding.inflate(layoutInflater, binding.containerActivityLog, false)
            row.tvActivityTitle.text = tx.label
            row.tvActivityDate.text = df.format(Date(tx.timestampMillis))
            row.tvActivityPoints.text = getString(R.string.points_delta_fmt, tx.points)
            val iconRes = when (tx.type) {
                PointActionType.DAILY_CHECKIN -> R.drawable.ic_spark
                PointActionType.GUIDE_COMPLETE_FIRST,
                PointActionType.GUIDE_PRACTICE -> R.drawable.ic_check
                PointActionType.TOOL_USED -> R.drawable.ic_nav_tools
                PointActionType.MENTOR_ASKED -> R.drawable.ic_nav_mentor
                PointActionType.REMINDER_SAVED -> R.drawable.ic_bell
            }
            row.ivActivityIcon.setImageResource(iconRes)
            binding.containerActivityLog.addView(row.root)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
