package com.example.borewellwaterqualityapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.borewellwaterqualityapp.R
import com.example.borewellwaterqualityapp.databinding.FragmentSettingsBinding
import com.example.borewellwaterqualityapp.ui.auth.AuthActivity
import com.example.borewellwaterqualityapp.viewmodel.SettingsViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        val prefs = viewModel.preferenceManager
        binding.darkModeSwitch.isChecked = prefs.isDarkMode
        binding.soundSwitch.isChecked = prefs.soundEnabled
        binding.vibrationSwitch.isChecked = prefs.vibrationEnabled
        
        val currentLang = when(prefs.language) {
            "hi" -> getString(R.string.hindi)
            "ta" -> getString(R.string.tamil)
            "te" -> getString(R.string.telugu)
            else -> getString(R.string.english_us)
        }
        binding.languageSelectionText.text = currentLang
    }

    private fun setupListeners() {
        binding.darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleDarkMode(isChecked)
        }

        binding.soundSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleSound(isChecked)
        }

        binding.vibrationSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleVibration(isChecked)
        }

        binding.languageCard.setOnClickListener {
            showLanguageDialog()
        }

        binding.signOutButton.setOnClickListener {
            viewModel.signOut()
            navigateToLogin()
        }
    }

    private fun showLanguageDialog() {
        val languages = arrayOf(
            getString(R.string.english_us),
            getString(R.string.hindi),
            getString(R.string.tamil),
            getString(R.string.telugu)
        )
        val langCodes = arrayOf("en", "hi", "ta", "te")
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.system_language)
            .setItems(languages) { _, which ->
                viewModel.setLanguage(langCodes[which])
            }
            .show()
    }

    private fun navigateToLogin() {
        val intent = Intent(requireContext(), AuthActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
