package com.example.finalproject_pemrogramanmobile.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.local.AppPreferences
import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.databinding.FragmentProfileSettingsBinding

class SettingsFragment : Fragment() {

    private var _binding: FragmentProfileSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = requireActivity() as MainActivity

        val currentLang = act.prefs.language
        binding.toggleProfileLanguage.check(
            if (currentLang == AppLanguage.INDONESIAN) R.id.btnProfileLangId else R.id.btnProfileLangEn
        )
        binding.toggleProfileLanguage.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val target = if (checkedId == R.id.btnProfileLangId) {
                AppLanguage.INDONESIAN
            } else {
                AppLanguage.ENGLISH
            }
            if (target != act.prefs.language) {
                act.applyLanguageAndReload(target)
            }
        }

        val currentThemeBtn = when (act.prefs.themeMode) {
            AppPreferences.THEME_LIGHT -> R.id.btnThemeLight
            AppPreferences.THEME_DARK -> R.id.btnThemeDark
            else -> R.id.btnThemeSystem
        }
        binding.toggleProfileTheme.check(currentThemeBtn)
        binding.toggleProfileTheme.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val targetMode = when (checkedId) {
                R.id.btnThemeLight -> AppPreferences.THEME_LIGHT
                R.id.btnThemeDark -> AppPreferences.THEME_DARK
                else -> AppPreferences.THEME_SYSTEM
            }
            if (targetMode != act.prefs.themeMode) {
                act.applyThemeAndReload(targetMode)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
