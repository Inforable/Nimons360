package com.k03z2s.nimons360

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.k03z2s.nimons360.databinding.ActivityMainBinding
import com.k03z2s.nimons360.ui.common.NoInternetDialog
import com.k03z2s.nimons360.utils.TokenManager
import com.k03z2s.nimons360.utils.NetworkMonitor
import com.k03z2s.nimons360.data.remote.RetrofitClient

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var tokenManager: TokenManager

    private val hideNavPages = setOf(R.id.loginFragment)

    private val tokenExpiredReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == "com.k03z2s.nimons360.TOKEN_EXPIRED") {
                redirectToAuth()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configure system windows
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        // Set status bar and navigation bar colors
        @Suppress("DEPRECATION")
        window.apply {
            statusBarColor = getColor(android.R.color.white)
            navigationBarColor = getColor(android.R.color.white)
            
            // Set dark icons for light background (API 30+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val insetsController = WindowCompat.getInsetsController(this, this.decorView)
                insetsController?.isAppearanceLightStatusBars = true
                insetsController?.isAppearanceLightNavigationBars = true
            } else {
                @Suppress("DEPRECATION")
                decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            }
        }

        // Initialize RetrofitClient
        RetrofitClient.initialize(this)

        tokenManager = TokenManager(this)

        setupNavigation()
        setupHeaderAvatar()
        registerTokenExpiredReceiver()
        NetworkMonitor.start(this)
        observeNetworkStatus()
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        binding.bottomNav.setupWithNavController(navController)

        val navGraph = if (tokenManager.isLoggedIn()) {
            navController.navInflater.inflate(R.navigation.nav_main)
        } else {
            navController.navInflater.inflate(R.navigation.nav_auth)
        }
        navController.graph = navGraph

        navController.addOnDestinationChangedListener { _, destination, _ ->
            val isHidden = destination.id in hideNavPages
            binding.header.visibility = if (isHidden) View.GONE else View.VISIBLE
            binding.bottomNav.visibility = if (isHidden) View.GONE else View.VISIBLE
        }
    }

    private fun setupHeaderAvatar() {
        // Tampilkan huruf pertama nama user di avatar header
        val name = tokenManager.getUserName() ?: "?"
        binding.tvHeaderAvatar.text = name.firstOrNull()?.uppercaseChar()?.toString() ?: "?"

        // Klik avatar -> navigate ke Profile
        binding.tvHeaderAvatar.setOnClickListener {
            navController.navigate(R.id.profileFragment)
        }
    }

    private fun observeNetworkStatus() {
        NetworkMonitor.isConnected.observe(this) { isConnected ->
            if (!isConnected) {
                val existing = supportFragmentManager
                    .findFragmentByTag(NoInternetDialog.TAG)
                if (existing == null) {
                    NoInternetDialog.newInstance()
                        .show(supportFragmentManager, NoInternetDialog.TAG)
                }
            } else {
                val dialog = supportFragmentManager
                    .findFragmentByTag(NoInternetDialog.TAG) as? NoInternetDialog
                dialog?.dismiss()
            }
        }
    }

    fun redirectToAuth() {
        val navGraph = navController.navInflater.inflate(R.navigation.nav_auth)
        navController.graph = navGraph
    }

    private fun registerTokenExpiredReceiver() {
        val filter = IntentFilter("com.k03z2s.nimons360.TOKEN_EXPIRED")
        registerReceiver(tokenExpiredReceiver, filter, RECEIVER_NOT_EXPORTED)
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(tokenExpiredReceiver)
        NetworkMonitor.stop()
    }
}