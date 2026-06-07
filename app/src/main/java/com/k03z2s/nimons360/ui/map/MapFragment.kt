package com.k03z2s.nimons360.ui.map

import android.Manifest
import android.R.attr.insetBottom
import android.R.attr.insetTop
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.os.Looper
import android.provider.Settings
import androidx.preference.PreferenceManager
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import android.view.ViewGroup
import android.widget.TextView
import android.graphics.Bitmap
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.drawToBitmap
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.data.remote.RetrofitClient
import com.k03z2s.nimons360.data.remote.model.MyFamilyItem
import com.k03z2s.nimons360.databinding.FragmentMapBinding
import com.k03z2s.nimons360.domain.model.LocationState
import com.k03z2s.nimons360.domain.model.MemberPresence
import com.k03z2s.nimons360.utils.BatteryUtils
import com.k03z2s.nimons360.utils.NetworkMonitor
import com.k03z2s.nimons360.utils.TokenManager
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.views.overlay.MapEventsOverlay

class MapFragment : Fragment(R.layout.fragment_map), SensorEventListener {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!
    
    // Lazy ViewModel initialization
    private val viewModel: MapViewModel by lazy {
        val familyRepository = com.k03z2s.nimons360.di.ServiceLocator.getFamilyRepository(requireContext())
        val locationRepository = com.k03z2s.nimons360.di.ServiceLocator.getLocationRepository(requireContext())
        val factory = MapViewModelFactory(familyRepository, locationRepository)
        androidx.lifecycle.ViewModelProvider(this, factory).get(MapViewModel::class.java)
    }

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private var selfMarker: Marker? = null
    private var selfMarkerRotates = false
    private var loadedAvatarUrl: String? = null
    private var isFirstLocation = true

    private var activeFilterFamilyId: Int? = null

    private lateinit var sensorManager: SensorManager
    private var rotationVectorSensor: Sensor? = null
    private var rotationMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)
    private var currentAzimuth: Float = 0f

    private val memberMarkers = mutableMapOf<Int, Marker>()
    private val favoriteMarkers = mutableMapOf<Int, Marker>()
    private val memberPhotoLoaded = mutableSetOf<Int>()

    private lateinit var tokenManager: TokenManager

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (granted) startLocationUpdates()
        else showPermissionDeniedMessage()
    }

    private fun connectWebSocket(){
        val token = tokenManager.getToken() ?: return
        val userName = tokenManager.getUserName() ?: "Unknown"

        val battery = BatteryUtils.getBatteryInfo(requireContext())
        val internet = NetworkMonitor.getCurrentInternetStatus()
        viewModel.updateDeviceInfo(
            rotation = 0f,
            batteryLevel = battery.level,
            isCharging = battery.isCharging,
            internetStatus = internet,
            userName = userName
        )

        viewModel.connectWebSocket(token)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMapBinding.bind(view)
        tokenManager = com.k03z2s.nimons360.di.ServiceLocator.getTokenManager(requireContext())

        // Setup observers (lightweight)
        observeLocation()
        observeMemberPresences()
        observeFamilies()
        observeFavoriteLocations()
        setupAllFamiliesTabClick()

        // Initialize user status card
        updateUserStatusCard()

        // Set current user for favorite locations
        viewModel.setCurrentUserId(tokenManager.getUserId())

        binding.fabMyLocation.setOnClickListener {
            viewModel.myLocation.value?.let { loc ->
                val geoPoint = org.osmdroid.util.GeoPoint(loc.latitude, loc.longitude)
                binding.mapView.controller.animateTo(geoPoint)
                binding.mapView.controller.setZoom(18.0)
            } ?: run {
                com.google.android.material.snackbar.Snackbar.make(
                    binding.root, "Lokasi belum ditemukan",
                    com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
                ).show()
            }
        }

//        binding.fabSaveFavorite.setOnClickListener {
//            val center = binding.mapView.mapCenter
//            showSaveFavoriteDialog(center.latitude, center.longitude)
//        }

        // B4: Share map screenshot ke Instagram Story
        binding.fabShareStory.setOnClickListener { shareMapToInstagramStory() }

        // Setup heavy operations on background thread
        viewLifecycleOwner.lifecycleScope.launch {
            withContext(Dispatchers.Default) {
                setupOsmdroid()
                setupSensors()
                setupLocationCallback()
            }
            setupMap()
            checkAndRequestPermission()
        }
    }

    // ===== B4: Share Story Instagram =====

    /**
     * Tangkap layar halaman Map jadi bitmap, simpan ke cache, lalu bagikan ke
     * Instagram Story via intent ADD_TO_STORY (atau Sharesheet umum sebagai fallback).
     */
    private fun shareMapToInstagramStory() {
        // Hide on-screen chrome (top search/tabs, status card, FABs) so the story shows
        // just the map + our branding overlay. INVISIBLE keeps layout so no reflow.
        val overlays: List<View> = listOfNotNull(
            binding.layoutMapOverlayTop,
            binding.cardUserStatus,
            binding.fabMyLocation,
            binding.fabShareStory,
            binding.progressBarGps
        )
        val prevVisibility = overlays.map { it.visibility }

        // drawToBitmap wajib di UI thread
        val bitmap = try {
            overlays.forEach { it.visibility = View.INVISIBLE }
            addStoryBranding(binding.root.drawToBitmap())
        } catch (e: Exception) {
            Log.e("MapFragment", "Failed to capture map", e)
            Snackbar.make(binding.root, "Gagal mengambil tangkapan layar peta", Snackbar.LENGTH_SHORT).show()
            return
        } finally {
            overlays.forEachIndexed { i, v -> v.visibility = prevVisibility[i] }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val uri = withContext(Dispatchers.IO) {
                try {
                    val file = File(requireContext().cacheDir, "story_map.png")
                    FileOutputStream(file).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    FileProvider.getUriForFile(
                        requireContext(),
                        "${requireContext().packageName}.fileprovider",
                        file
                    )
                } catch (e: Exception) {
                    Log.e("MapFragment", "Failed to save story image", e)
                    null
                }
            }

            if (uri == null) {
                Snackbar.make(binding.root, "Gagal menyiapkan gambar", Snackbar.LENGTH_SHORT).show()
                return@launch
            }
            shareToInstagramStory(uri)
        }
    }

    /**
     * Overlay catchy Nimons360 branding (black top/bottom gradients + text) onto the captured
     * map so the shared Instagram Story is recognizable and on-brand.
     */
    private fun addStoryBranding(src: android.graphics.Bitmap): android.graphics.Bitmap {
        val w = src.width.toFloat()
        val h = src.height.toFloat()
        val result = src.copy(android.graphics.Bitmap.Config.ARGB_8888, true)
        val canvas = android.graphics.Canvas(result)

        // Subtle black gradients top & bottom for separation (text readability comes from shadow,
        // so the bars can stay light and keep the map visible).
        val topBar = h * 0.20f
        val botBar = h * 0.22f
        canvas.drawRect(0f, 0f, w, topBar, android.graphics.Paint().apply {
            shader = android.graphics.LinearGradient(
                0f, 0f, 0f, topBar,
                0xCC000000.toInt(), 0x00000000, android.graphics.Shader.TileMode.CLAMP
            )
        })
        canvas.drawRect(0f, h - botBar, w, h, android.graphics.Paint().apply {
            shader = android.graphics.LinearGradient(
                0f, h - botBar, 0f, h,
                0x00000000, 0xCC000000.toInt(), android.graphics.Shader.TileMode.CLAMP
            )
        })

        val white = android.graphics.Color.WHITE
        val accent = ContextCompat.getColor(requireContext(), R.color.primary_blue)
        val bold = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
        // Drop shadow keeps text legible over any map content, anywhere we place it.
        fun android.graphics.Paint.withShadow() = apply { setShadowLayer(w * 0.012f, 0f, h * 0.003f, 0xE6000000.toInt()) }

        // Brand title — nudged down from the very top so IG's profile bar doesn't cover it.
        canvas.drawText("NIMONS360", w / 2f, h * 0.115f, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = white
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = bold
            textSize = w * 0.072f
            letterSpacing = 0.18f
        }.withShadow())
        canvas.drawText("REAL-TIME FAMILY TRACKER", w / 2f, h * 0.150f, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = bold
            textSize = w * 0.030f
            letterSpacing = 0.28f
        }.withShadow())

        // Bottom catchy line — kept around 80% height (toward center) so it isn't submerged
        // by IG's bottom UI on taller 9:18-ish story canvases.
        val name = tokenManager.getUserName()?.takeIf { it.isNotBlank() } ?: "Seseorang"
        canvas.drawText("$name lagi di sini 📍", w / 2f, h * 0.815f, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = white
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = bold
            textSize = w * 0.058f
        }.withShadow())
        canvas.drawText("Lacak keluargamu real-time · Nimons360", w / 2f, h * 0.855f, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xCCFFFFFF.toInt()
            textAlign = android.graphics.Paint.Align.CENTER
            textSize = w * 0.034f
            letterSpacing = 0.04f
        }.withShadow())

        return result
    }

    private fun shareToInstagramStory(uri: Uri) {
        val appId = getString(R.string.meta_app_id)
        val storyIntent = Intent("com.instagram.share.ADD_TO_STORY").apply {
            setDataAndType(uri, "image/png")
            putExtra("source_application", appId)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        // Beri izin baca URI ke Instagram secara eksplisit
        requireContext().grantUriPermission(
            "com.instagram.android", uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
        )

        if (storyIntent.resolveActivity(requireContext().packageManager) != null) {
            startActivity(storyIntent)
        } else {
            // Instagram tidak terpasang / tidak mendukung → fallback Sharesheet umum
            Snackbar.make(binding.root, "Instagram tidak ditemukan", Snackbar.LENGTH_LONG)
                .setAction("Bagikan") { shareImageGeneric(uri) }
                .show()
        }
    }

    private fun shareImageGeneric(uri: Uri) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, "Bagikan Peta"))
    }

    private fun setupOsmdroid() {
        val ctx = Configuration.getInstance()
        ctx.load(requireContext(), PreferenceManager.getDefaultSharedPreferences(requireContext()))
        ctx.userAgentValue = requireContext().packageName
    }

    private fun setupMap() {
        binding.mapView.apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(15.0)
            controller.setCenter(GeoPoint(-6.8915, 107.6107))

            val mapEventsReceiver = object : MapEventsReceiver {
                override fun singleTapConfirmedHelper(p0: GeoPoint?): Boolean = false

                override fun longPressHelper(p0: GeoPoint?): Boolean {
                    p0?.let { geoPoint ->
//                        showSaveFavoriteDialog(geoPoint.latitude, geoPoint.longitude)
                        val bottomSheet = MarkLocationBottomSheet.newInstance(geoPoint.latitude, geoPoint.longitude)
                        bottomSheet.show(parentFragmentManager, "MarkLocationBottomSheet")
                    }
                    return true
                }
            }
            overlays.add(0, MapEventsOverlay(mapEventsReceiver))
        }
    }

    private fun setupLocationCallback() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    viewModel.updateMyLocation(location.latitude, location.longitude)

                    val battery = BatteryUtils.getBatteryInfo(requireContext())
                    val internet = NetworkMonitor.getCurrentInternetStatus()
                    viewModel.updateDeviceInfo(
                        rotation = currentAzimuth,
                        batteryLevel = battery.level,
                        isCharging = battery.isCharging,
                        internetStatus = internet,
                        userName = tokenManager.getUserName() ?: ""
                    )
                    
                    // Update status card with new battery/network info
                    updateUserStatusCard()
                }
            }
        }
    }

    private fun checkAndRequestPermission() {
        when {
            hasLocationPermission() -> startLocationUpdates()
            else -> locationPermissionLauncher.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }
    }

    private fun hasLocationPermission() = ContextCompat.checkSelfPermission(requireContext(),
        Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    private fun setupSensors(){
        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as SensorManager
        rotationVectorSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

        if (rotationVectorSensor == null){
            Log.w("MapFragment", "TYPE_ROTATION_VECTOR not available, orientation disabled")
        }
    }
    @SuppressLint("MissingPermission")
    private fun startLocationUpdates() {
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000L)
            .setMinUpdateIntervalMillis(500L)
            .build()
        fusedLocationClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())

        val serviceIntent = Intent(requireContext(), com.k03z2s.nimons360.service.LocationService::class.java)
        androidx.core.content.ContextCompat.startForegroundService(requireContext(), serviceIntent)
    }

    private fun observeLocation() {
        viewModel.myLocation.observe(viewLifecycleOwner) { loc ->
            loc ?: return@observe
            updateSelfMarker(loc)
            updateUserStatusCard()
            if (isFirstLocation) {
                binding.mapView.controller.animateTo(GeoPoint(loc.latitude, loc.longitude))
                isFirstLocation = false
            }
        }
    }

    private fun updateUserStatusCard() {
        val userName = tokenManager.getUserName() ?: "Unknown User"
        val userEmail = tokenManager.getUserEmail() ?: "user@example.com"
        val battery = BatteryUtils.getBatteryInfo(requireContext())
        val internet = NetworkMonitor.getCurrentInternetStatus()
        val location = viewModel.myLocation.value

        binding.tvUserName.text = userName
        binding.tvUserEmail.text = userEmail
        binding.tvBatteryLevel.text = "${battery.level}%"
        binding.tvNetworkType.text = when (internet) {
            "wifi" -> "Wi-Fi"
            "mobile" -> "Mobile"
            else -> "Offline"
        }
        binding.ivNetworkType.setImageResource(
            if (internet == "wifi") R.drawable.ic_network_wifi else R.drawable.ic_network_mobile
        )

        // Display location coordinates
        if (location != null) {
            binding.tvLocationCoord.text = String.format("%.2f, %.2f", location.latitude, location.longitude)
        } else {
            binding.tvLocationCoord.text = "Location"
        }

        // Update avatar: show the real profile photo when available, else the initial
        val initial = if (userName.isNotEmpty()) userName.first().uppercaseChar().toString() else "?"
        binding.tvUserInitial.text = initial
        // Load the photo only when the URL actually changes; this card refreshes on every
        // location update, and reloading each time makes the avatar blink (initial <-> photo).
        val photoUrl = com.k03z2s.nimons360.utils.ImageUrl.toAbsolute(tokenManager.getProfileImageUrl())
        if (photoUrl != loadedAvatarUrl) {
            loadedAvatarUrl = photoUrl
            if (photoUrl != null) {
                binding.ivUserAvatar.visibility = View.VISIBLE
                com.bumptech.glide.Glide.with(this)
                    .load(photoUrl)
                    .centerCrop()
                    .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.NONE)
                    .skipMemoryCache(true)
                    .into(binding.ivUserAvatar)
            } else {
                com.bumptech.glide.Glide.with(this).clear(binding.ivUserAvatar)
                binding.ivUserAvatar.visibility = View.GONE
            }
        }
    }

    private fun updateSelfMarker(loc: LocationState) {
        if (selfMarker == null) {
            selfMarker = Marker(binding.mapView).apply {
                val prefs = requireContext().getSharedPreferences("PinPrefs", android.content.Context.MODE_PRIVATE)
                val customPinPath = prefs.getString("custom_pin_path", null)
                val hasCustomPin = customPinPath != null && java.io.File(customPinPath).exists()
                val photoUrl = com.k03z2s.nimons360.utils.ImageUrl.toAbsolute(tokenManager.getProfileImageUrl())

                when {
                    hasCustomPin -> {
                        // Downloaded shape pin: upright graphic anchored at its tip so it
                        // never rotates/flips with the device heading.
                        icon = android.graphics.drawable.BitmapDrawable(
                            resources,
                            android.graphics.BitmapFactory.decodeFile(customPinPath)
                        )
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        setFlat(false)
                        selfMarkerRotates = false
                    }
                    photoUrl != null -> {
                        // "Avatar" pin shows the user's circular profile photo, kept upright.
                        icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_marker_user)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        setFlat(false)
                        selfMarkerRotates = false
                        loadPhotoIntoMarker(this, photoUrl)
                    }
                    else -> {
                        // No photo: fall back to the default directional marker that rotates.
                        icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_marker_user)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        setFlat(true)
                        selfMarkerRotates = true
                    }
                }
                title = tokenManager.getUserName() ?: "Me"
                binding.mapView.overlays.add(this)
                setInfoWindow(null)
            }
        }
        selfMarker!!.position = GeoPoint(loc.latitude, loc.longitude)
        // Only the default directional marker tracks the heading; pins/photos stay upright.
        if (selfMarkerRotates) {
            selfMarker!!.rotation = -loc.bearing
        }
        binding.mapView.invalidate()
    }

    /**
     * Asynchronously load a circular profile photo into an osmdroid [Marker]. The marker keeps
     * its current (fallback) icon until the bitmap is ready, then swaps and redraws the map.
     */
    private fun loadPhotoIntoMarker(marker: Marker, url: String?) {
        if (url.isNullOrBlank()) return
        val sizePx = (44 * resources.displayMetrics.density).toInt()
        com.bumptech.glide.Glide.with(this)
            .asBitmap()
            .load(url)
            .circleCrop()
            .override(sizePx, sizePx)
            .into(object : com.bumptech.glide.request.target.CustomTarget<android.graphics.Bitmap>() {
                override fun onResourceReady(
                    resource: android.graphics.Bitmap,
                    transition: com.bumptech.glide.request.transition.Transition<in android.graphics.Bitmap>?
                ) {
                    if (_binding == null) return
                    marker.icon = android.graphics.drawable.BitmapDrawable(resources, resource)
                    binding.mapView.invalidate()
                }

                override fun onLoadCleared(placeholder: android.graphics.drawable.Drawable?) {}
            })
    }

    /** Load a member's profile photo into their marker exactly once, as soon as a URL is known. */
    private fun ensureMemberPhoto(userId: Int, marker: Marker) {
        if (userId in memberPhotoLoaded) return
        val url = com.k03z2s.nimons360.utils.ImageUrl.toAbsolute(viewModel.getMemberPhotoUrl(userId))
        if (url != null) {
            memberPhotoLoaded.add(userId)
            loadPhotoIntoMarker(marker, url)
        }
    }

    private fun showPermissionDeniedMessage() {
        Snackbar.make(binding.root, "Izin lokasi diperlukan untuk menampilkan peta", Snackbar.LENGTH_LONG)
            .setAction("Buka Pengaturan") {
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", requireContext().packageName, null)
                })
            }.show()
    }

    private fun populateFamilyTabs(families: List<MyFamilyItem>) {
        val container = binding.llTabContainer

        if (container.childCount > 1) {
            container.removeViews(1, container.childCount - 1)
        }
        val density = requireContext().resources.displayMetrics.density
        val minHeightPx = (48 * density).toInt()
        val paddingAndMarginPx = (8 * density).toInt()

        families.forEach { family ->
            val tab = MaterialButton(requireContext()).apply {
                text = family.name
                tag = family.id
                textSize = 13f
                insetTop = 0
                insetBottom = 0
                minimumHeight = minHeightPx
                minimumWidth = 0
                elevation = 0f
                cornerRadius = 10
                setPadding(paddingAndMarginPx, 0, paddingAndMarginPx, 0)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).also { it.marginEnd = paddingAndMarginPx }
                backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.tab_inactive_bg)
                )
                setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
                setOnClickListener { onTabSelected(family.id) }
            }
            container.addView(tab)
        }
    }

    private fun onTabSelected(familyId: Int?) {
        activeFilterFamilyId = familyId
        val container = binding.llTabContainer
        if (familyId == null){
            setActiveTab(binding.btnTabAllFamilies)
        }
        else {
            for (i in 0 until container.childCount) {
                val btn = container.getChildAt(i) as? Button ?: continue
                if (btn.tag == familyId) {
                    setActiveTab(btn)
                    break
                }
            }
        }
        applyFamilyFilter()
    }

    private fun createAvatarMarker(context: Context, name: String): android.graphics.drawable.Drawable {
        val initial = if (name.isNotEmpty()) name.first().uppercaseChar().toString() else "?"
        val density = context.resources.displayMetrics.density
        val sizePx = (40 * density).toInt()

        val textView = android.widget.TextView(context).apply {
            layoutParams = android.view.ViewGroup.LayoutParams(sizePx, sizePx)
            gravity = android.view.Gravity.CENTER
            text = initial
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(android.graphics.Color.WHITE)
            setBackgroundResource(R.drawable.bg_avatar_red)
        }

        textView.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(sizePx, android.view.View.MeasureSpec.EXACTLY),
            android.view.View.MeasureSpec.makeMeasureSpec(sizePx, android.view.View.MeasureSpec.EXACTLY)
        )
        textView.layout(0, 0, textView.measuredWidth, textView.measuredHeight)

        val bitmap = android.graphics.Bitmap.createBitmap(textView.measuredWidth, textView.measuredHeight, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        textView.draw(canvas)

        return android.graphics.drawable.BitmapDrawable(context.resources, bitmap)
    }

    private fun updateMemberMarkers(members: Map<Int, MemberPresence>){
        val selfUserId = tokenManager.getUserId()
        Log.d("MapFragment", "updateMemberMarkers called, total members: ${members.size}, activeFilterFamilyId: $activeFilterFamilyId")

        members.forEach{ (userId, member) ->
            if (userId == selfUserId) return@forEach

            val existingMarker = memberMarkers[userId]
            val shouldShow = viewModel.isMemberInFamily(userId, activeFilterFamilyId)

            Log.d("MapFragment", "Member $userId (${member.fullName}): shouldShow=$shouldShow, existingMarker=${existingMarker != null}")

            if (existingMarker != null){
                existingMarker.position = GeoPoint(member.latitude, member.longitude)
                existingMarker.title = member.fullName
                existingMarker.snippet = member.email
                // Families may have loaded after the marker was created — load the photo now.
                ensureMemberPhoto(userId, existingMarker)

                if (shouldShow && existingMarker !in binding.mapView.overlays){
                    binding.mapView.overlays.add(existingMarker)
                } else if (!shouldShow && existingMarker in binding.mapView.overlays){
                    binding.mapView.overlays.remove(existingMarker)
                }

            } else {
                val marker = Marker(binding.mapView).apply {
                    position = GeoPoint(member.latitude, member.longitude)
                    icon = createAvatarMarker(requireContext(), member.fullName)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    title = member.fullName
                    snippet = member.email

                    setOnMarkerClickListener{_,_ ->
                        val latestMember = viewModel.memberPresences.value?.get(userId)
                        if (latestMember != null) showUserInfoBottomSheet(latestMember)
                        true
                    }
                    setInfoWindow(null)
                }
                // Swap the initial avatar for the member's real profile photo when available.
                ensureMemberPhoto(userId, marker)
                memberMarkers[userId] = marker
                if (shouldShow){
                    binding.mapView.overlays.add(marker)
                    Log.d("MapFragment", "Added marker for $userId")
                }
            }
        }

        // Hapus marker yang tidak ada di peta

        val activeUserIds = members.keys
        val removeIds = memberMarkers.keys - activeUserIds

        removeIds.forEach{userId ->
            memberMarkers[userId]?.let {marker ->
                binding.mapView.overlays.remove(marker)
            }
            memberMarkers.remove(userId)
            memberPhotoLoaded.remove(userId)
        }
        binding.mapView.invalidate()
    }

    private fun applyFamilyFilter() {
        val selfUserId = tokenManager.getUserId()

        memberMarkers.forEach { (userId, marker) ->
            if (userId == selfUserId) return@forEach

            val shouldShow = viewModel.isMemberInFamily(userId, activeFilterFamilyId)

            if (shouldShow && marker !in binding.mapView.overlays) {
                binding.mapView.overlays.add(marker)
            } else if (!shouldShow && marker in binding.mapView.overlays) {
                binding.mapView.overlays.remove(marker)
            }
        }

        binding.mapView.invalidate()
    }

    private fun setActiveTab(activeButton: Button) {
        for (i in 0 until binding.llTabContainer.childCount) {
            val btn = binding.llTabContainer.getChildAt(i) as? Button ?: continue
            btn.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), R.color.tab_inactive_bg)
            )
            btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
        }
        activeButton.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(requireContext(), R.color.primary_blue)
        )
        activeButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
    }

    private fun showUserInfoBottomSheet(member: MemberPresence) {
        // Saat tab "All Families" (activeFilterFamilyId null), resolve salah satu
        // family yang dibagikan agar greeting tetap punya familyId valid.
        val familyId = activeFilterFamilyId ?: viewModel.getFamilyIdForMember(member.userId) ?: -1
        val photoUrl = viewModel.getMemberPhotoUrl(member.userId)
        val bottomSheet = UserInfoBottomSheetFragment.newInstance(member, familyId, photoUrl)
        bottomSheet.show(parentFragmentManager, "user_info")
    }

    private fun observeFamilies() {
        viewModel.myFamilies.observe(viewLifecycleOwner) { families ->
            populateFamilyTabs(families)
        }
        viewModel.loadMyFamilies()
    }

    private fun observeMemberPresences(){
        viewModel.memberPresences.observe(viewLifecycleOwner) { members ->
            updateMemberMarkers(members)
        }
    }

    private fun setupAllFamiliesTabClick() {
        binding.btnTabAllFamilies.tag = null
        binding.btnTabAllFamilies.setOnClickListener { onTabSelected(null) }
    }

    private fun observeFavoriteLocations() {
        viewModel.favoriteLocations.observe(viewLifecycleOwner) { favorites ->
            updateFavoriteMarkers(favorites)
        }
    }

    private fun updateFavoriteMarkers(favorites: List<com.k03z2s.nimons360.data.local.entity.FavoriteLocationEntity>) {
        // Remove markers for deleted favorites
        val favoriteIds = favorites.map { it.id }.toSet()
        val removeIds = favoriteMarkers.keys - favoriteIds

        removeIds.forEach { id ->
            favoriteMarkers[id]?.let { marker ->
                binding.mapView.overlays.remove(marker)
            }
            favoriteMarkers.remove(id)
        }

        // Add/update markers for favorites
        favorites.forEach { favorite ->
            val existingMarker = favoriteMarkers[favorite.id]

            if (existingMarker != null) {
                // Update existing marker
                existingMarker.position = GeoPoint(favorite.latitude, favorite.longitude)
                existingMarker.title = favorite.name
            } else {
                // Create new marker
                val marker = Marker(binding.mapView).apply {
                    position = GeoPoint(favorite.latitude, favorite.longitude)
                    icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_marker_favorite)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    title = favorite.name
                    snippet = "${favorite.latitude}, ${favorite.longitude}"

                    setOnMarkerClickListener { _, _ ->
                        val bottomSheet = FavoriteLocationDetailBottomSheet.newInstance(
                            id = favorite.id,
                            name = favorite.name,
                            latitude = favorite.latitude,
                            longitude = favorite.longitude,
                            description = favorite.description,
                            onDeleteClick = { favoriteId ->
                                val dialog = DeleteFavoriteLocationDialog.newInstance(
                                    id = favorite.id,
                                    name = favorite.name,
                                    latitude = favorite.latitude,
                                    longitude = favorite.longitude
                                ) { idToDelete ->
                                    viewModel.deleteFavoriteLocation(idToDelete, tokenManager.getUserId())
                                    Snackbar.make(binding.root, "Lokasi favorit dihapus", Snackbar.LENGTH_SHORT).show()
                                }
                                dialog.show(parentFragmentManager, "DeleteFavoriteLocationDialog")
                            },
                            onEditClick = { favoriteId ->
                                val editSheet = MarkLocationBottomSheet.newInstance(
                                    lat = favorite.latitude,
                                    lon = favorite.longitude,
                                    id = favorite.id,
                                    name = favorite.name,
                                    desc = favorite.description,
                                    isFavorite = favorite.isFavorite
                                )
                                editSheet.show(parentFragmentManager, "MarkLocationBottomSheet")
                            }
                        )
                        bottomSheet.show(parentFragmentManager, "FavoriteLocationDetailBottomSheet")
                        true
                    }
                    setInfoWindow(null)
                }
                favoriteMarkers[favorite.id] = marker
                binding.mapView.overlays.add(marker)
            }
        }
        binding.mapView.invalidate()
    }

    private fun showDeleteFavoriteDialog(favoriteId: Int, favoriteName: String, latitude: Double, longitude: Double) {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Hapus Lokasi Favorit")
            .setMessage(
                "Hapus \"$favoriteName\"?\n\nKoordinat: ${"%.5f".format(latitude)}, ${"%.5f".format(longitude)}"
            )
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.deleteFavoriteLocation(favoriteId, tokenManager.getUserId())
                Snackbar.make(binding.root, "Lokasi favorit dihapus", Snackbar.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
        if (hasLocationPermission()) startLocationUpdates()

        selfMarker?.let {
            binding.mapView.overlays.remove(it)
        }
        selfMarker = null

        // register sensor listener
        rotationVectorSensor?.let { sensor ->
            sensorManager.registerListener(
                this,
                sensor,
                SensorManager.SENSOR_DELAY_UI
            )
        }

        // Defer WebSocket connection dengan delay yang lebih cukup
        viewLifecycleOwner.lifecycleScope.launch {
            delay(400) // Increased delay untuk prevent blocking UI
            Log.d("MapFragment", "Loading map data from onResume()")
            viewModel.loadMyFamilies()
            connectWebSocket()
        }
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
        fusedLocationClient.removeLocationUpdates(locationCallback)
        sensorManager.unregisterListener(this)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        memberMarkers.values.forEach { marker ->
            binding.mapView.overlays.remove(marker)
        }
        memberMarkers.clear()

        favoriteMarkers.values.forEach { marker ->
            binding.mapView.overlays.remove(marker)
        }
        favoriteMarkers.clear()

        _binding = null
    }

    override fun onSensorChanged(event: SensorEvent){
        if (event?.sensor?. type != Sensor.TYPE_ROTATION_VECTOR) return
        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
        val isLandscape = resources.configuration.orientation ==
            android.content.res.Configuration.ORIENTATION_LANDSCAPE
        val adjustedMatrix = FloatArray(9)
        if (isLandscape) {
            SensorManager.remapCoordinateSystem(
                rotationMatrix,
                SensorManager.AXIS_Y,
                SensorManager.AXIS_MINUS_X,
                adjustedMatrix
            )
        } else {
            adjustedMatrix.indices.forEach { adjustedMatrix[it] = rotationMatrix[it] }
        }

        SensorManager.getOrientation(adjustedMatrix, orientationAngles)
        var azimuthDegrees = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()

        if (azimuthDegrees < 0) azimuthDegrees += 360f

        currentAzimuth = azimuthDegrees

        viewModel.myLocation.value?.let{ loc ->
            viewModel.updateMyLocation(loc.latitude, loc.longitude, currentAzimuth)
        }

        selfMarker?.let { marker ->
            marker.rotation = -currentAzimuth
            binding.mapView.invalidate()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int){}

    private fun showSaveFavoriteDialog(latitude: Double, longitude: Double) {
//        val currentLoc = viewModel.myLocation.value
//        if (currentLoc == null) {
//            Snackbar.make(binding.root, "Tunggu sampai lokasi didapatkan", Snackbar.LENGTH_SHORT)
//                .show()
//            return
//        }
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_favorite_location, null)

        val tvCoordinate = dialogView.findViewById<TextView>(R.id.tvCoordinatePreview)
        val etName = dialogView.findViewById<TextInputEditText>(R.id.etFavoriteName)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnCancel)
        val btnSave = dialogView.findViewById<MaterialButton>(R.id.btnSaveFavorite)

        tvCoordinate.text = "Lat: ${"%.5f".format(latitude)}, Lon: ${"%.5f".format(longitude)}"

        val dialog = android.app.AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnSave.setOnClickListener {
            val name = etName.text?.toString()?.trim().orEmpty()
            if (name.isEmpty()) {
                etName.error = "Nama lokasi wajib diisi"
                return@setOnClickListener
            }
            viewModel.addFavoriteLocation(tokenManager.getUserId(), name, latitude, longitude)
            Snackbar.make(binding.root, "Lokasi favorit disimpan", Snackbar.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.show()
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.85).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }
    }
