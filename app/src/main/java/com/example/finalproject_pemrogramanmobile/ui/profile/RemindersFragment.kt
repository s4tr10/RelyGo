package com.example.finalproject_pemrogramanmobile.ui.profile

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.model.MaintenanceReminder
import com.example.finalproject_pemrogramanmobile.data.model.PointActionType
import com.example.finalproject_pemrogramanmobile.databinding.FragmentProfileRemindersBinding
import com.example.finalproject_pemrogramanmobile.databinding.ItemReminderRecordBinding
import com.example.finalproject_pemrogramanmobile.databinding.SheetAddReminderBinding
import com.example.finalproject_pemrogramanmobile.notifications.ReminderNotificationHelper
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

class RemindersFragment : Fragment() {

    private var _binding: FragmentProfileRemindersBinding? = null
    private val binding get() = _binding!!

    private var pendingAfterPerm: (() -> Unit)? = null

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val action = pendingAfterPerm
        pendingAfterPerm = null
        if (!granted && isAdded) {
            Toast.makeText(
                requireContext(),
                R.string.reminder_toast_perm_denied,
                Toast.LENGTH_SHORT
            ).show()
        }
        action?.invoke()
    }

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
        ReminderNotificationHelper.ensureChannel(requireContext())
        renderReminders(animateEntrance = true)
        binding.btnAddReminder.attachApplePress(scaleDown = 0.98f)
        binding.btnAddReminder.setOnClickListener {
            ensureNotifPermissionThen {
                if (isAdded && _binding != null) {
                    showReminderSheet()
                }
            }
        }
    }

    private fun ensureNotifPermissionThen(onReady: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !ReminderNotificationHelper.hasNotificationPermission(requireContext())
        ) {
            pendingAfterPerm = onReady
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onReady()
        }
    }

    private fun renderReminders(animateEntrance: Boolean = false) {
        val act = requireActivity() as MainActivity
        val list = act.prefs.getReminders()
        binding.containerReminders.removeAllViews()

        if (list.isEmpty()) {
            binding.boxRemindersEmpty.visibility = View.VISIBLE
            if (animateEntrance) {
                animateStaggerEntrance(binding.boxRemindersEmpty)
            }
            return
        }
        binding.boxRemindersEmpty.visibility = View.GONE
        val ctx = requireContext()
        val nowMs = System.currentTimeMillis()
        val df = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        val renderedCards = mutableListOf<View>()

        list.forEach { rem ->
            val itemBinding = ItemReminderRecordBinding.inflate(
                layoutInflater,
                binding.containerReminders,
                false
            )
            itemBinding.tvReminderTitle.text = rem.title
            itemBinding.tvReminderNote.text = rem.note
            itemBinding.tvReminderNote.visibility = if (rem.note.isBlank()) View.GONE else View.VISIBLE

            if (rem.scheduledAtMillis > 0L) {
                val isPast = rem.scheduledAtMillis <= nowMs
                val fmtRes = if (isPast) R.string.reminder_passed_fmt else R.string.reminder_scheduled_fmt
                val tintRes = if (isPast) R.color.rely_status_caution else R.color.rely_points_text
                itemBinding.tvReminderSchedule.text =
                    getString(fmtRes, df.format(Date(rem.scheduledAtMillis)))
                itemBinding.tvReminderSchedule.setTextColor(ContextCompat.getColor(ctx, tintRes))
                itemBinding.tvReminderSchedule.visibility = View.VISIBLE
            } else {
                itemBinding.tvReminderSchedule.visibility = View.GONE
            }

            itemBinding.root.setOnClickListener {
                ensureNotifPermissionThen {
                    if (isAdded && _binding != null) {
                        showReminderSheet(existing = rem)
                    }
                }
            }

            itemBinding.btnTestReminder.attachApplePress(scaleDown = 0.94f)
            itemBinding.btnTestReminder.setOnClickListener {
                ensureNotifPermissionThen {
                    if (isAdded) {
                        ReminderNotificationHelper.showReminderNotification(
                            requireContext(),
                            rem.id,
                            rem.title,
                            rem.note
                        )
                        Toast.makeText(
                            requireContext(),
                            R.string.reminder_toast_test_sent,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }

            itemBinding.btnDeleteReminder.setOnClickListener {
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.reminder_delete_confirm_title)
                    .setMessage(getString(R.string.reminder_delete_confirm_body, rem.title))
                    .setNegativeButton(R.string.action_cancel, null)
                    .setPositiveButton(R.string.action_delete) { _, _ ->
                        ReminderNotificationHelper.cancelReminder(requireContext(), rem.id)
                        act.prefs.deleteReminder(rem.id)
                        renderReminders()
                    }
                    .show()
            }
            binding.containerReminders.addView(itemBinding.root)
            renderedCards.add(itemBinding.root)
        }
        if (animateEntrance) {
            animateStaggerEntrance(*renderedCards.toTypedArray())
        }
    }

    private fun showReminderSheet(existing: MaintenanceReminder? = null) {
        val act = requireActivity() as MainActivity
        val dialog = BottomSheetDialog(requireContext(), R.style.ThemeOverlay_RelyGo_BottomSheet)
        @Suppress("DEPRECATION")
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        val sheetBinding = SheetAddReminderBinding.inflate(layoutInflater)

        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply {
            if (existing != null && existing.scheduledAtMillis > now) {
                timeInMillis = existing.scheduledAtMillis
            } else {
                add(Calendar.HOUR_OF_DAY, 1)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
        var isCustomTime = existing != null
        val df = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)

        fun updateSchedulePreview() {
            sheetBinding.tvSelectedReminderTime.text = df.format(cal.time)
        }

        if (existing != null) {
            sheetBinding.tvSheetReminderTitle.setText(R.string.reminder_edit_title)
            sheetBinding.etSheetReminderTitle.setText(existing.title)
            sheetBinding.etSheetReminderNote.setText(existing.note)
            sheetBinding.chipGroupReminderSchedule.clearCheck()
        }
        updateSchedulePreview()

        sheetBinding.chipGroupReminderSchedule.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            isCustomTime = false
            val nowCal = Calendar.getInstance()
            when (checkedId) {
                R.id.chipPreset1m -> {
                    nowCal.add(Calendar.MINUTE, 1)
                    nowCal.set(Calendar.SECOND, 0)
                    nowCal.set(Calendar.MILLISECOND, 0)
                }
                R.id.chipPresetTomorrow -> {
                    nowCal.add(Calendar.DAY_OF_YEAR, 1)
                    nowCal.set(Calendar.HOUR_OF_DAY, 9)
                    nowCal.set(Calendar.MINUTE, 0)
                    nowCal.set(Calendar.SECOND, 0)
                    nowCal.set(Calendar.MILLISECOND, 0)
                }
                R.id.chipPreset1w -> {
                    nowCal.add(Calendar.DAY_OF_YEAR, 7)
                    nowCal.set(Calendar.HOUR_OF_DAY, 9)
                    nowCal.set(Calendar.MINUTE, 0)
                    nowCal.set(Calendar.SECOND, 0)
                    nowCal.set(Calendar.MILLISECOND, 0)
                }
                else -> {
                    nowCal.add(Calendar.HOUR_OF_DAY, 1)
                    nowCal.set(Calendar.SECOND, 0)
                    nowCal.set(Calendar.MILLISECOND, 0)
                }
            }
            cal.timeInMillis = nowCal.timeInMillis
            updateSchedulePreview()
        }

        sheetBinding.btnPickReminderDateTime.setOnClickListener {
            val startYear = cal.get(Calendar.YEAR)
            val startMonth = cal.get(Calendar.MONTH)
            val startDay = cal.get(Calendar.DAY_OF_MONTH)
            val dp = DatePickerDialog(
                requireContext(),
                { _, y, m, d ->
                    cal.set(Calendar.YEAR, y)
                    cal.set(Calendar.MONTH, m)
                    cal.set(Calendar.DAY_OF_MONTH, d)
                    TimePickerDialog(
                        requireContext(),
                        { _, hour, minute ->
                            cal.set(Calendar.HOUR_OF_DAY, hour)
                            cal.set(Calendar.MINUTE, minute)
                            cal.set(Calendar.SECOND, 0)
                            cal.set(Calendar.MILLISECOND, 0)
                            isCustomTime = true
                            sheetBinding.chipGroupReminderSchedule.clearCheck()
                            updateSchedulePreview()
                        },
                        cal.get(Calendar.HOUR_OF_DAY),
                        cal.get(Calendar.MINUTE),
                        true
                    ).show()
                },
                startYear,
                startMonth,
                startDay
            )
            dp.datePicker.minDate = System.currentTimeMillis() - 60_000L
            dp.show()
        }

        sheetBinding.btnSheetReminderCancel.attachApplePress(scaleDown = 0.98f)
        sheetBinding.btnSheetReminderCancel.setOnClickListener {
            dialog.dismiss()
        }

        sheetBinding.btnSheetReminderSave.attachApplePress(scaleDown = 0.98f)
        sheetBinding.btnSheetReminderSave.setOnClickListener {
            val title = sheetBinding.etSheetReminderTitle.text?.toString().orEmpty().trim()
            val note = sheetBinding.etSheetReminderNote.text?.toString().orEmpty().trim()
            if (title.isEmpty()) {
                sheetBinding.etSheetReminderTitle.error = getString(R.string.reminder_error_empty_title)
                sheetBinding.etSheetReminderTitle.requestFocus()
                return@setOnClickListener
            }

            val currentNow = System.currentTimeMillis()
            if (isCustomTime && cal.timeInMillis <= currentNow + 5_000L) {
                Toast.makeText(
                    requireContext(),
                    R.string.reminder_error_past_time,
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val targetTime = if (!isCustomTime && cal.timeInMillis <= currentNow + 5_000L) {
                val snapped = Calendar.getInstance().apply {
                    timeInMillis = currentNow
                    add(Calendar.MINUTE, 1)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                if (snapped.timeInMillis - currentNow < 15_000L) {
                    snapped.add(Calendar.MINUTE, 1)
                }
                snapped.timeInMillis
            } else {
                cal.timeInMillis
            }
            if (existing != null) {
                val updated = act.prefs.updateReminder(
                    id = existing.id,
                    title = title,
                    note = note,
                    scheduledAtMillis = targetTime
                )
                if (updated != null) {
                    ReminderNotificationHelper.cancelReminder(requireContext(), updated.id)
                    ReminderNotificationHelper.scheduleReminder(requireContext(), updated)
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.reminder_toast_updated, df.format(Date(targetTime))),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                val saved = act.prefs.addReminder(title, note, scheduledAtMillis = targetTime)
                ReminderNotificationHelper.scheduleReminder(requireContext(), saved)
                act.prefs.awardPoints(
                    type = PointActionType.REMINDER_SAVED,
                    dedupKey = "reminder_save",
                    label = getString(R.string.points_reason_reminder)
                )
                Toast.makeText(
                    requireContext(),
                    getString(R.string.reminder_toast_scheduled, df.format(Date(targetTime))),
                    Toast.LENGTH_SHORT
                ).show()
            }
            renderReminders()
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
