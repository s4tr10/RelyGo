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
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.model.PointActionType
import com.example.finalproject_pemrogramanmobile.databinding.FragmentProfileRemindersBinding
import com.example.finalproject_pemrogramanmobile.databinding.ItemReminderRecordBinding
import com.example.finalproject_pemrogramanmobile.databinding.SheetAddReminderBinding
import com.example.finalproject_pemrogramanmobile.notifications.ReminderNotificationHelper
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress
import com.google.android.material.bottomsheet.BottomSheetDialog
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
                    showAddReminderDialog()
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
                itemBinding.tvReminderSchedule.text =
                    getString(R.string.reminder_scheduled_fmt, df.format(Date(rem.scheduledAtMillis)))
                itemBinding.tvReminderSchedule.visibility = View.VISIBLE
            } else {
                itemBinding.tvReminderSchedule.visibility = View.GONE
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
                    }
                }
            }

            itemBinding.btnDeleteReminder.setOnClickListener {
                ReminderNotificationHelper.cancelReminder(requireContext(), rem.id)
                act.prefs.deleteReminder(rem.id)
                renderReminders()
            }
            binding.containerReminders.addView(itemBinding.root)
            renderedCards.add(itemBinding.root)
        }
        if (animateEntrance) {
            animateStaggerEntrance(*renderedCards.toTypedArray())
        }
    }

    private fun showAddReminderDialog() {
        val act = requireActivity() as MainActivity
        val dialog = BottomSheetDialog(requireContext(), R.style.ThemeOverlay_RelyGo_BottomSheet)
        @Suppress("DEPRECATION")
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        val sheetBinding = SheetAddReminderBinding.inflate(layoutInflater)

        val cal = Calendar.getInstance().apply {
            add(Calendar.HOUR_OF_DAY, 1)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val df = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)

        fun updateSchedulePreview() {
            sheetBinding.tvSelectedReminderTime.text = df.format(cal.time)
        }
        updateSchedulePreview()

        sheetBinding.chipGroupReminderSchedule.setOnCheckedStateChangeListener { _, checkedIds ->
            val nowCal = Calendar.getInstance()
            when (checkedIds.firstOrNull()) {
                R.id.chipPreset1m -> {
                    nowCal.add(Calendar.MINUTE, 1)
                    nowCal.set(Calendar.SECOND, 0)
                }
                R.id.chipPresetTomorrow -> {
                    nowCal.add(Calendar.DAY_OF_YEAR, 1)
                    nowCal.set(Calendar.HOUR_OF_DAY, 9)
                    nowCal.set(Calendar.MINUTE, 0)
                    nowCal.set(Calendar.SECOND, 0)
                }
                R.id.chipPreset1w -> {
                    nowCal.add(Calendar.DAY_OF_YEAR, 7)
                    nowCal.set(Calendar.HOUR_OF_DAY, 9)
                    nowCal.set(Calendar.MINUTE, 0)
                    nowCal.set(Calendar.SECOND, 0)
                }
                else -> {
                    nowCal.add(Calendar.HOUR_OF_DAY, 1)
                    nowCal.set(Calendar.SECOND, 0)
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
            if (title.isNotEmpty()) {
                val targetTime = maxOf(cal.timeInMillis, System.currentTimeMillis() + 10_000L)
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
