package com.example.finalproject_pemrogramanmobile.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.local.AuthErrorReason
import com.example.finalproject_pemrogramanmobile.data.local.AuthResult
import com.example.finalproject_pemrogramanmobile.databinding.FragmentAuthBinding
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress

class AuthFragment : Fragment() {

    private var _binding: FragmentAuthBinding? = null
    private val binding get() = _binding!!
    private var isCreateMode = true

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAuthBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = requireActivity() as MainActivity
        if (savedInstanceState != null) {
            isCreateMode = savedInstanceState.getBoolean(KEY_CREATE_MODE, true)
        }

        renderMode()

        binding.btnModeCreate.setOnClickListener {
            if (!isCreateMode) {
                isCreateMode = true
                clearError()
                renderMode()
            }
        }
        binding.btnModeSignIn.setOnClickListener {
            if (isCreateMode) {
                isCreateMode = false
                clearError()
                renderMode()
            }
        }

        binding.btnSubmitAuth.attachApplePress(scaleDown = 0.98f)
        binding.btnGuest.attachApplePress(scaleDown = 0.98f)

        binding.btnSubmitAuth.setOnClickListener {
            clearError()
            val nick = binding.etNickname.text?.toString().orEmpty()
            val user = binding.etUsername.text?.toString().orEmpty()
            val pass = binding.etPassword.text?.toString().orEmpty()

            val result = if (isCreateMode) {
                act.prefs.createAccount(nick, user, pass)
            } else {
                act.prefs.signIn(user, pass)
            }

            when (result) {
                is AuthResult.Success -> act.onAuthCompleted()
                is AuthResult.Error -> showError(result.reason)
            }
        }

        binding.btnGuest.setOnClickListener {
            act.prefs.signInAsGuest(getString(R.string.guest_default_name))
            act.onAuthCompleted()
        }

        binding.btnChangeLanguage.setOnClickListener {
            act.openLanguageSelect()
        }

        animateStaggerEntrance(
            binding.boxAuthBrand,
            binding.tvAuthTitle,
            binding.cardAuthForm,
            binding.btnGuest
        )
    }

    private fun renderMode() {
        val ctx = requireContext()
        val activeColor = ContextCompat.getColor(ctx, R.color.rely_text_primary)
        val inactiveColor = ContextCompat.getColor(ctx, R.color.rely_text_secondary)

        if (isCreateMode) {
            binding.btnModeCreate.setBackgroundResource(R.drawable.bg_segmented_active)
            binding.btnModeCreate.setTextColor(activeColor)
            binding.btnModeSignIn.background = null
            binding.btnModeSignIn.setTextColor(inactiveColor)
        } else {
            binding.btnModeSignIn.setBackgroundResource(R.drawable.bg_segmented_active)
            binding.btnModeSignIn.setTextColor(activeColor)
            binding.btnModeCreate.background = null
            binding.btnModeCreate.setTextColor(inactiveColor)
        }

        binding.tilNickname.visibility = if (isCreateMode) View.VISIBLE else View.GONE
        binding.btnSubmitAuth.setText(
            if (isCreateMode) R.string.auth_btn_create else R.string.auth_btn_signin
        )
    }

    private fun clearError() {
        binding.tvAuthError.visibility = View.GONE
        binding.tvAuthError.text = ""
    }

    private fun showError(reason: AuthErrorReason) {
        val msgRes = when (reason) {
            AuthErrorReason.EMPTY_NICKNAME -> R.string.auth_error_empty_nickname
            AuthErrorReason.EMPTY_USERNAME -> R.string.auth_error_empty_username
            AuthErrorReason.INVALID_USERNAME -> R.string.auth_error_invalid_username
            AuthErrorReason.SHORT_PASSWORD -> R.string.auth_error_short_password
            AuthErrorReason.WRONG_CREDENTIALS -> R.string.auth_error_wrong_credentials
            AuthErrorReason.USER_EXISTS -> R.string.auth_error_user_exists
        }
        binding.tvAuthError.setText(msgRes)
        binding.tvAuthError.visibility = View.VISIBLE
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_CREATE_MODE, isCreateMode)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val KEY_CREATE_MODE = "create_mode"
    }
}
