package com.example.finalproject_pemrogramanmobile.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.local.AppPreferences
import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.databinding.FragmentProfileSettingsBinding
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.animateStaggerEntrance
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress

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

        val activeColor = ContextCompat.getColor(requireContext(), R.color.rely_text_primary)
        val inactiveColor = ContextCompat.getColor(requireContext(), R.color.rely_text_secondary)

        fun renderSegments() {
            val isId = act.prefs.language == AppLanguage.INDONESIAN
            val langViews = listOf(
                binding.btnProfileLangEn to !isId,
                binding.btnProfileLangId to isId
            )
            langViews.forEach { (tab, selected) ->
                if (selected) {
                    tab.setBackgroundResource(R.drawable.bg_segmented_active)
                    tab.setTextColor(activeColor)
                } else {
                    tab.background = null
                    tab.setTextColor(inactiveColor)
                }
            }

            val mode = act.prefs.themeMode
            val themeViews = listOf(
                binding.btnThemeSystem to (mode != AppPreferences.THEME_LIGHT && mode != AppPreferences.THEME_DARK),
                binding.btnThemeLight to (mode == AppPreferences.THEME_LIGHT),
                binding.btnThemeDark to (mode == AppPreferences.THEME_DARK)
            )
            themeViews.forEach { (tab, selected) ->
                if (selected) {
                    tab.setBackgroundResource(R.drawable.bg_segmented_active)
                    tab.setTextColor(activeColor)
                } else {
                    tab.background = null
                    tab.setTextColor(inactiveColor)
                }
            }
        }

        renderSegments()

        listOf(
            binding.btnProfileLangEn,
            binding.btnProfileLangId,
            binding.btnThemeSystem,
            binding.btnThemeLight,
            binding.btnThemeDark
        ).forEach { it.attachApplePress(scaleDown = 0.97f) }

        binding.btnProfileLangEn.setOnClickListener {
            if (act.prefs.language != AppLanguage.ENGLISH) {
                act.applyLanguageAndReload(AppLanguage.ENGLISH)
            }
        }
        binding.btnProfileLangId.setOnClickListener {
            if (act.prefs.language != AppLanguage.INDONESIAN) {
                act.applyLanguageAndReload(AppLanguage.INDONESIAN)
            }
        }
        binding.btnThemeSystem.setOnClickListener {
            if (act.prefs.themeMode != AppPreferences.THEME_SYSTEM) {
                act.applyThemeAndReload(AppPreferences.THEME_SYSTEM)
            }
        }
        binding.btnThemeLight.setOnClickListener {
            if (act.prefs.themeMode != AppPreferences.THEME_LIGHT) {
                act.applyThemeAndReload(AppPreferences.THEME_LIGHT)
            }
        }
        binding.btnThemeDark.setOnClickListener {
            if (act.prefs.themeMode != AppPreferences.THEME_DARK) {
                act.applyThemeAndReload(AppPreferences.THEME_DARK)
            }
        }

        binding.switchSettingsStepVoice.isChecked = act.prefs.autoTtsOnWave
        binding.switchSettingsStepVoice.setOnCheckedChangeListener { _, isChecked ->
            act.prefs.autoTtsOnWave = isChecked
        }

        animateStaggerEntrance(binding.cardSettingsPrefs, binding.cardSettingsAbout)
    }

    override fun onResume() {
        super.onResume()
        val act = activity as? MainActivity ?: return
        if (_binding != null) {
            binding.switchSettingsStepVoice.isChecked = act.prefs.autoTtsOnWave
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
