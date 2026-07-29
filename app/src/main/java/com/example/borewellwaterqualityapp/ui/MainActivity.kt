package com.example.borewellwaterqualityapp.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.borewellwaterqualityapp.R
import com.example.borewellwaterqualityapp.data.db.AlertDao
import com.example.borewellwaterqualityapp.databinding.ActivityMainBinding
import com.example.borewellwaterqualityapp.util.AiEngine
import com.example.borewellwaterqualityapp.util.NotificationHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    
    @Inject lateinit var alertDao: AlertDao
    @Inject lateinit var notificationHelper: NotificationHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // AI & Permission Prep
        lifecycleScope.launch { AiEngine.initialize(applicationContext) }
        checkPermissions()
        
        try {
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)

            val navHostFragment = supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
            
            navHostFragment?.navController?.let { navController ->
                binding.bottomNavigation.setupWithNavController(navController)
                
                // Handle navigation from notifications on cold start
                handleNotificationIntent(intent)
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Startup failure", e)
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val destination = intent?.getStringExtra("navigate_to")
        if (destination == "alerts") {
            try {
                val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
                val navController = navHostFragment?.navController
                
                // Using SingleTop and PopUpTo to ensure clean navigation back stack
                val navOptions = NavOptions.Builder()
                    .setLaunchSingleTop(true)
                    .setPopUpTo(R.id.home_fragment, false)
                    .build()

                if (navController?.currentDestination?.id != R.id.alerts_fragment) {
                    navController?.navigate(R.id.alerts_fragment, null, navOptions)
                    Log.d("MainActivity", "Navigated to Alerts via notification intent")
                }
                
                // Explicitly sync the bottom navigation UI state
                binding.bottomNavigation.selectedItemId = R.id.alerts_fragment

            } catch (e: Exception) {
                Log.e("MainActivity", "Navigation from notification failed", e)
            }
        }
    }

    private fun checkPermissions() {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.SEND_SMS)
        }
        if (permissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, permissions.toTypedArray(), 1001)
        }
    }
}
