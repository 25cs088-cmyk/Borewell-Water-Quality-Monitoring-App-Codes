package com.example.borewellwaterqualityapp.ui

import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.borewellwaterqualityapp.R
import com.example.borewellwaterqualityapp.data.models.SensorData
import com.example.borewellwaterqualityapp.databinding.FragmentDataBinding
import com.example.borewellwaterqualityapp.ui.data.HistoryAdapter
import com.example.borewellwaterqualityapp.viewmodel.HomeViewModel
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class DataFragment : Fragment() {
    private var _binding: FragmentDataBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: HomeViewModel by viewModels()
    private lateinit var historyAdapter: HistoryAdapter
    private var currentParameter = "pH"
    private var currentTimeframe = "Last 20 Readings"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDataBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupDropdowns()
        setupRecyclerView()
        setupChart()
        observeViewModel()
    }

    private fun setupDropdowns() {
        val safeContext = context ?: return
        val parameters = arrayOf("pH", "TDS", "Turbidity", "ORP", "Lead", "Arsenic", "Mercury", "Copper", "Iron", "Biosensor")
        val pAdapter = ArrayAdapter(safeContext, android.R.layout.simple_spinner_dropdown_item, parameters)
        binding.parameterDropdown.setAdapter(pAdapter)
        binding.parameterDropdown.setText(parameters[0], false)
        binding.parameterDropdown.setOnItemClickListener { _, _, position, _ ->
            currentParameter = parameters[position]
            triggerUpdate()
        }

        val timeframes = arrayOf("Last 6 Hours", "Last 24 Hours", "One Week", "One Month", "Last 20 Readings")
        val tAdapter = ArrayAdapter(safeContext, android.R.layout.simple_spinner_dropdown_item, timeframes)
        binding.timeframeDropdown.setAdapter(tAdapter)
        binding.timeframeDropdown.setText(timeframes[4], false)
        binding.timeframeDropdown.setOnItemClickListener { _, _, position, _ ->
            currentTimeframe = timeframes[position]
            triggerUpdate()
        }
    }

    private fun setupRecyclerView() {
        historyAdapter = HistoryAdapter(currentParameter)
        binding.historyRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = historyAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupChart() {
        val safeContext = context ?: return
        
        val typedValue = TypedValue()
        safeContext.theme.resolveAttribute(com.google.android.material.R.attr.colorOnSurface, typedValue, true)
        val textColor = typedValue.data
        
        binding.lineChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            
            // UI Perfection: Enhanced interactivity
            setDrawGridBackground(false)
            setDrawBorders(false)
            
            xAxis.apply {
                this.textColor = textColor
                setDrawGridLines(false)
            }
            axisLeft.apply {
                this.textColor = textColor
                setDrawGridLines(true)
            }
            axisRight.isEnabled = false
            legend.textColor = textColor
            
            setNoDataText(getString(R.string.ai_analyzing))
            setNoDataTextColor(textColor)
        }
    }

    private fun observeViewModel() {
        viewModel.allSensorData.observe(viewLifecycleOwner) { dataList ->
            if (dataList != null && _binding != null) {
                triggerUpdate(dataList)
            }
        }
    }

    private fun triggerUpdate(dataList: List<SensorData>? = viewModel.allSensorData.value) {
        if (dataList.isNullOrEmpty() || _binding == null) return

        viewLifecycleOwner.lifecycleScope.launch {
            val filteredData = withContext(Dispatchers.Default) {
                filterByTimeframe(dataList)
            }
            
            val entries = withContext(Dispatchers.Default) {
                prepareChartEntries(filteredData)
            }

            if (_binding != null) {
                updateUI(filteredData, entries)
            }
        }
    }

    private fun updateUI(filteredData: List<SensorData>, entries: List<Entry>) {
        if (!isAdded || _binding == null) return
        
        updateChart(entries)
        if (::historyAdapter.isInitialized) {
            historyAdapter.updateParameter(currentParameter)
            historyAdapter.submitList(filteredData)
        }

        binding.historyRecyclerView.visibility = if (filteredData.isEmpty()) View.GONE else View.VISIBLE
        
        binding.graphTitle.text = try {
            getString(R.string.analysis_title_formatted, currentParameter, currentTimeframe)
        } catch (e: Exception) {
            "$currentParameter Analysis"
        }
    }

    private fun filterByTimeframe(dataList: List<SensorData>): List<SensorData> {
        val now = System.currentTimeMillis()
        val day = 24 * 60 * 60 * 1000L

        return when (currentTimeframe) {
            "Last 6 Hours" -> dataList.filter { now - it.timestamp <= 6 * 3600000L }
            "Last 24 Hours" -> dataList.filter { now - it.timestamp <= day }
            "One Week" -> dataList.filter { now - it.timestamp <= 7 * day }
            "One Month" -> dataList.filter { now - it.timestamp <= 30 * day }
            else -> dataList.take(20)
        }.reversed()
    }

    private fun prepareChartEntries(dataList: List<SensorData>): List<Entry> {
        return dataList.mapIndexed { index, sensorData ->
            val value = when (currentParameter) {
                "pH" -> sensorData.pH
                "TDS" -> sensorData.tds
                "Turbidity" -> sensorData.turbidity
                "ORP" -> sensorData.orp
                "Lead" -> sensorData.lead
                "Arsenic" -> sensorData.arsenic
                "Mercury" -> sensorData.mercury
                "Copper" -> sensorData.copper
                "Iron" -> sensorData.iron
                "Biosensor" -> sensorData.biosensor
                else -> 0.0
            }
            Entry(index.toFloat(), value.toFloat())
        }
    }

    private fun updateChart(entries: List<Entry>) {
        val safeBinding = _binding ?: return
        if (entries.isEmpty()) {
            safeBinding.lineChart.clear()
            return
        }

        val safeContext = context ?: return

        try {
            val dataSet = LineDataSet(entries, currentParameter).apply {
                val color = ContextCompat.getColor(safeContext, R.color.primary_purple)
                setColor(color)
                setCircleColor(color)
                lineWidth = 2.5f
                circleRadius = 4f
                setDrawCircleHole(true)
                valueTextColor = color
                mode = LineDataSet.Mode.CUBIC_BEZIER
                setDrawFilled(true)
                fillAlpha = 40
                fillColor = color
                
                // Perfection: Smooth highlighting
                highLightColor = color
                setDrawHorizontalHighlightIndicator(false)
                setDrawVerticalHighlightIndicator(true)
            }

            safeBinding.lineChart.data = LineData(dataSet)
            safeBinding.lineChart.animateX(500)
            safeBinding.lineChart.invalidate()
        } catch (e: Exception) {
            Log.e("DataFragment", "Error updating chart", e)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
