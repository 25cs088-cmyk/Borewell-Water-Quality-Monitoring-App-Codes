package com.example.borewellwaterqualityapp.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.borewellwaterqualityapp.R
import com.example.borewellwaterqualityapp.data.models.AlertNotification
import com.example.borewellwaterqualityapp.data.models.SensorData
import com.example.borewellwaterqualityapp.data.models.WHOLimits
import com.example.borewellwaterqualityapp.data.repository.AlertRepository
import com.example.borewellwaterqualityapp.data.repository.SensorRepository
import com.example.borewellwaterqualityapp.data.repository.UserRepository
import com.example.borewellwaterqualityapp.util.AiEngine
import com.example.borewellwaterqualityapp.util.NotificationHelper
import com.example.borewellwaterqualityapp.util.PreferenceManager
import com.example.borewellwaterqualityapp.util.SmsHelper
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val sensorRepository: SensorRepository,
    private val alertRepository: AlertRepository,
    private val userRepository: UserRepository,
    private val smsHelper: SmsHelper,
    private val notificationHelper: NotificationHelper,
    private val preferenceManager: PreferenceManager,
    private val auth: FirebaseAuth,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val latestSensorData = sensorRepository.getLatestLocalSensorData().asLiveData()
    val allSensorData = sensorRepository.getAllLocalSensorData().asLiveData()

    private val _aiInsights = MutableLiveData<String>()
    val aiInsights: LiveData<String> = _aiInsights

    private val _safetyScore = MutableLiveData<Int>()
    val safetyScore: LiveData<Int> = _safetyScore

    init {
        syncRemoteData()
    }

    private fun syncRemoteData() {
        viewModelScope.launch {
            sensorRepository.getRemoteSensorData().collectLatest { remoteData ->
                // Remote data processing - skip saving and alerts as per request
                // We only want the simulator to affect the system now.
                remoteData?.let { processSensorData(it, isManual = false) }
            }
        }
    }

    fun insertManualData(data: SensorData) {
        viewModelScope.launch(Dispatchers.IO) {
            Log.d("HomeViewModel", "Advanced AI Stimulation Triggered: ${data.userId}")
            processSensorData(data, isManual = true)
        }
    }

    private suspend fun processSensorData(data: SensorData, isManual: Boolean) {
        val isSimulator = isManual || data.userId == "SIMULATOR_FAB"
        
        // 1. Dashboard & Graph Telemetry: 
        // User wants graph dashboard to show readings stimulated by Advanced AI stimulator.
        if (isSimulator) {
            sensorRepository.saveSensorData(data)
        }
        
        // 2. AI Processing
        val score = AiEngine.calculateSafetyScore(data)
        val anomalies = AiEngine.detectAnomalies(data)
        
        // 3. ALERT CONDITION: 
        // Trigger alert and system notifications ONLY for the Advanced AI Stimulator.
        if (isSimulator) {
            _safetyScore.postValue(score)
            val recommendation = AiEngine.getLocalizedRecommendation(context, score, anomalies)
            _aiInsights.postValue(recommendation)
            
            triggerSystemAlerts(data, score, anomalies, true)
        }
    }

    private suspend fun triggerSystemAlerts(data: SensorData, score: Int, anomalies: List<String>, isManual: Boolean) {
        val currentUserId = auth.currentUser?.uid ?: "test_user"
        val profile = userRepository.getLocalUserProfile(currentUserId).firstOrNull()
        val phone = profile?.contactNumber ?: ""

        val riskLevel: String = when {
            score < 40 -> "CRITICAL"
            score < 70 -> "HIGH RISK"
            score < 100 -> "LOW RISK"
            else -> "SAFE"
        }

        val title = when (riskLevel) {
            "CRITICAL" -> context.getString(R.string.alert_title_critical)
            "SAFE" -> "System Check: Safe"
            else -> context.getString(R.string.alert_title_warning)
        }

        val recommendation = AiEngine.getLocalizedRecommendation(context, score, anomalies)
        val message = context.getString(R.string.alert_message_template, score, recommendation)

        // Map primary anomaly for history tracking
        val primaryAnomaly = anomalies.firstOrNull() ?: if (score >= 100) "Safety Score" else "General Quality"
        val (valAtIssue, limitAtIssue) = when (primaryAnomaly) {
            "pH" -> data.pH to 8.5
            "TDS" -> data.tds to WHOLimits.TDS_MAX
            "Turbidity" -> data.turbidity to WHOLimits.TURBIDITY_MAX
            "Lead" -> data.lead to WHOLimits.LEAD_MAX
            "Arsenic" -> data.arsenic to WHOLimits.ARSENIC_MAX
            "Mercury" -> data.mercury to WHOLimits.MERCURY_MAX
            "Copper" -> data.copper to WHOLimits.COPPER_MAX
            "Iron" -> data.iron to WHOLimits.IRON_MAX
            "Pathogens" -> data.biosensor to WHOLimits.BIOSENSOR_MAX
            "ORP" -> data.orp to WHOLimits.ORP_MIN
            else -> score.toDouble() to 100.0
        }

        val alert = AlertNotification(
            userId = currentUserId,
            title = title,
            message = message,
            riskLevel = riskLevel,
            affectedParameter = primaryAnomaly,
            parameterValue = valAtIssue,
            whoLimit = limitAtIssue,
            timestamp = System.currentTimeMillis()
        )
        
        // 1. Save to Alerts History Database
        alertRepository.triggerNewAlert(alert)
        
        // 2. Dispatch UI notification (Stacked as requested)
        viewModelScope.launch(Dispatchers.Main) {
            notificationHelper.sendAlert(title, message)
        }

        // 3. SMS for high risks
        if (phone.isNotBlank() && (riskLevel == "CRITICAL" || riskLevel == "HIGH RISK")) {
            smsHelper.sendAlertSms(phone, "[Borewell Sentinel] $title: $message")
        }
    }
}
