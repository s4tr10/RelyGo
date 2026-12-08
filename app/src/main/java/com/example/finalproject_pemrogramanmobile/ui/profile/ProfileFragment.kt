package com.example.finalproject_pemrogramanmobile.ui.profile

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.model.PointsRules
import com.example.finalproject_pemrogramanmobile.databinding.FragmentProfileBinding
import com.example.finalproject_pemrogramanmobile.databinding.SheetConfirmLogoutBinding
import com.example.finalproject_pemrogramanmobile.databinding.SheetEditNicknameBinding
import com.example.finalproject_pemrogramanmobile.databinding.SheetPhotoPickerBinding
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress
import com.google.android.material.bottomsheet.BottomSheetDialog
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private var cameraTempFile: File? = null

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchAvatarCamera()
        } else if (isAdded) {
            Toast.makeText(requireContext(), R.string.mentor_camera_denied, Toast.LENGTH_SHORT).show()
        }
    }

    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val file = cameraTempFile
        cameraTempFile = null
        if (success && file != null && file.exists() && file.length() > 0) {
            saveAvatarFromUri(Uri.fromFile(file))
            file.delete()
        }
    }

    private val pickGalleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            saveAvatarFromUri(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val savedCameraPath = savedInstanceState?.getString(KEY_CAMERA_TEMP_PATH)
        if (!savedCameraPath.isNullOrBlank()) {
            cameraTempFile = File(savedCameraPath)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        cameraTempFile?.absolutePath?.let { outState.putString(KEY_CAMERA_TEMP_PATH, it) }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = requireActivity() as MainActivity

        renderProfileInfo(act)

        binding.cardAvatarCircle.attachApplePress(scaleDown = 0.96f)
        binding.cardAvatarCircle.setOnClickListener { showAvatarPhotoPicker(act) }
        binding.btnEditAvatar.setOnClickListener { showAvatarPhotoPicker(act) }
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
        binding.btnLogout.setOnClickListener { showLogoutConfirmSheet(act) }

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
        renderAvatarPhoto(act.prefs.avatarPhotoPath)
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

    private fun renderAvatarPhoto(path: String) {
        val file = if (path.isNotBlank()) File(path) else null
        val bmp = if (file != null && file.exists()) {
            BitmapFactory.decodeFile(file.absolutePath)
        } else {
            null
        }
        if (bmp != null) {
            binding.ivProfileAvatar.setImageBitmap(bmp)
            binding.ivProfileAvatar.visibility = View.VISIBLE
            binding.tvAvatarMonogram.visibility = View.GONE
        } else {
            binding.ivProfileAvatar.setImageDrawable(null)
            binding.ivProfileAvatar.visibility = View.GONE
            binding.tvAvatarMonogram.visibility = View.VISIBLE
        }
    }

    private fun showAvatarPhotoPicker(act: MainActivity) {
        val dialog = BottomSheetDialog(requireContext(), R.style.ThemeOverlay_RelyGo_BottomSheet)
        val sheetBinding = SheetPhotoPickerBinding.inflate(layoutInflater)
        sheetBinding.tvSheetPhotoTitle.setText(R.string.profile_photo_sheet_title)

        val currentPath = act.prefs.avatarPhotoPath
        val hasExisting = currentPath.isNotBlank() && File(currentPath).exists()
        sheetBinding.rowRemovePhoto.visibility = if (hasExisting) View.VISIBLE else View.GONE

        sheetBinding.rowPickCamera.attachApplePress(scaleDown = 0.98f)
        sheetBinding.rowPickCamera.setOnClickListener {
            dialog.dismiss()
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED
            ) {
                launchAvatarCamera()
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        sheetBinding.rowPickGallery.attachApplePress(scaleDown = 0.98f)
        sheetBinding.rowPickGallery.setOnClickListener {
            dialog.dismiss()
            pickGalleryLauncher.launch("image/*")
        }

        sheetBinding.rowRemovePhoto.attachApplePress(scaleDown = 0.98f)
        sheetBinding.rowRemovePhoto.setOnClickListener {
            dialog.dismiss()
            deleteExistingAvatarFile(act.prefs.avatarPhotoPath)
            act.prefs.updateAvatarPath(null)
            if (isAdded && _binding != null) {
                renderAvatarPhoto("")
                Toast.makeText(requireContext(), R.string.profile_photo_removed, Toast.LENGTH_SHORT).show()
            }
        }

        sheetBinding.btnSheetPhotoCancel.attachApplePress(scaleDown = 0.98f)
        sheetBinding.btnSheetPhotoCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.setContentView(sheetBinding.root)
        dialog.show()
    }

    private fun launchAvatarCamera() {
        val dir = File(requireContext().cacheDir, "avatar_temp").apply { mkdirs() }
        val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        cameraTempFile = file
        val uri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            file
        )
        takePictureLauncher.launch(uri)
    }

    private fun saveAvatarFromUri(uri: Uri) {
        val act = activity as? MainActivity ?: return
        val ctx = requireContext()
        val resolver = ctx.contentResolver

        val decoded = runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

            val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
            var sampleSize = 1
            while (maxDim / sampleSize > 1024) {
                sampleSize *= 2
            }

            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val raw = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
                ?: return@runCatching null

            val rotationDeg = resolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f

            val rotated = if (rotationDeg != 0f) {
                val matrix = Matrix().apply { postRotate(rotationDeg) }
                val res = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
                if (res != raw) raw.recycle()
                res
            } else {
                raw
            }

            val side = min(rotated.width, rotated.height).coerceAtLeast(1)
            val cropX = (rotated.width - side) / 2
            val cropY = (rotated.height - side) / 2
            val square = Bitmap.createBitmap(rotated, cropX, cropY, side, side)
            if (square != rotated) rotated.recycle()

            val targetSize = min(side, 512)
            val scaled = if (side > targetSize) {
                val res = Bitmap.createScaledBitmap(square, targetSize, targetSize, true)
                if (res != square) square.recycle()
                res
            } else {
                square
            }

            val avatarDir = File(ctx.filesDir, "avatars").apply { mkdirs() }
            val dest = File(avatarDir, "avatar_${System.currentTimeMillis()}.jpg")
            FileOutputStream(dest).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            scaled.recycle()
            dest.absolutePath
        }.getOrNull()

        if (!decoded.isNullOrBlank() && isAdded && _binding != null) {
            val oldPath = act.prefs.avatarPhotoPath
            if (oldPath != decoded) {
                deleteExistingAvatarFile(oldPath)
            }
            act.prefs.updateAvatarPath(decoded)
            renderAvatarPhoto(decoded)
            Toast.makeText(ctx, R.string.profile_photo_saved, Toast.LENGTH_SHORT).show()
        } else if (isAdded) {
            Toast.makeText(ctx, R.string.profile_photo_error, Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteExistingAvatarFile(path: String) {
        if (path.isBlank()) return
        runCatching {
            val file = File(path)
            if (file.exists()) file.delete()
        }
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
                sheetBinding.etSheetNickname.error = getString(R.string.auth_error_empty_nickname)
                sheetBinding.etSheetNickname.requestFocus()
            }
        }

        dialog.setContentView(sheetBinding.root)
        dialog.show()
    }

    private fun showLogoutConfirmSheet(act: MainActivity) {
        val dialog = BottomSheetDialog(requireContext(), R.style.ThemeOverlay_RelyGo_BottomSheet)
        val sheetBinding = SheetConfirmLogoutBinding.inflate(layoutInflater)

        sheetBinding.btnSheetLogoutCancel.attachApplePress(scaleDown = 0.98f)
        sheetBinding.btnSheetLogoutCancel.setOnClickListener {
            dialog.dismiss()
        }

        sheetBinding.btnSheetLogoutConfirm.attachApplePress(scaleDown = 0.98f)
        sheetBinding.btnSheetLogoutConfirm.setOnClickListener {
            dialog.dismiss()
            act.onLoggedOut()
        }

        dialog.setContentView(sheetBinding.root)
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val KEY_CAMERA_TEMP_PATH = "saved_camera_temp_path"
    }
}
