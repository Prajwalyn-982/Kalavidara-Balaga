package com.example.kalavidarabalaga

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.example.kalavidarabalaga.databinding.ActivitySplashBinding
import com.google.firebase.auth.FirebaseAuth

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Hide status bar for full screen splash
        window.statusBarColor = android.graphics.Color.parseColor("#3D0C0C")

        // Fade in animation for logo
        val fadeIn = AnimationUtils.loadAnimation(this,
            android.R.anim.fade_in)
        fadeIn.duration = 1000
        binding.ivLogo.startAnimation(fadeIn)

        // Go to next screen after 2.5 seconds
        Handler(Looper.getMainLooper()).postDelayed({
            if (auth.currentUser != null) {
                // Already logged in → go to main app
                startActivity(Intent(this, MainActivity::class.java))
            } else {
                // Not logged in → go to login
                startActivity(Intent(this,
                    UserLoginActivity::class.java))
            }
            finish()
        }, 2500)
    }
}