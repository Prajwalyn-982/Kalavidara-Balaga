package com.example.kalavidarabalaga

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.kalavidarabalaga.databinding.ActivityUserLoginBinding
import com.google.android.material.tabs.TabLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore

class UserLoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserLoginBinding
    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()
    private var isLoginMode = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // If already logged in go straight to app
        if (auth.currentUser != null) {
            goToMain()
            return
        }

        setupTabs()
        setupButtons()
    }

    private fun setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(
            object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab?) {
                    isLoginMode = tab?.position == 0
                    updateUI()
                }
                override fun onTabUnselected(tab: TabLayout.Tab?) {}
                override fun onTabReselected(tab: TabLayout.Tab?) {}
            })
    }

    private fun updateUI() {
        if (isLoginMode) {
            binding.layoutName.visibility = View.GONE
            binding.btnAction.text = "Login"
        } else {
            binding.layoutName.visibility = View.VISIBLE
            binding.btnAction.text = "Create Account"
        }
        hideError()
    }

    private fun setupButtons() {
        binding.btnAction.setOnClickListener {
            if (isLoginMode) loginUser() else registerUser()
        }
        binding.btnTroupeLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }

    private fun loginUser() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        // Validate
        if (!validateEmail(email)) return
        if (!validatePassword(password)) return

        setLoading(true)
        hideError()

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                Toast.makeText(this,
                    "Welcome back! 👋", Toast.LENGTH_SHORT).show()
                goToMain()
            }
            .addOnFailureListener { e ->
                setLoading(false)
                showError(getFriendlyError(e.message ?: ""))
            }
    }

    private fun registerUser() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        // Validate all fields
        if (!validateName(name)) return
        if (!validateEmail(email)) return
        if (!validatePassword(password)) return

        setLoading(true)
        hideError()

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                // Save name to Firebase Auth profile
                val profileUpdate = UserProfileChangeRequest.Builder()
                    .setDisplayName(name)
                    .build()
                result.user?.updateProfile(profileUpdate)

                // Save user info to Firestore
                val user = hashMapOf(
                    "name" to name,
                    "email" to email,
                    "role" to "user",
                    "createdAt" to System.currentTimeMillis()
                )
                db.collection("users")
                    .document(result.user?.uid ?: "")
                    .set(user)
                    .addOnSuccessListener {
                        Toast.makeText(this,
                            "Welcome, $name! 🎉",
                            Toast.LENGTH_SHORT).show()
                        goToMain()
                    }
            }
            .addOnFailureListener { e ->
                setLoading(false)
                showError(getFriendlyError(e.message ?: ""))
            }
    }

    // ── Validation functions ──────────────────────────────

    private fun validateName(name: String): Boolean {
        return when {
            name.isEmpty() -> {
                binding.layoutName.error = "Please enter your name"
                false
            }
            name.length < 3 -> {
                binding.layoutName.error =
                    "Name must be at least 3 characters"
                false
            }
            !name.matches(Regex("^[a-zA-Z ]+$")) -> {
                binding.layoutName.error =
                    "Name can only contain letters and spaces"
                false
            }
            else -> {
                binding.layoutName.error = null
                true
            }
        }
    }

    private fun validateEmail(email: String): Boolean {
        return when {
            email.isEmpty() -> {
                binding.layoutEmail.error = "Please enter your email"
                false
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                binding.layoutEmail.error =
                    "Please enter a valid email address"
                false
            }
            else -> {
                binding.layoutEmail.error = null
                true
            }
        }
    }

    private fun validatePassword(password: String): Boolean {
        return when {
            password.isEmpty() -> {
                binding.layoutPassword.error = "Please enter a password"
                false
            }
            password.length < 6 -> {
                binding.layoutPassword.error =
                    "Password must be at least 6 characters"
                false
            }
            else -> {
                binding.layoutPassword.error = null
                true
            }
        }
    }

    // ── Helper functions ──────────────────────────────────

    private fun getFriendlyError(message: String): String {
        return when {
            message.contains("no user record") ||
                    message.contains("user-not-found") ->
                "No account found with this email. Please register first."
            message.contains("wrong-password") ||
                    message.contains("invalid-credential") ->
                "Incorrect password. Please try again."
            message.contains("email-already-in-use") ->
                "This email is already registered. Please login instead."
            message.contains("network") ->
                "No internet connection. Please check your network."
            message.contains("too-many-requests") ->
                "Too many attempts. Please try again later."
            else -> "Something went wrong. Please try again."
        }
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
    }

    private fun hideError() {
        binding.tvError.visibility = View.GONE
    }

    private fun setLoading(loading: Boolean) {
        binding.btnAction.isEnabled = !loading
        binding.btnAction.text = if (loading) {
            if (isLoginMode) "Signing in..." else "Creating account..."
        } else {
            if (isLoginMode) "Login" else "Create Account"
        }
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}