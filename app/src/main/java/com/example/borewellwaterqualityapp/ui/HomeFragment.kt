package com.example.borewellwaterqualityapp.ui

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.borewellwaterqualityapp.R
import com.example.borewellwaterqualityapp.data.models.SensorData
import com.example.borewellwaterqualityapp.data.models.WHOLimits
import com.example.borewellwaterqualityapp.databinding.FragmentHomeBinding
import com.example.borewellwaterqualityapp.viewmodel.HomeViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupSensorCards()
        observeViewModel()
        setupFab()
    }

    private fun setupFab() {
        binding.fabManualInput.setOnClickListener {
            showManualInputDialog()
        }
    }

    private fun showManualInputDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_manual_input, null)
        
        // Preset unsafe values for immediate feedback as requested for simulation
        dialogView.findViewById<EditText>(R.id.et_ph)?.setText("10.8")
        dialogView.findViewById<EditText>(R.id.et_tds)?.setText("1250")
        dialogView.findViewById<EditText>(R.id.et_turbidity)?.setText("12.5")

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Advanced AI Simulator")
            .setMessage("Configure sensor parameters to stimulate a system-wide alert.")
            .setView(dialogView)
            .setPositiveButton("Stimulate Alert") { _, _ ->
                try {
                    val ph = dialogView.findViewById<EditText>(R.id.et_ph).text.toString().toDoubleOrNull() ?: 7.0
                    val tds = dialogView.findViewById<EditText>(R.id.et_tds).text.toString().toDoubleOrNull() ?: 300.0
                    val turbidity = dialogView.findViewById<EditText>(R.id.et_turbidity).text.toString().toDoubleOrNull() ?: 1.0
                    val orp = dialogView.findViewById<EditText>(R.id.et_orp).text.toString().toDoubleOrNull() ?: 250.0
                    val biosensor = dialogView.findViewById<EditText>(R.id.et_biosensor).text.toString().toDoubleOrNull() ?: 0.1
                    
                    val lead = dialogView.findViewById<EditText>(R.id.et_lead)?.text.toString().toDoubleOrNull() ?: 0.001
                    val arsenic = dialogView.findViewById<EditText>(R.id.et_arsenic)?.text.toString().toDoubleOrNull() ?: 0.001
                    val mercury = dialogView.findViewById<EditText>(R.id.et_mercury)?.text.toString().toDoubleOrNull() ?: 0.0001
                    val copper = dialogView.findViewById<EditText>(R.id.et_copper)?.text.toString().toDoubleOrNull() ?: 0.1
                    val iron = dialogView.findViewById<EditText>(R.id.et_iron)?.text.toString().toDoubleOrNull() ?: 0.05

                    val manualData = SensorData(
                        userId = "SIMULATOR_FAB",
                        pH = ph, tds = tds, turbidity = turbidity, orp = orp, 
                        biosensor = biosensor, lead = lead, arsenic = arsenic,
                        mercury = mercury, copper = copper, iron = iron,
                        timestamp = System.currentTimeMillis()
                    )
                    
                    viewModel.insertManualData(manualData)
                    Toast.makeText(context, "Alert Stimulated Successfully", Toast.LENGTH_SHORT).show()
                    
                } catch (e: Exception) {
                    Log.e("HomeFragment", "Simulator Error", e)
                    Toast.makeText(context, "Error processing simulation", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setupSensorCards() {
        binding.turbidityCard.sensorLabel.text = "TURBIDITY"
        binding.turbidityCard.sensorIcon.setImageResource(android.R.drawable.ic_menu_info_details)
        binding.turbidityCard.sensorLimit.text = "WHO Limit: ${WHOLimits.TURBIDITY_MAX}"

        binding.tdsCard.sensorLabel.text = "TDS"
        binding.tdsCard.sensorIcon.setImageResource(android.R.drawable.ic_menu_agenda)
        binding.tdsCard.sensorLimit.text = "WHO Limit: ${WHOLimits.TDS_MAX}"

        binding.orpCard.sensorLabel.text = "ORP"
        binding.orpCard.sensorIcon.setImageResource(android.R.drawable.ic_menu_compass)
        binding.orpCard.sensorLimit.text = "WHO Limit: >${WHOLimits.ORP_MIN}"

        // Fixed: Corrected label from TEMPERATURE to BIOSENSOR
        binding.biosensorCard.sensorLabel.text = "BIOSENSOR"
        binding.biosensorCard.sensorIcon.setImageResource(android.R.drawable.ic_menu_help)
        binding.biosensorCard.sensorLimit.text = "WHO Limit: ${WHOLimits.BIOSENSOR_MAX}"
    }

    private fun observeViewModel() {
        viewModel.latestSensorData.observe(viewLifecycleOwner) { data ->
            if (_binding != null) {
                data?.let { displayData(it) }
            }
        }
    }

    private fun displayData(data: SensorData) {
        val safeBinding = _binding ?: return
        
        safeBinding.phValue.text = String.format(Locale.US, "%.2f", data.pH)
        safeBinding.phProgress.progress = ((data.pH / 14.0) * 100).toInt()
        
        safeBinding.turbidityCard.sensorValue.text = String.format(Locale.US, "%.1f", data.turbidity)
        safeBinding.tdsCard.sensorValue.text = String.format(Locale.US, "%.0f", data.tds)
        safeBinding.orpCard.sensorValue.text = String.format(Locale.US, "%.0f", data.orp)
        safeBinding.biosensorCard.sensorValue.text = String.format(Locale.US, "%.1f", data.biosensor) 
        
        updateMetalRow(safeBinding.leadStatus.metalLabel, safeBinding.leadStatus.metalValue, safeBinding.leadStatus.metalStatus, "LEAD", data.lead, WHOLimits.LEAD_MAX)
        updateMetalRow(safeBinding.arsenicStatus.metalLabel, safeBinding.arsenicStatus.metalValue, safeBinding.arsenicStatus.metalStatus, "ARSENIC", data.arsenic, WHOLimits.ARSENIC_MAX)
        updateMetalRow(safeBinding.mercuryStatus.metalLabel, safeBinding.mercuryStatus.metalValue, safeBinding.mercuryStatus.metalStatus, "MERCURY", data.mercury, WHOLimits.MERCURY_MAX)
        updateMetalRow(safeBinding.copperStatus.metalLabel, safeBinding.copperStatus.metalValue, safeBinding.copperStatus.metalStatus, "COPPER", data.copper, WHOLimits.COPPER_MAX)
        updateMetalRow(safeBinding.ironStatus.metalLabel, safeBinding.ironStatus.metalValue, safeBinding.ironStatus.metalStatus, "IRON", data.iron, WHOLimits.IRON_MAX)
    }

    private fun updateMetalRow(labelTv: TextView, valueTv: TextView, statusTv: TextView, label: String, value: Double, limit: Double) {
        labelTv.text = label
        valueTv.text = String.format(Locale.US, "%.3f", value)
        val isSafe = value <= limit
        statusTv.text = if (isSafe) "PASS" else "FAIL"
        val color = if (isSafe) Color.parseColor("#6750A4") else Color.RED
        statusTv.setTextColor(color)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
