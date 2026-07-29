package com.example.borewellwaterqualityapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.borewellwaterqualityapp.R
import com.example.borewellwaterqualityapp.data.models.AlertNotification
import com.example.borewellwaterqualityapp.databinding.FragmentAlertsBinding
import com.example.borewellwaterqualityapp.ui.alerts.AlertAdapter
import com.example.borewellwaterqualityapp.viewmodel.AlertViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AlertsFragment : Fragment() {
    private var _binding: FragmentAlertsBinding? = null
    private val binding get() = _binding!!
    
    private val alertViewModel: AlertViewModel by viewModels()
    private val adapter by lazy { AlertAdapter() }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAlertsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupToolbar()
        setupRecyclerView()
        observeViewModels()
    }

    private fun setupToolbar() {
        binding.toolbar.inflateMenu(R.menu.fragment_alerts)
        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_clear_all) {
                showClearConfirmDialog()
                true
            } else false
        }
    }

    private fun showClearConfirmDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Clear History")
            .setMessage("Remove all alert logs? This will unstick the dashboard if it was slow.")
            .setPositiveButton("Clear All") { _, _ -> alertViewModel.clearAllAlerts() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setupRecyclerView() {
        binding.alertsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@AlertsFragment.adapter
            setHasFixedSize(true)
            itemAnimator = null // Performance boost
        }
    }

    private fun observeViewModels() {
        alertViewModel.alerts.observe(viewLifecycleOwner) { alerts ->
            if (alerts.isNullOrEmpty()) {
                binding.emptyAlertsText.visibility = View.VISIBLE
                binding.alertsRecyclerView.visibility = View.GONE
            } else {
                binding.emptyAlertsText.visibility = View.GONE
                binding.alertsRecyclerView.visibility = View.VISIBLE
                adapter.submitList(alerts)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
