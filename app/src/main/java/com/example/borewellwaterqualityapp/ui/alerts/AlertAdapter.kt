package com.example.borewellwaterqualityapp.ui.alerts

import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.borewellwaterqualityapp.data.models.AlertNotification
import com.example.borewellwaterqualityapp.databinding.ItemAlertBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AlertAdapter : ListAdapter<AlertNotification, AlertAdapter.AlertViewHolder>(AlertDiffCallback()) {

    private val dateFormat = SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault())
    
    private val colorCritical = Color.parseColor("#B00020")
    private val colorHighRisk = Color.parseColor("#D32F2F")
    private val colorLowRisk = Color.parseColor("#FB8C00")
    private val colorSafe = Color.parseColor("#4CAF50")

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlertViewHolder {
        val binding = ItemAlertBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AlertViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AlertViewHolder, position: Int) {
        try {
            holder.bind(getItem(position))
        } catch (e: Exception) {
            Log.e("AlertAdapter", "Error binding alert at pos $position", e)
        }
    }

    inner class AlertViewHolder(private val binding: ItemAlertBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(alert: AlertNotification) {
            binding.alertTitle.text = alert.title.ifEmpty { "System Alert" }
            binding.alertMessage.text = alert.message
            binding.alertTime.text = dateFormat.format(Date(alert.timestamp))
            
            val risk = alert.riskLevel.uppercase()
            binding.riskBadge.text = risk
            
            val param = alert.affectedParameter
            binding.paramLabel.text = "$param: "
            
            val unit = when (param) {
                "TDS" -> " mg/L"
                "Turbidity" -> " NTU"
                "ORP" -> " mV"
                "pH" -> ""
                "Safety Score", "Quality", "General Quality" -> "/100"
                else -> " mg/L"
            }

            val formattedValue = when (param) {
                "pH" -> String.format(Locale.US, "%.2f", alert.parameterValue)
                "TDS", "ORP" -> String.format(Locale.US, "%.0f", alert.parameterValue)
                "Safety Score", "Quality", "General Quality" -> alert.parameterValue.toInt().toString()
                else -> String.format(Locale.US, "%.3f", alert.parameterValue)
            }

            val limitInfo = if (alert.whoLimit > 0 && !param.contains("Score")) " (Limit: ${alert.whoLimit})" else ""
            binding.paramValue.text = "$formattedValue$unit$limitInfo"
            
            val (bgColor, textColor) = when (risk) {
                "CRITICAL" -> colorCritical to Color.WHITE
                "HIGH RISK" -> colorHighRisk to Color.WHITE
                "LOW RISK" -> colorLowRisk to Color.BLACK
                else -> colorSafe to Color.WHITE
            }

            binding.indicator.setBackgroundColor(bgColor)
            binding.riskBadge.setBackgroundColor(bgColor)
            binding.riskBadge.setTextColor(textColor)
            binding.paramValue.setTextColor(if (risk == "SAFE") colorSafe else bgColor)
            
            binding.root.alpha = if (alert.isRead) 0.7f else 1.0f
        }
    }

    class AlertDiffCallback : DiffUtil.ItemCallback<AlertNotification>() {
        override fun areItemsTheSame(oldItem: AlertNotification, newItem: AlertNotification) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: AlertNotification, newItem: AlertNotification) = oldItem == newItem
    }
}
