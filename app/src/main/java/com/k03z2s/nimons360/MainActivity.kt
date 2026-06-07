package com.k03z2s.nimons360

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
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

    // Deep link yang ditahan saat user belum login, dibuka setelah login sukses
    private var pendingDeepLinkUri: Uri? = null

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* granted or denied, tidak perlu aksi tambahan */ }


    private val hideNavPages = setOf(
        R.id.loginFragment, 
        R.id.profileFragment,
        R.id.createFamilyFragment,
        R.id.familyDetailFragment,
        R.id.customizePinFragment,
        R.id.analyticsFragment
    )
    private val hideHeaderPages = setOf(R.id.mapFragment, R.id.loginFragment, R.id.analyticsFragment)

    private val tokenExpiredReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == "com.k03z2s.nimons360.TOKEN_EXPIRED") {
                showSessionExpiredMessage()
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
        
        @Suppress("DEPRECATION")
        window.apply {
            statusBarColor = getColor(android.R.color.white)
            navigationBarColor = getColor(android.R.color.white)
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val insetsController = WindowCompat.getInsetsController(this, this.decorView)
                insetsController?.isAppearanceLightStatusBars = true
                insetsController?.isAppearanceLightNavigationBars = true
            } else {
                @Suppress("DEPRECATION")
                decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            }
        }

        if (!RetrofitClient.isInitialized()) {
            android.util.Log.d("MainActivity", "Initializing RetrofitClient...")
            RetrofitClient.initialize(this)
            android.util.Log.d("MainActivity", "RetrofitClient initialized")
        } else {
            android.util.Log.d("MainActivity", "RetrofitClient already initialized")
        }

        tokenManager = TokenManager(this)
        android.util.Log.d("MainActivity", "TokenManager initialized, isLoggedIn=${tokenManager.isLoggedIn()}")

        setupNavigation()
        setupHeaderAvatar()
        registerTokenExpiredReceiver()
        NetworkMonitor.start(this)
        observeNetworkStatus()
        handleTerminatedNotificationPayload(intent)
        // Tangani deep link saat app dibuka dari link (cold start)
        handleDeepLink(intent)
        requestNotificationPermissionIfNeeded()
        if (tokenManager.isLoggedIn()) {
            val hasLocationPerm = androidx.core.content.ContextCompat.checkSelfPermission(
                this, android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED ||
            androidx.core.content.ContextCompat.checkSelfPermission(
                this, android.Manifest.permission.ACCESS_COARSE_LOCATION
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED

            if (hasLocationPerm) {
                val serviceIntent = Intent(this, com.k03z2s.nimons360.service.LocationService::class.java)
                androidx.core.content.ContextCompat.startForegroundService(this, serviceIntent)
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun handleTerminatedNotificationPayload(intent: Intent?) {
        val extras = intent?.extras
        if (extras != null){
            val message = extras.getString("message")
            val title = extras.getString("title") ?: "Family Notification"

            if (message != null){
                android.app.AlertDialog.Builder(this)
                    .setTitle(title)
                    .setMessage(message)
                    .setPositiveButton("Tutup", null)
                    .show()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // singleTask: link yang dibuka saat app sudah hidup masuk lewat sini
        setIntent(intent)
        handleDeepLink(intent)
    }

    private fun handleDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme != "nimons360" || data.host != "family") return

        val familyId = data.pathSegments.firstOrNull()?.toIntOrNull() ?: return
        val code = data.getQueryParameter("code") ?: ""

        if (!tokenManager.isLoggedIn()) {
            // Tahan dulu, buka setelah login berhasil (lihat reloadNavGraph)
            pendingDeepLinkUri = data
            return
        }
        navigateToFamilyDetail(familyId, code)
    }

    private fun navigateToFamilyDetail(familyId: Int, code: String) {
        val bundle = Bundle().apply {
            putInt("familyId", familyId)
            putString("familyCode", code)
        }
        try {
            navController.navigate(R.id.familyDetailFragment, bundle)
        } catch (e: Exception) {
            android.util.Log.w("MainActivity", "Deep link navigation failed: ${e.message}")
        }
    }

    private fun consumePendingDeepLink() {
        val uri = pendingDeepLinkUri ?: return
        pendingDeepLinkUri = null
        handleDeepLink(Intent(Intent.ACTION_VIEW, uri))
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        binding.bottomNav.setupWithNavController(navController)
        
        loadNavGraph()

        navController.addOnDestinationChangedListener { _, destination, _ ->
            val isNavHidden = destination.id in hideNavPages
            val isHeaderHidden = destination.id in hideHeaderPages
            
            binding.header.visibility = if (isHeaderHidden) View.GONE else View.VISIBLE
            binding.bottomNav.visibility = if (isNavHidden) View.GONE else View.VISIBLE
            
            // Update header title dan avatar visibility
            when (destination.id) {
                R.id.homeFragment -> {
                    binding.tvHeaderTitle.text = "Nimons360"
                    binding.flHeaderAvatar.visibility = View.VISIBLE
                    binding.btnBackHeader.visibility = View.GONE
                    // Refresh so a photo changed on the Profile screen shows here too.
                    setupHeaderAvatar()
                }
                R.id.familiesFragment -> {
                    binding.tvHeaderTitle.text = "Families"
                    binding.flHeaderAvatar.visibility = View.GONE
                    binding.btnBackHeader.visibility = View.GONE
                }
                R.id.familyDetailFragment -> {
                    binding.flHeaderAvatar.visibility = View.GONE
                    binding.btnBackHeader.visibility = View.VISIBLE
                    binding.btnBackHeader.setOnClickListener {
                        navController.navigateUp()
                    }
                }
                R.id.createFamilyFragment -> {
                    binding.tvHeaderTitle.text = "Create Family"
                    binding.flHeaderAvatar.visibility = View.GONE
                    binding.btnBackHeader.visibility = View.GONE
                }
                R.id.customizePinFragment -> {
                    binding.tvHeaderTitle.text = "Customize Pin"
                    binding.flHeaderAvatar.visibility = View.GONE
                    binding.btnBackHeader.visibility = View.VISIBLE
                    binding.btnBackHeader.setOnClickListener {
                        navController.navigateUp()
                    }
                }
                else -> {
                    binding.flHeaderAvatar.visibility = View.VISIBLE
                    binding.btnBackHeader.visibility = View.GONE
                }
            }
        }
    }

    private fun setupHeaderAvatar() {
        val name = tokenManager.getUserName() ?: "?"
        binding.tvHeaderAvatar.text = name.firstOrNull()?.uppercaseChar()?.toString() ?: "?"

        // Show the profile photo on top of the initial when we have one. Skip caches so a
        // freshly uploaded photo (served from the same URL) replaces the old one.
        val imageUrl = com.k03z2s.nimons360.utils.ImageUrl.toAbsolute(tokenManager.getProfileImageUrl())
        if (imageUrl != null) {
            binding.ivHeaderAvatar.visibility = View.VISIBLE
            com.bumptech.glide.Glide.with(this)
                .load(imageUrl)
                .circleCrop()
                .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.NONE)
                .skipMemoryCache(true)
                .into(binding.ivHeaderAvatar)
        } else {
            binding.ivHeaderAvatar.visibility = View.GONE
        }

        // Click + a11y label live on the container (the photo sits above the text).
        binding.flHeaderAvatar.contentDescription = getString(R.string.desc_open_profile, name)
        binding.flHeaderAvatar.setOnClickListener {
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

    private fun showSessionExpiredMessage() {
        // Show message when session expired (double login or token invalidated)
        com.google.android.material.snackbar.Snackbar.make(
            binding.root,
            "Session expired. You logged in from another device.",
            com.google.android.material.snackbar.Snackbar.LENGTH_LONG
        ).setAction("OK") {
        }.show()
    }

    private fun loadNavGraph() {
        val navGraph = if (tokenManager.isLoggedIn()) {
            setupHeaderAvatar()
            navController.navInflater.inflate(R.navigation.nav_main)
        } else {
            navController.navInflater.inflate(R.navigation.nav_auth)
        }
        navController.graph = navGraph
    }

    fun reloadNavGraph() {
        navController.popBackStack(navController.graph?.startDestinationId ?: return, inclusive = false)
        loadNavGraph()
        // Setelah login, buka deep link yang sempat ditahan
        consumePendingDeepLink()
    }

    fun redirectToAuth() {
        // Drop cached repository/database singletons (and their in-memory state) so the
        // next account that logs in on this device starts from a clean slate.
        com.k03z2s.nimons360.di.ServiceLocator.reset()
        try {
            navController.popBackStack(navController.graph?.startDestinationId ?: return, inclusive = true)
        } catch (e: Exception) {
            android.util.Log.w("MainActivity", "Error popping backstack: ${e.message}")
        }
        loadNavGraph()
    }

    private fun registerTokenExpiredReceiver() {
        val filter = IntentFilter("com.k03z2s.nimons360.TOKEN_EXPIRED")
        registerReceiver(tokenExpiredReceiver, filter, RECEIVER_NOT_EXPORTED)
    }

    fun setHeaderTitle(title: String) {
        binding.tvHeaderTitle.text = title
    }

    fun hideBottomNav() {
        binding.bottomNav.visibility = View.GONE
        binding.navDivider.visibility = View.GONE
    }

    fun showBottomNav() {
        binding.bottomNav.visibility = View.VISIBLE
        binding.navDivider.visibility = View.VISIBLE
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(tokenExpiredReceiver)
        NetworkMonitor.stop()
    }
}