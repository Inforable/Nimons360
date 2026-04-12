package com.k03z2s.nimons360

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.k03z2s.nimons360.databinding.ActivityMainBinding
import com.k03z2s.nimons360.utils.TokenManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var tokenManager: TokenManager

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

        tokenManager = TokenManager(this)

        setupNavigation()
        registerTokenExpiredReceiver()
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment

        navController = navHostFragment.navController

        val navGraph = if (tokenManager.isLoggedIn()) {
            navController.navInflater.inflate(R.navigation.nav_main)
        } else {
            navController.navInflater.inflate(R.navigation.nav_auth)
        }

        navController.graph = navGraph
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
    }
}