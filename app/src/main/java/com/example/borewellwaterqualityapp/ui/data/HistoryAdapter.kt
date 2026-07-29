package com.example.borewellwaterqualityapp.ui.data

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.borewellwaterqualityapp.data.models.SensorData
import com.example.borewellwaterqualityapp.databinding.ItemHistoryRowBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryAdapter(private var type: String) : ListAdapter<SensorData, HistoryAdapter.HistoryViewHolder>(HistoryDiffCallback()) {

    fun updateParameter(newType: String) {
        if (this.type != newType) {
            this.type = newType
            notifyDataSetChanged()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemHistoryRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(getItem(position), type)
    }

    class HistoryViewHolder(private val binding: ItemHistoryRowBinding) : RecyclerView.ViewHolder(binding.root) {
        private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        private val dateFormat = SimpleDateFormat("dd MMM", Locale.getDefault())

        fun bind(data: SensorData, type: String) {
            val date = Date(data.timestamp)
            binding.historyTime.text = timeFormat.format(date)
            binding.historyDate.text = dateFormat.format(date)
            
            binding.historyValue.text = when (type) {
                "pH" -> String.format(Locale.US, "%.2f pH", data.pH)
                "TDS" -> String.format(Locale.US, "%.0f mg/L", data.tds)
                "Turbidity" -> String.format(Locale.US, "%.1f NTU", data.turbidity)
                "ORP" -> String.format(Locale.US, "%.0f mV", data.orp)
                "Lead" -> String.format(Locale.US, "%.3f mg/L", data.lead)
                "Arsenic" -> String.format(Locale.US, "%.3f mg/L", data.arsenic)
                "Mercury" -> String.format(Locale.US, "%.3f mg/L", data.mercury)
                "Copper" -> String.format(Locale.US, "%.2f mg/L", data.copper)
                "Iron" -> String.format(Locale.US, "%.2f mg/L", data.iron)
                "Biosensor" -> String.format(Locale.US, "%.2f", data.biosensor)
                else -> ""
            }
        }
    }

    class HistoryDiffCallback : DiffUtil.ItemCallback<SensorData>() {
        override fun areItemsTheSame(oldItem: SensorData, newItem: SensorData): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: SensorData, newItem: SensorData): Boolean = oldItem == newItem
    }
}
