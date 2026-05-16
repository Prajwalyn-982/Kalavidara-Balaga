package com.example.kalavidarabalaga

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.kalavidarabalaga.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // If already logged in go to dashboard
        if (auth.currentUser != null) {
            goToDashboard()
            return
        }

        binding.btnLogin.setOnClickListener { loginTroupe() }
        binding.tvRegister.setOnClickListener { registerTroupe() }
    }

    private fun loginTroupe() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (email.isEmpty()) {
            binding.etEmail.error = "Enter email"
            return
        }
        if (password.isEmpty()) {
            binding.etPassword.error = "Enter password"
            return
        }

        binding.btnLogin.isEnabled = false
        binding.btnLogin.text = "Signing in..."

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                Toast.makeText(this,
                    "Welcome back! 🎭", Toast.LENGTH_SHORT).show()
                goToDashboard()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this,
                    "Login failed: ${e.message}",
                    Toast.LENGTH_LONG).show()
                binding.btnLogin.isEnabled = true
                binding.btnLogin.text = "Login as Troupe"
            }
    }

    private fun registerTroupe() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this,
                "Enter email and password to register",
                Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            binding.etPassword.error = "Password must be 6+ characters"
            return
        }

        binding.btnLogin.isEnabled = false
        binding.tvRegister.isEnabled = false

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                Toast.makeText(this,
                    "Account created! Welcome 🎉",
                    Toast.LENGTH_SHORT).show()
                goToDashboard()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this,
                    "Registration failed: ${e.message}",
                    Toast.LENGTH_LONG).show()
                binding.btnLogin.isEnabled = true
                binding.tvRegister.isEnabled = true
            }
    }

    private fun goToDashboard() {
        startActivity(Intent(this, TroupeDashboardActivity::class.java))
        finish()
    }
}