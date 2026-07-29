package com.example.borewellwaterqualityapp.util

import android.content.Context
import android.util.Log
import com.example.borewellwaterqualityapp.R
import com.example.borewellwaterqualityapp.data.models.SensorData
import com.example.borewellwaterqualityapp.data.models.WHOLimits
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.channels.FileChannel

object AiEngine {
    private var interpreter: Interpreter? = null

    suspend fun initialize(context: Context, modelFileName: String = "water_quality_model.tflite") {
        withContext(Dispatchers.IO) {
            try {
                val assetManager = context.applicationContext.assets
                val fileDescriptor = assetManager.openFd(modelFileName)
                val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
                val fileChannel = inputStream.channel
                val modelBuffer = fileChannel.map(FileChannel.MapMode.READ_ONLY, fileDescriptor.startOffset, fileDescriptor.length)
                interpreter = Interpreter(modelBuffer)
                Log.d("AiEngine", "TFLite Model Loaded Successfully")
            } catch (e: Exception) {
                Log.e("AiEngine", "TFLite Init Fail: ${e.message}")
            }
        }
    }

    suspend fun calculateSafetyScore(data: SensorData): Int = withContext(Dispatchers.Default) {
        val scores = mutableMapOf<String, Double>()
        
        // Basic Parameters
        scores["pH"] = compareRange(data.pH, WHOLimits.PH_MIN, WHOLimits.PH_MAX)
        scores["TDS"] = compareMax(data.tds, WHOLimits.TDS_MAX)
        scores["Turbidity"] = compareMax(data.turbidity, WHOLimits.TURBIDITY_MAX)
        scores["ORP"] = compareMin(data.orp, WHOLimits.ORP_MIN)
        
        // Heavy Metals & Toxins (Extremely Weighted)
        scores["Lead"] = compareMax(data.lead, WHOLimits.LEAD_MAX)
        scores["Arsenic"] = compareMax(data.arsenic, WHOLimits.ARSENIC_MAX)
        scores["Mercury"] = compareMax(data.mercury, WHOLimits.MERCURY_MAX)
        scores["Copper"] = compareMax(data.copper, WHOLimits.COPPER_MAX)
        scores["Iron"] = compareMax(data.iron, WHOLimits.IRON_MAX)
        
        // Biological / Bacterial Indicator
        scores["Biosensor"] = compareMax(data.biosensor, WHOLimits.BIOSENSOR_MAX)

        // Sensitive Scoring Algorithm
        val minScore = scores.values.minOrNull() ?: 1.0
        val avgScore = scores.values.average()
        
        // If any single parameter is dangerous, the score drops drastically
        var finalScore = (minScore * 0.85 + avgScore * 0.15)
        
        // Immediate Critical Override for dangerous contaminants
        if (data.lead > WHOLimits.LEAD_MAX * 1.5 || 
            data.arsenic > WHOLimits.ARSENIC_MAX * 1.5 || 
            data.mercury > WHOLimits.MERCURY_MAX ||
            data.biosensor > WHOLimits.BIOSENSOR_MAX) {
            finalScore = minOf(finalScore, 0.35)
        }

        (finalScore * 100).toInt().coerceIn(0, 100)
    }

    private fun compareRange(value: Double, min: Double, max: Double): Double {
        if (value < min || value > max) return 0.5 
        val center = (min + max) / 2.0
        val dist = Math.abs(value - center)
        val maxSafeDist = (max - min) / 2.0
        return if (dist < maxSafeDist * 0.5) 1.0 else 0.9
    }

    private fun compareMax(value: Double, limit: Double): Double {
        return when {
            value > limit * 3.0 -> 0.1
            value > limit * 1.5 -> 0.4
            value > limit -> 0.6
            value > limit * 0.9 -> 0.9
            else -> 1.0
        }
    }

    private fun compareMin(value: Double, limit: Double): Double {
        return when {
            value < limit * 0.3 -> 0.1
            value < limit * 0.6 -> 0.4
            value < limit -> 0.7
            else -> 1.0
        }
    }

    suspend fun detectAnomalies(data: SensorData): List<String> = withContext(Dispatchers.Default) {
        val list = mutableListOf<String>()
        if (data.pH < WHOLimits.PH_MIN || data.pH > WHOLimits.PH_MAX) list.add("pH")
        if (data.tds > WHOLimits.TDS_MAX) list.add("TDS")
        if (data.turbidity > WHOLimits.TURBIDITY_MAX) list.add("Turbidity")
        if (data.orp < WHOLimits.ORP_MIN) list.add("ORP")
        if (data.lead > WHOLimits.LEAD_MAX) list.add("Lead")
        if (data.arsenic > WHOLimits.ARSENIC_MAX) list.add("Arsenic")
        if (data.mercury > WHOLimits.MERCURY_MAX) list.add("Mercury")
        if (data.copper > WHOLimits.COPPER_MAX) list.add("Copper")
        if (data.iron > WHOLimits.IRON_MAX) list.add("Iron")
        if (data.biosensor > WHOLimits.BIOSENSOR_MAX) list.add("Pathogens")
        list
    }

    fun getLocalizedRecommendation(context: Context, score: Int, anomalies: List<String>): String {
        val anomaliesStr = if (anomalies.isNotEmpty()) anomalies.joinToString(", ") else ""
        return when {
            score >= 98 && anomalies.isEmpty() -> context.getString(R.string.recommendation_safe)
            score >= 70 -> context.getString(R.string.recommendation_marginal, if (anomaliesStr.isEmpty()) "Minor variance" else anomaliesStr)
            score >= 40 -> context.getString(R.string.recommendation_unsafe, if (anomaliesStr.isEmpty()) "Contamination" else anomaliesStr)
            else -> context.getString(R.string.recommendation_critical, if (anomaliesStr.isEmpty()) "Severe Hazards" else anomaliesStr)
        }
    }
}
