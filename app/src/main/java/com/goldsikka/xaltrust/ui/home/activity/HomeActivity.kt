package com.goldsikka.xaltrust.ui.home.activity

import android.Manifest
import android.app.Dialog
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import com.goldsikka.xaltrust.R
import com.goldsikka.xaltrust.ui.home.fragment.HomeFragment
import com.goldsikka.xaltrust.utils.Constants.PREF_NAME
import androidx.activity.addCallback
import androidx.annotation.RequiresPermission
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import com.goldsikka.xaltrust.databinding.ActivityHomeBinding
import com.goldsikka.xaltrust.utils.Constants.Toasty
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class HomeActivity : AppCompatActivity() {

    private lateinit var homeFragment: HomeFragment
    private lateinit var servicesFragment: HomeFragment
    private lateinit var propertyFragment: HomeFragment
    private lateinit var blogFragment: HomeFragment
    private lateinit var profileFragment: HomeFragment

    private lateinit var activeFragment: Fragment

    lateinit var binding: ActivityHomeBinding
    private lateinit var toolbar: Toolbar

    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityHomeBinding.inflate(layoutInflater)
        val view: View = binding.root
        setContentView(view)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            binding.statusBar.updateLayoutParams {
                height = systemBars.top
            }
            insets
        }

        if (savedInstanceState == null) {
            initFragments()
        }

        window.statusBarColor = ContextCompat.getColor(this, R.color.colorPrimaryDark)
        WindowInsetsControllerCompat(window, window.decorView)
            .isAppearanceLightStatusBars = false

        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE)

        onBackPressedDispatcher.addCallback(this) {
            finish()
        }

        if (!isInternetAvailable()) {
            showNoInternetDialog()
        } else {
            navBottom()
        }
    }

    fun navBottom() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {

                R.id.nav_home -> {
                    switchFragment(homeFragment)
                    true
                }

                R.id.nav_services -> {
//                    switchFragment(servicesFragment)
                    true
                }

                R.id.nav_property -> {
//                    switchFragment(propertyFragment)
                    true
                }

                R.id.nav_blog -> {
//                    switchFragment(blogFragment)
                    true
                }

                R.id.nav_profile -> {
//                    switchFragment(profileFragment)
                    true
                }

                else -> false
            }
        }

    }

    private fun initFragments() {

        homeFragment = HomeFragment()
        servicesFragment = HomeFragment()
        propertyFragment = HomeFragment()
        blogFragment = HomeFragment()
        profileFragment = HomeFragment()

        activeFragment = homeFragment

        supportFragmentManager.beginTransaction()
            .add(R.id.fragmentContainer, homeFragment, "HOME")
            .add(R.id.fragmentContainer, servicesFragment, "SERVICES").hide(servicesFragment)
            .add(R.id.fragmentContainer, propertyFragment, "PROPERTY").hide(propertyFragment)
            .add(R.id.fragmentContainer, blogFragment, "BLOG").hide(blogFragment)
            .add(R.id.fragmentContainer, profileFragment, "PROFILE").hide(profileFragment)
            .commit()
    }


    private fun showNoInternetDialog() {

        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_no_internet)
        dialog.setCancelable(false)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val btnRetry = dialog.findViewById<Button>(R.id.btnRetry)
        val btnCancel = dialog.findViewById<Button>(R.id.btnCancel)

        btnRetry.setOnClickListener {
            if (!isInternetAvailable()) {
                Toasty(this, "Please Connect With Internet")
            } else {
                restartHomeActivity()
            }

            // retry API / reload data
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
            finish()
        }

        dialog.show()
    }

    fun isInternetAvailable(): Boolean {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
    }


    private fun switchFragment(target: Fragment) {
        supportFragmentManager.beginTransaction()
            .hide(activeFragment)
            .show(target)
            .commit()

        activeFragment = target
    }

    private fun restartHomeActivity() {
        val intent = Intent(this, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }
}