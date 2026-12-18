package com.example.myapplication.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import com.example.myapplication.R
import com.example.myapplication.databinding.ActivityLoginBinding
import com.example.myapplication.util.SessionManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this)

        if (sessionManager.isLoggedIn()) {
            goToMainActivity()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
    }

    private fun setupUI() {
        // Pre-fill username if remembered
        if (sessionManager.isRememberMe()) {
            val savedUsername = sessionManager.getUsername()
            if (savedUsername.isNotEmpty()) {
                binding.etUsername.setText(savedUsername)
                binding.cbRememberMe.isChecked = true
                binding.etPassword.requestFocus()
            }
        }

        binding.etUsername.doOnTextChanged { _, _, _, _ ->
            binding.tilUsername.error = null
        }
        binding.etPassword.doOnTextChanged { _, _, _, _ ->
            binding.tilPassword.error = null
        }

        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin()
                true
            } else {
                false
            }
        }

        binding.btnLogin.setOnClickListener {
            attemptLogin()
        }

        binding.btnForgotPassword.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_help_title)
                .setMessage(R.string.dialog_help_message)
                .setPositiveButton("Tutup", null)
                .show()
        }
    }

    private fun attemptLogin() {
        val username = binding.etUsername.text?.toString()?.trim() ?: ""
        val password = binding.etPassword.text?.toString()?.trim() ?: ""
        val rememberMe = binding.cbRememberMe.isChecked

        var isValid = true

        if (username.isEmpty()) {
            binding.tilUsername.error = getString(R.string.error_empty_username)
            isValid = false
        }

        if (password.isEmpty()) {
            binding.tilPassword.error = getString(R.string.error_empty_password)
            isValid = false
        }

        if (!isValid) return

        val role: String = when {
            username.equals("admin", ignoreCase = true) -> {
                if (password == "admin123") {
                    SessionManager.ROLE_ADMIN
                } else {
                    binding.tilPassword.error = "Password admin salah!"
                    return
                }
            }
            username.equals("pelanggan", ignoreCase = true) -> {
                if (password.length >= 4) {
                    SessionManager.ROLE_PELANGGAN
                } else {
                    binding.tilPassword.error = "Password minimal 4 karakter"
                    return
                }
            }
            password.length >= 4 -> {
                // Any other regular user accounts are Pelanggan
                SessionManager.ROLE_PELANGGAN
            }
            else -> {
                binding.tilPassword.error = "Password minimal 4 karakter"
                return
            }
        }

        setLoading(isLoading = true)

        sessionManager.createLoginSession(
            username = username,
            role = role,
            rememberMe = rememberMe,
        )

        Toast.makeText(this, "Selamat datang, $username!", Toast.LENGTH_SHORT).show()
        goToMainActivity()
    }

    private fun setLoading(isLoading: Boolean) {
        binding.btnLogin.isEnabled = !isLoading
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun goToMainActivity() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
