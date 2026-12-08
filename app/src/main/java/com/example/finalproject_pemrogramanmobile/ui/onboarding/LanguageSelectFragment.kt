package com.example.finalproject_pemrogramanmobile.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.databinding.FragmentLanguageSelectBinding
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress

class LanguageSelectFragment : Fragment() {

    private var _binding: FragmentLanguageSelectBinding? = null
    private val binding get() = _binding!!
    private var selectedLanguage: AppLanguage = AppLanguage.ENGLISH

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLanguageSelectBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = requireActivity() as MainActivity
        val savedTag = savedInstanceState?.getString(KEY_SELECTED_LANG)
        selectedLanguage = if (savedTag != null) {
            AppLanguage.fromTag(savedTag)
        } else {
            act.prefs.language
        }
        renderSelection()

        binding.cardEnglish.attachApplePress(scaleDown = 0.97f)
        binding.cardIndonesian.attachApplePress(scaleDown = 0.97f)
        binding.btnContinue.attachApplePress(scaleDown = 0.98f)

        binding.cardEnglish.setOnClickListener {
            selectedLanguage = AppLanguage.ENGLISH
            renderSelection()
        }

        binding.cardIndonesian.setOnClickListener {
            selectedLanguage = AppLanguage.INDONESIAN
            renderSelection()
        }

        binding.btnContinue.setOnClickListener {
            act.onLanguageChosen(selectedLanguage)
        }

        animateStaggerEntrance(
            binding.boxLangBrand,
            binding.tvLangTitle,
            binding.boxLangPills,
            binding.cardEnglish,
            binding.cardIndonesian,
            binding.btnContinue
        )
    }

    private fun renderSelection() {
        val isEn = selectedLanguage == AppLanguage.ENGLISH
        binding.cardEnglish.setBackgroundResource(
            if (isEn) R.drawable.bg_card_selected else R.drawable.bg_card_unselected
        )
        binding.cardIndonesian.setBackgroundResource(
            if (!isEn) R.drawable.bg_card_selected else R.drawable.bg_card_unselected
        )
        binding.ivCheckEnglish.visibility = if (isEn) View.VISIBLE else View.INVISIBLE
        binding.ivCheckIndonesian.visibility = if (!isEn) View.VISIBLE else View.INVISIBLE
        binding.btnContinue.text = if (isEn) "Continue" else "Lanjut"
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_SELECTED_LANG, selectedLanguage.tag)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val KEY_SELECTED_LANG = "selected_lang"
    }
}
