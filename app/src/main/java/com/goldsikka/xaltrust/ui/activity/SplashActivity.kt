package com.goldsikka.xaltrust.ui.activity

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.goldsikka.xaltrust.R
import com.goldsikka.xaltrust.databinding.ActivitySplashBinding
import com.goldsikka.xaltrust.ui.auth.activity.LoginActivity
import com.goldsikka.xaltrust.ui.home.activity.HomeActivity
import com.goldsikka.xaltrust.utils.Constants
import com.goldsikka.xaltrust.utils.Constants.PREF_NAME

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE)

        Handler(Looper.getMainLooper()).postDelayed({
            checkDemoLogin()
        }, 1000) // 2 seconds splash delay
    }

    private fun checkDemoLogin() {
        val token = sharedPreferences.getString(
            Constants.TOKEN,
            null
        )

        val intent = if (!token.isNullOrEmpty()) {
            Intent(this, HomeActivity::class.java)
        } else {
            Intent(this, LoginActivity::class.java)
        }

        startActivity(intent)
        finish()
    }

}
