package com.example.finalproject_pemrogramanmobile.ui.mentor

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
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
import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.data.model.ChatMessage
import com.example.finalproject_pemrogramanmobile.data.model.PointActionType
import com.example.finalproject_pemrogramanmobile.databinding.FragmentMentorBinding
import com.example.finalproject_pemrogramanmobile.databinding.SheetConfirmClearChatBinding
import com.example.finalproject_pemrogramanmobile.databinding.SheetPhotoPickerBinding
import com.example.finalproject_pemrogramanmobile.network.GeminiMentorClient
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress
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
    private var isSending = false
    private var hasStepPrefill = false

    fun isOpenedFromGuideStep(): Boolean = arguments?.getBoolean(ARG_FROM_STEP, false) == true

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera()
    }

    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraTempFile?.let { file ->
                if (file.exists() && file.length() > 0) {
                    setPendingPhoto(file.absolutePath)
                }
            }
        }
    }

    private val pickGalleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            copyUriToCache(uri)?.let { path ->
                setPendingPhoto(path)
            }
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
        binding.btnRemovePhoto.setOnClickListener { clearPendingPhoto() }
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
        val dialog = BottomSheetDialog(requireContext(), R.style.ThemeOverlay_RelyGo_BottomSheet)
        val sheetBinding = SheetConfirmClearChatBinding.inflate(layoutInflater)

        sheetBinding.btnSheetClearCancel.attachApplePress(scaleDown = 0.98f)
        sheetBinding.btnSheetClearCancel.setOnClickListener {
            dialog.dismiss()
        }

        sheetBinding.btnSheetClearConfirm.attachApplePress(scaleDown = 0.98f)
        sheetBinding.btnSheetClearConfirm.setOnClickListener {
            dialog.dismiss()
            messages.clear()
            act.prefs.saveChatHistory(emptyList())
            hasStepPrefill = false
            renderMessages()
            syncTopBarClearAction()
        }

        dialog.setContentView(sheetBinding.root)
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
            pickGalleryLauncher.launch("image/*")
        }

        sheetBinding.btnSheetPhotoCancel.attachApplePress(scaleDown = 0.98f)
        sheetBinding.btnSheetPhotoCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.setContentView(sheetBinding.root)
        dialog.show()
    }

    private fun launchCamera() {
        val dir = File(requireContext().cacheDir, "mentor_photos").apply { mkdirs() }
        val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
        cameraTempFile = file
        val uri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            file
        )
        takePictureLauncher.launch(uri)
    }

    private fun copyUriToCache(uri: Uri): String? {
        return try {
            val dir = File(requireContext().cacheDir, "mentor_photos").apply { mkdirs() }
            val dest = File(dir, "gallery_${System.currentTimeMillis()}.jpg")
            requireContext().contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            }
            dest.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    private fun setPendingPhoto(path: String) {
        pendingPhotoPath = path
        val bmp = BitmapFactory.decodeFile(path)
        if (bmp != null) {
            binding.ivPendingPhoto.setImageBitmap(bmp)
            binding.boxPhotoPreview.visibility = View.VISIBLE
        }
    }

    private fun clearPendingPhoto() {
        pendingPhotoPath = null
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
        val photo = pendingPhotoPath
        clearPendingPhoto()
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
            activity?.runOnUiThread {
                if (!isAdded || _binding == null) return@runOnUiThread
                isSending = false
                binding.boxMentorLoading.visibility = View.GONE
                binding.btnSendMentor.isEnabled = true

                val mentorMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = reply.text,
                    triage = reply.triage
                )
                messages.add(mentorMsg)
                act.prefs.saveChatHistory(messages)
                act.prefs.awardPoints(
                    type = PointActionType.MENTOR_ASKED,
                    dedupKey = "mentor_ask",
                    label = getString(R.string.points_reason_mentor)
                )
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
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_CONTEXT_PROMPT = "context_prompt"
        private const val ARG_FROM_STEP = "from_step"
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
