package com.example.finalproject_pemrogramanmobile.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.model.PointsRules
import com.example.finalproject_pemrogramanmobile.databinding.FragmentProfileBinding
import com.example.finalproject_pemrogramanmobile.databinding.SheetEditNicknameBinding
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress
import com.google.android.material.bottomsheet.BottomSheetDialog

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = requireActivity() as MainActivity

        renderProfileInfo(act)

        binding.btnEditAvatar.setOnClickListener { showEditNicknameDialog(act) }
        binding.btnEditPersonalInfo.setOnClickListener { showEditNicknameDialog(act) }

        binding.cardMenuPride.attachApplePress(scaleDown = 0.98f)
        binding.cardMenuReminders.attachApplePress(scaleDown = 0.98f)
        binding.cardMenuActivity.attachApplePress(scaleDown = 0.98f)
        binding.cardMenuSettings.attachApplePress(scaleDown = 0.98f)

        binding.cardMenuPride.setOnClickListener { act.openPrideLog() }
        binding.cardMenuReminders.setOnClickListener { act.openReminders() }
        binding.cardMenuActivity.setOnClickListener { act.openActivityLog() }
        binding.cardMenuSettings.setOnClickListener { act.openSettings() }

        binding.btnLogout.attachApplePress(scaleDown = 0.98f)
        binding.btnLogout.setOnClickListener { act.onLoggedOut() }

        animateStaggerEntrance(
            binding.boxProfileAvatar,
            binding.tvProfileRankPill,
            binding.cardProfileStats,
            binding.cardPersonalInfo,
            binding.cardAccountMenu,
            binding.btnLogout
        )
    }

    private fun renderProfileInfo(act: MainActivity) {
        val displayName = act.prefs.nickname.ifBlank { getString(R.string.guest_default_name) }
        val initial = displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "R"
        binding.tvAvatarMonogram.text = initial
        binding.tvProfileName.text = displayName

        binding.tvProfileAccount.text = if (act.prefs.isGuest || act.prefs.currentUsername.isBlank()) {
            getString(R.string.profile_guest_account)
        } else {
            "@${act.prefs.currentUsername}"
        }

        val points = act.prefs.relyPoints
        val rankRes = when (PointsRules.rankTier(points)) {
            3 -> R.string.rank_goto
            2 -> R.string.rank_reliable
            1 -> R.string.rank_handy
            else -> R.string.rank_starter
        }
        val ptsText = PointsRules.formatPointsDisplay(points, hidden = false)
        binding.tvProfileRankPill.setText(rankRes)
        binding.tvProfilePoints.text = "$ptsText  |  ${getString(rankRes)}"

        val prideCount = act.prefs.getCompletedGuides().size
        val reminderCount = act.prefs.getReminders().size
        binding.tvStatPoints.text = ptsText
        binding.tvStatGuides.text = prideCount.toString()
        binding.tvStatReminders.text = reminderCount.toString()
        binding.tvProfileCount.text = getString(R.string.profile_completed_fmt, prideCount)
        binding.tvMenuPrideSub.text = getString(R.string.profile_pride_sub, prideCount)
        binding.tvMenuRemindersSub.text = getString(R.string.profile_reminders_sub, reminderCount)
        binding.tvMenuActivitySub.text = getString(R.string.profile_activity_sub, points)
    }

    private fun showEditNicknameDialog(act: MainActivity) {
        val dialog = BottomSheetDialog(requireContext(), R.style.ThemeOverlay_RelyGo_BottomSheet)
        @Suppress("DEPRECATION")
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        val sheetBinding = SheetEditNicknameBinding.inflate(layoutInflater)
        sheetBinding.etSheetNickname.setText(act.prefs.nickname)
        sheetBinding.etSheetNickname.setSelection(sheetBinding.etSheetNickname.text?.length ?: 0)

        sheetBinding.btnSheetNicknameCancel.attachApplePress(scaleDown = 0.98f)
        sheetBinding.btnSheetNicknameCancel.setOnClickListener {
            dialog.dismiss()
        }

        sheetBinding.btnSheetNicknameSave.attachApplePress(scaleDown = 0.98f)
        sheetBinding.btnSheetNicknameSave.setOnClickListener {
            val updated = sheetBinding.etSheetNickname.text?.toString().orEmpty().trim()
            if (updated.isNotEmpty() && act.prefs.updateNickname(updated)) {
                renderProfileInfo(act)
                dialog.dismiss()
            } else {
                sheetBinding.etSheetNickname.requestFocus()
            }
        }

        dialog.setContentView(sheetBinding.root)
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
