package com.example.borewellwaterqualityapp.ui

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.borewellwaterqualityapp.R
import com.example.borewellwaterqualityapp.data.models.UserProfile
import com.example.borewellwaterqualityapp.databinding.FragmentProfileBinding
import com.example.borewellwaterqualityapp.ui.auth.AuthActivity
import com.example.borewellwaterqualityapp.viewmodel.ProfileViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.util.Calendar

@AndroidEntryPoint
class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: ProfileViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupBorewellTypeDropdown()
        observeViewModel()
        setupListeners()
    }

    private fun setupBorewellTypeDropdown() {
        val types = arrayOf(
            getString(R.string.type_domestic),
            getString(R.string.type_agricultural),
            getString(R.string.type_industrial),
            getString(R.string.type_commercial)
        )
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, types)
        binding.borewellTypeDropdown.setAdapter(adapter)
    }

    private fun observeViewModel() {
        viewModel.userProfile.observe(viewLifecycleOwner) { profile ->
            profile?.let {
                binding.usernameEditText.setText(it.username)
                binding.emailEditText.setText(it.email)
                binding.contactEditText.setText(it.contactNumber)
                binding.altContactEditText.setText(it.alternateContactNumber)
                binding.locationEditText.setText(it.location)
                
                // Map stored type to localized string if possible, or just set it
                binding.borewellTypeDropdown.setText(it.borewellType, false)
                
                binding.depthEditText.setText(it.boreholeDepth?.toString() ?: "")
                binding.installDateEditText.setText(it.installationDate)
                binding.calibrationDateEditText.setText(it.lastCalibrationDate)
                binding.operatorIdText.text = getString(R.string.operator_id, it.userId.take(8).uppercase())
            }
        }
    }

    private fun setupListeners() {
        binding.installDateEditText.setOnClickListener {
            showDatePicker { date -> binding.installDateEditText.setText(date) }
        }

        binding.calibrationDateEditText.setOnClickListener {
            showDatePicker { date -> binding.calibrationDateEditText.setText(date) }
        }

        binding.saveProfileButton.setOnClickListener {
            val updatedProfile = UserProfile(
                userId = viewModel.userProfile.value?.userId ?: "",
                ownerName = "", // Removed per user request
                username = binding.usernameEditText.text.toString(),
                email = binding.emailEditText.text.toString(),
                contactNumber = binding.contactEditText.text.toString(),
                alternateContactNumber = binding.altContactEditText.text.toString(),
                location = binding.locationEditText.text.toString(),
                borewellType = binding.borewellTypeDropdown.text.toString(),
                motorHp = "", // Removed per user request
                boreholeDepth = binding.depthEditText.text.toString().toDoubleOrNull(),
                installationDate = binding.installDateEditText.text.toString(),
                lastCalibrationDate = binding.calibrationDateEditText.text.toString(),
                updatedAt = System.currentTimeMillis()
            )
            
            viewModel.updateProfile(updatedProfile)
            Toast.makeText(context, getString(R.string.recalibration_complete), Toast.LENGTH_SHORT).show()
        }

        binding.signOutButton.setOnClickListener {
            viewModel.signOut()
            navigateToLogin()
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(requireContext(), AuthActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(requireContext(), { _, year, month, dayOfMonth ->
            onDateSelected("$dayOfMonth/${month + 1}/$year")
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
