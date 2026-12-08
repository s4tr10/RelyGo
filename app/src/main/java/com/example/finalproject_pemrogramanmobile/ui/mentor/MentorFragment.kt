package com.example.finalproject_pemrogramanmobile.ui.mentor

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.local.AppPreferences
import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.data.model.ChatMessage
import com.example.finalproject_pemrogramanmobile.data.model.PointActionType
import com.example.finalproject_pemrogramanmobile.databinding.FragmentMentorBinding
import com.example.finalproject_pemrogramanmobile.databinding.SheetConfirmClearChatBinding
import com.example.finalproject_pemrogramanmobile.databinding.SheetPhotoPickerBinding
import com.example.finalproject_pemrogramanmobile.network.GeminiMentorClient
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress
import com.example.finalproject_pemrogramanmobile.ui.common.ImageDecodeHelper
import com.google.android.material.bottomsheet.BottomSheetDialog
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class MentorFragment : Fragment() {

    private var _binding: FragmentMentorBinding? = null
    private val binding get() = _binding!!

    private val messages = mutableListOf<ChatMessage>()
    private lateinit var adapter: ChatAdapter
    private var pendingPhotoPath: String? = null
    private var cameraTempFile: File? = null
    private var activeDialog: BottomSheetDialog? = null
    private var isSending = false
    private var hasStepPrefill = false
    private var chatGeneration = 0

    fun isOpenedFromGuideStep(): Boolean = arguments?.getBoolean(ARG_FROM_STEP, false) == true

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCamera()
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
            setPendingPhoto(file.absolutePath)
        } else if (!success && file != null && file.exists()) {
            file.delete()
        }
    }

    private val pickGalleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            copyUriToFilesAsync(uri)
        }
    }

    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrEmpty() && _binding != null) {
                binding.etMentorMessage.setText(spoken)
                binding.etMentorMessage.setSelection(spoken.length)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            pendingPhotoPath = savedInstanceState.getString(KEY_PENDING_PHOTO)
            val savedCam = savedInstanceState.getString(KEY_CAMERA_TEMP_PATH)
            cameraTempFile = savedCam?.let { File(it) }
            hasStepPrefill = savedInstanceState.getBoolean(KEY_HAS_PREFILL, false)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMentorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = requireActivity() as MainActivity

        adapter = ChatAdapter {
            act.openNearbyFromMentor()
        }
        binding.rvChat.layoutManager = LinearLayoutManager(requireContext()).apply {
            stackFromEnd = true
        }
        binding.rvChat.adapter = adapter
        binding.rvChat.addOnLayoutChangeListener { _, _, _, _, bottom, _, _, _, oldBottom ->
            if (bottom < oldBottom && messages.isNotEmpty()) {
                binding.rvChat.post {
                    if (_binding != null && messages.isNotEmpty()) {
                        binding.rvChat.scrollToPosition(messages.lastIndex)
                    }
                }
            }
        }
        binding.etMentorMessage.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && messages.isNotEmpty()) {
                binding.rvChat.postDelayed({
                    if (isAdded && _binding != null && messages.isNotEmpty()) {
                        binding.rvChat.scrollToPosition(messages.lastIndex)
                    }
                }, 140L)
            }
        }

        messages.clear()
        messages.addAll(act.prefs.getChatHistory())

        binding.btnStarter1.attachApplePress(scaleDown = 0.97f)
        binding.btnStarter2.attachApplePress(scaleDown = 0.97f)
        binding.btnStarter3.attachApplePress(scaleDown = 0.97f)
        binding.btnStarter1.setOnClickListener { sendPrompt(getString(R.string.mentor_chip_photo)) }
        binding.btnStarter2.setOnClickListener { sendPrompt(getString(R.string.mentor_chip_breaker)) }
        binding.btnStarter3.setOnClickListener { sendPrompt(getString(R.string.mentor_chip_laundry)) }

        binding.btnAddPhoto.attachApplePress(scaleDown = 0.92f)
        binding.btnVoiceInput.attachApplePress(scaleDown = 0.92f)
        binding.btnSendMentor.attachApplePress(scaleDown = 0.92f)
        binding.btnAddPhoto.setOnClickListener { showPhotoSourcePicker() }
        binding.btnRemovePhoto.setOnClickListener { clearPendingPhoto(deleteFile = true) }
        binding.btnVoiceInput.setOnClickListener { launchSpeechInput() }
        binding.btnSendMentor.setOnClickListener {
            val typed = binding.etMentorMessage.text?.toString().orEmpty().trim()
            if (typed.isEmpty() && pendingPhotoPath == null) return@setOnClickListener
            val finalPrompt = if (typed.isNotEmpty()) typed else getString(R.string.mentor_photo_default_prompt)
            hasStepPrefill = false
            binding.etMentorMessage.setText("")
            sendPrompt(finalPrompt)
        }

        val initialPrompt = arguments?.getString(ARG_CONTEXT_PROMPT)
        if (!initialPrompt.isNullOrBlank()) {
            arguments?.remove(ARG_CONTEXT_PROMPT)
            hasStepPrefill = true
            binding.etMentorMessage.setText(initialPrompt)
            binding.etMentorMessage.setSelection(initialPrompt.length)
        }

        pendingPhotoPath?.let { restored ->
            setPendingPhoto(restored, notifyOnFail = false)
        }

        renderMessages()
        updateNoticeBanner()
        if (messages.isEmpty()) {
            animateStaggerEntrance(
                binding.mentorOrbView,
                binding.tvMentorEmptyTitle,
                binding.btnStarter1,
                binding.btnStarter2,
                binding.btnStarter3
            )
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_PENDING_PHOTO, pendingPhotoPath)
        outState.putString(KEY_CAMERA_TEMP_PATH, cameraTempFile?.absolutePath)
        outState.putBoolean(KEY_HAS_PREFILL, hasStepPrefill)
    }

    override fun onResume() {
        super.onResume()
        updateNoticeBanner()
        binding.root.post {
            if (isAdded && _binding != null) {
                syncTopBarClearAction()
            }
        }
    }

    override fun onPause() {
        super.onPause()
        (activity as? MainActivity)?.clearTopBarActions()
    }

    private fun syncTopBarClearAction() {
        val act = activity as? MainActivity ?: return
        if (messages.isNotEmpty()) {
            act.setTopBarTextAction(
                label = getString(R.string.mentor_clear),
                isDestructive = true
            ) {
                showClearChatConfirmSheet(act)
            }
        } else {
            act.clearTopBarActions()
        }
    }

    private fun showClearChatConfirmSheet(act: MainActivity) {
        activeDialog?.dismiss()
        val dialog = BottomSheetDialog(requireContext(), R.style.ThemeOverlay_RelyGo_BottomSheet)
        val sheetBinding = SheetConfirmClearChatBinding.inflate(layoutInflater)

        sheetBinding.btnSheetClearCancel.attachApplePress(scaleDown = 0.98f)
        sheetBinding.btnSheetClearCancel.setOnClickListener {
            dialog.dismiss()
        }

        sheetBinding.btnSheetClearConfirm.attachApplePress(scaleDown = 0.98f)
        sheetBinding.btnSheetClearConfirm.setOnClickListener {
            dialog.dismiss()
            chatGeneration++
            isSending = false
            binding.boxMentorLoading.visibility = View.GONE
            binding.btnSendMentor.isEnabled = true

            val oldPaths = messages.mapNotNull { it.imagePath }
            messages.clear()
            act.prefs.saveChatHistory(emptyList())
            oldPaths.forEach { path -> deletePhotoIfManaged(path) }

            hasStepPrefill = false
            renderMessages()
            syncTopBarClearAction()
        }

        dialog.setOnDismissListener {
            if (activeDialog === dialog) activeDialog = null
        }
        dialog.setContentView(sheetBinding.root)
        activeDialog = dialog
        dialog.show()
    }

    private fun updateNoticeBanner() {
        val online = isNetworkAvailable()
        if (!online) {
            binding.bannerMentorNotice.visibility = View.VISIBLE
            binding.tvMentorBanner.setText(R.string.mentor_offline_banner)
        } else {
            binding.bannerMentorNotice.visibility = View.GONE
        }
    }

    private fun showPhotoSourcePicker() {
        activeDialog?.dismiss()
        val dialog = BottomSheetDialog(requireContext(), R.style.ThemeOverlay_RelyGo_BottomSheet)
        val sheetBinding = SheetPhotoPickerBinding.inflate(layoutInflater)

        sheetBinding.rowPickCamera.attachApplePress(scaleDown = 0.98f)
        sheetBinding.rowPickCamera.setOnClickListener {
            dialog.dismiss()
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED
            ) {
                launchCamera()
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        sheetBinding.rowPickGallery.attachApplePress(scaleDown = 0.98f)
        sheetBinding.rowPickGallery.setOnClickListener {
            dialog.dismiss()
            try {
                pickGalleryLauncher.launch("image/*")
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(requireContext(), R.string.mentor_photo_unavailable, Toast.LENGTH_SHORT).show()
            }
        }

        sheetBinding.btnSheetPhotoCancel.attachApplePress(scaleDown = 0.98f)
        sheetBinding.btnSheetPhotoCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.setOnDismissListener {
            if (activeDialog === dialog) activeDialog = null
        }
        dialog.setContentView(sheetBinding.root)
        activeDialog = dialog
        dialog.show()
    }

    private fun photoStorageDir(ctx: Context): File {
        return File(ctx.filesDir, "mentor_photos").apply { mkdirs() }
    }

    private fun deletePhotoIfManaged(path: String?) {
        if (path.isNullOrBlank()) return
        val ctx = context ?: return
        val managedDir = File(ctx.filesDir, "mentor_photos").absolutePath
        val file = File(path)
        if (file.absolutePath.startsWith(managedDir) && file.exists()) {
            file.delete()
        }
    }

    private fun launchCamera() {
        val dir = photoStorageDir(requireContext())
        val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
        cameraTempFile = file
        val uri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            file
        )
        try {
            takePictureLauncher.launch(uri)
        } catch (_: ActivityNotFoundException) {
            if (file.exists()) file.delete()
            cameraTempFile = null
            Toast.makeText(requireContext(), R.string.mentor_photo_unavailable, Toast.LENGTH_SHORT).show()
        }
    }

    private fun copyUriToFilesAsync(uri: Uri) {
        val appCtx = requireContext().applicationContext
        Thread {
            val copiedPath = try {
                val dir = photoStorageDir(appCtx)
                val dest = File(dir, "gallery_${System.currentTimeMillis()}.jpg")
                var bytesCopied = 0L
                appCtx.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dest).use { output ->
                        bytesCopied = input.copyTo(output)
                    }
                }
                if (bytesCopied > 0L && dest.exists()) {
                    dest.absolutePath
                } else {
                    if (dest.exists()) dest.delete()
                    null
                }
            } catch (_: Exception) {
                null
            }

            activity?.runOnUiThread {
                if (!isAdded || _binding == null) return@runOnUiThread
                if (copiedPath != null) {
                    setPendingPhoto(copiedPath)
                } else {
                    Toast.makeText(requireContext(), R.string.mentor_photo_unavailable, Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun setPendingPhoto(path: String, notifyOnFail: Boolean = true) {
        val bmp = ImageDecodeHelper.decodeSampledBitmap(path, 512)
        if (bmp != null) {
            pendingPhotoPath?.let { old -> if (old != path) deletePhotoIfManaged(old) }
            pendingPhotoPath = path
            binding.ivPendingPhoto.setImageBitmap(bmp)
            binding.boxPhotoPreview.visibility = View.VISIBLE
        } else {
            clearPendingPhoto(deleteFile = true)
            if (notifyOnFail && isAdded) {
                Toast.makeText(requireContext(), R.string.mentor_photo_unavailable, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun clearPendingPhoto(deleteFile: Boolean = false) {
        val old = pendingPhotoPath
        pendingPhotoPath = null
        if (deleteFile) {
            deletePhotoIfManaged(old)
        }
        binding.ivPendingPhoto.setImageDrawable(null)
        binding.boxPhotoPreview.visibility = View.GONE
    }

    private fun launchSpeechInput() {
        val act = activity as? MainActivity ?: return
        val localeTag = if (act.prefs.language == AppLanguage.INDONESIAN) "id-ID" else "en-US"
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
        }
        try {
            speechLauncher.launch(intent)
        } catch (_: Exception) {
            Toast.makeText(requireContext(), R.string.mentor_voice_unavailable, Toast.LENGTH_SHORT).show()
        }
    }

    private fun sendPrompt(promptText: String) {
        if (isSending) return
        val act = activity as? MainActivity ?: return
        val appCtx = act.applicationContext
        val photo = pendingPhotoPath
        clearPendingPhoto(deleteFile = false)
        hasStepPrefill = false

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = promptText,
            imagePath = photo
        )
        messages.add(userMsg)
        act.prefs.saveChatHistory(messages)
        renderMessages()
        syncTopBarClearAction()

        val reqGen = chatGeneration
        isSending = true
        binding.boxMentorLoading.visibility = View.VISIBLE
        binding.btnSendMentor.isEnabled = false

        val apiKey = act.prefs.getEffectiveGeminiApiKey()
        val lang = act.prefs.language
        val priorHistory = messages.dropLast(1).takeLast(10)

        Thread {
            val reply = GeminiMentorClient.askMentor(
                apiKey = apiKey,
                userPrompt = promptText,
                language = lang,
                imagePath = photo,
                history = priorHistory
            )
            val mentorMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                isUser = false,
                text = reply.text,
                triage = reply.triage
            )

            // Always persist if not cleared, even if the user switched tabs or rotated while waiting.
            val bgPrefs = AppPreferences(appCtx)
            if (reqGen == chatGeneration) {
                synchronized(GeminiMentorClient) {
                    val existing = bgPrefs.getChatHistory()
                    if (existing.none { it.id == mentorMsg.id }) {
                        bgPrefs.saveChatHistory(existing + mentorMsg)
                    }
                    if (!reply.isOfflineOrMissingKey) {
                        bgPrefs.awardPoints(
                            type = PointActionType.MENTOR_ASKED,
                            dedupKey = "mentor_ask",
                            label = appCtx.getString(R.string.points_reason_mentor)
                        )
                    }
                }
            }

            activity?.runOnUiThread {
                if (reqGen != chatGeneration) return@runOnUiThread
                isSending = false
                if (!isAdded || _binding == null) return@runOnUiThread
                binding.boxMentorLoading.visibility = View.GONE
                binding.btnSendMentor.isEnabled = true

                if (messages.none { it.id == mentorMsg.id }) {
                    messages.add(mentorMsg)
                }
                renderMessages()
                updateNoticeBanner()
                syncTopBarClearAction()
            }
        }.start()
    }

    private fun renderMessages() {
        val empty = messages.isEmpty()
        binding.emptyMentorContainer.visibility = if (empty) View.VISIBLE else View.GONE
        binding.rvChat.visibility = if (empty) View.GONE else View.VISIBLE
        if (empty) {
            if (hasStepPrefill) {
                binding.tvMentorEmptyTitle.setText(R.string.step_stuck_mentor)
                binding.tvMentorEmptyBody.setText(R.string.mentor_step_prefill_hint)
                binding.btnStarter1.visibility = View.GONE
                binding.btnStarter2.visibility = View.GONE
                binding.btnStarter3.visibility = View.GONE
            } else {
                binding.tvMentorEmptyTitle.setText(R.string.mentor_empty_title)
                binding.tvMentorEmptyBody.setText(R.string.mentor_empty_body)
                binding.btnStarter1.visibility = View.VISIBLE
                binding.btnStarter2.visibility = View.VISIBLE
                binding.btnStarter3.visibility = View.VISIBLE
            }
        }
        adapter.submitList(messages.toList())
        if (messages.isNotEmpty()) {
            binding.rvChat.scrollToPosition(messages.lastIndex)
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    override fun onDestroyView() {
        activeDialog?.dismiss()
        activeDialog = null
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_CONTEXT_PROMPT = "context_prompt"
        private const val ARG_FROM_STEP = "from_step"
        private const val KEY_PENDING_PHOTO = "pending_photo"
        private const val KEY_CAMERA_TEMP_PATH = "camera_temp_path"
        private const val KEY_HAS_PREFILL = "has_prefill"
        fun newInstance(contextPrompt: String?, fromGuideStep: Boolean = false): MentorFragment {
            return MentorFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(ARG_FROM_STEP, fromGuideStep)
                    if (!contextPrompt.isNullOrBlank()) {
                        putString(ARG_CONTEXT_PROMPT, contextPrompt)
                    }
                }
            }
        }
    }
}
