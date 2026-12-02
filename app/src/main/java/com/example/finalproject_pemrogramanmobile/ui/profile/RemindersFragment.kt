package com.example.finalproject_pemrogramanmobile.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.model.PointActionType
import com.example.finalproject_pemrogramanmobile.databinding.FragmentProfileRemindersBinding
import com.example.finalproject_pemrogramanmobile.databinding.ItemReminderRecordBinding
import com.example.finalproject_pemrogramanmobile.databinding.SheetAddReminderBinding
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress
import com.google.android.material.bottomsheet.BottomSheetDialog

class RemindersFragment : Fragment() {

    private var _binding: FragmentProfileRemindersBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileRemindersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        renderReminders()
        binding.btnAddReminder.attachApplePress(scaleDown = 0.98f)
        binding.btnAddReminder.setOnClickListener { showAddReminderDialog() }
    }

    private fun renderReminders() {
        val act = requireActivity() as MainActivity
        val list = act.prefs.getReminders()
        binding.containerReminders.removeAllViews()

        if (list.isEmpty()) {
            binding.tvRemindersEmpty.visibility = View.VISIBLE
            return
        }
        binding.tvRemindersEmpty.visibility = View.GONE
        list.forEach { rem ->
            val itemBinding = ItemReminderRecordBinding.inflate(
                layoutInflater,
                binding.containerReminders,
                false
            )
            itemBinding.tvReminderTitle.text = rem.title
            itemBinding.tvReminderNote.text = rem.note
            itemBinding.tvReminderNote.visibility = if (rem.note.isBlank()) View.GONE else View.VISIBLE
            itemBinding.btnDeleteReminder.setOnClickListener {
                act.prefs.deleteReminder(rem.id)
                renderReminders()
            }
            binding.containerReminders.addView(itemBinding.root)
        }
    }

    private fun showAddReminderDialog() {
        val act = requireActivity() as MainActivity
        val dialog = BottomSheetDialog(requireContext(), R.style.ThemeOverlay_RelyGo_BottomSheet)
        @Suppress("DEPRECATION")
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        val sheetBinding = SheetAddReminderBinding.inflate(layoutInflater)

        sheetBinding.btnSheetReminderCancel.attachApplePress(scaleDown = 0.98f)
        sheetBinding.btnSheetReminderCancel.setOnClickListener {
            dialog.dismiss()
        }

        sheetBinding.btnSheetReminderSave.attachApplePress(scaleDown = 0.98f)
        sheetBinding.btnSheetReminderSave.setOnClickListener {
            val title = sheetBinding.etSheetReminderTitle.text?.toString().orEmpty().trim()
            val note = sheetBinding.etSheetReminderNote.text?.toString().orEmpty().trim()
            if (title.isNotEmpty()) {
                act.prefs.addReminder(title, note)
                act.prefs.awardPoints(
                    type = PointActionType.REMINDER_SAVED,
                    dedupKey = "reminder_save",
                    label = getString(R.string.points_reason_reminder)
                )
                renderReminders()
                dialog.dismiss()
            } else {
                sheetBinding.etSheetReminderTitle.requestFocus()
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
