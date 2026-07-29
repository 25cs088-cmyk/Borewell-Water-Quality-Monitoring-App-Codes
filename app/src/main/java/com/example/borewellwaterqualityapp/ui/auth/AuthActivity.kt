package com.example.borewellwaterqualityapp.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.borewellwaterqualityapp.R
import com.example.borewellwaterqualityapp.databinding.ActivityAuthBinding
import com.example.borewellwaterqualityapp.ui.MainActivity
import com.example.borewellwaterqualityapp.util.CaptchaUtils
import com.example.borewellwaterqualityapp.viewmodel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AuthActivity : AppCompatActivity() {

    private var _binding: ActivityAuthBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: AuthViewModel by viewModels()
    private var isSignInMode = true
    private var currentCaptchaText = ""
    private var isNavigating = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            _binding = ActivityAuthBinding.inflate(layoutInflater)
            setContentView(binding.root)

            setupListeners()
            observeViewModel()
            refreshCaptcha()
        } catch (e: Exception) {
            Log.e("AuthActivity", "Critical error during inflation/creation", e)
            Toast.makeText(this, "System Initialization Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupListeners() {
        if (_binding == null) return
        
        binding.btnSigninTab.setOnClickListener {
            setAuthMode(true)
        }

        binding.btnSignupTab.setOnClickListener {
            setAuthMode(false)
        }

        binding.btnRefreshCaptcha.setOnClickListener {
            refreshCaptcha()
        }

        binding.btnAccess.setOnClickListener {
            val email = binding.emailEditText.text.toString()
            val password = binding.passwordEditText.text.toString()
            val captchaInput = binding.captchaEditText.text.toString()

            if (captchaInput != currentCaptchaText) {
                Toast.makeText(this, "Invalid Captcha", Toast.LENGTH_SHORT).show()
                refreshCaptcha()
                return@setOnClickListener
            }

            if (isSignInMode) {
                viewModel.signIn(email, password)
            } else {
                viewModel.signUp(email, password)
            }
        }
    }

    private fun refreshCaptcha() {
        if (_binding == null) return
        try {
            currentCaptchaText = CaptchaUtils.generateCaptchaText()
            val bitmap = CaptchaUtils.createCaptchaBitmap(currentCaptchaText)
            binding.captchaImage.setImageBitmap(bitmap)
            binding.captchaEditText.setText("")
        } catch (e: Exception) {
            Log.e("AuthActivity", "Captcha generation failed", e)
        }
    }

    private fun setAuthMode(isSignIn: Boolean) {
        if (_binding == null) return
        isSignInMode = isSignIn
        if (isSignIn) {
            binding.authTitle.text = getString(R.string.sign_in)
            binding.btnAccess.text = getString(R.string.access_system)
        } else {
            binding.authTitle.text = getString(R.string.sign_up)
            binding.btnAccess.text = getString(R.string.sign_up)
        }
        refreshCaptcha()
    }

    private fun observeViewModel() {
        viewModel.user.observe(this) { user ->
            if (user != null && !isNavigating && !isFinishing) {
                isNavigating = true
                try {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                } catch (e: Exception) {
                    Log.e("AuthActivity", "Navigation to MainActivity failed", e)
                    isNavigating = false
                }
            }
        }

        viewModel.error.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        }

        viewModel.loading.observe(this) { isLoading ->
            _binding?.let {
                it.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
                it.btnAccess.isEnabled = !isLoading
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
