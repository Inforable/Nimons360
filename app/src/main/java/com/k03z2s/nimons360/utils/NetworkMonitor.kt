package com.k03z2s.nimons360.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

object NetworkMonitor {

    private val _isConnected = MutableLiveData<Boolean>()
    val isConnected: LiveData<Boolean> = _isConnected

    // Simpan status internet (untuk bonus B2)
    private val _internetStatus = MutableLiveData<String>()
    val internetStatus: LiveData<String> = _internetStatus

    private var connectivityManager: ConnectivityManager? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    fun start(context: Context) {
        connectivityManager = context.getSystemService(
            Context.CONNECTIVITY_SERVICE
        ) as ConnectivityManager

        checkCurrentConnection()

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        
        networkCallback = object : ConnectivityManager.NetworkCallback() {

            // When koneksi tersedia
            override fun onAvailable(network: Network) {
                _isConnected.postValue(true)
                updateInternetStatus()
            }

            // When lost connection
            override fun onLost(network: Network) {
                _isConnected.postValue(false)
            }

            // When ganti jaringan
            override fun onCapabilitiesChanged(
                network: Network,
                capabilities: NetworkCapabilities
            ) {
                val hasInternet = capabilities.hasCapability(
                    NetworkCapabilities.NET_CAPABILITY_INTERNET
                )
                _isConnected.postValue(hasInternet)
                if (hasInternet) updateInternetStatus()
            }
        }

        connectivityManager?.registerNetworkCallback(request, networkCallback!!)
    }

    fun stop() {
        networkCallback?.let {
            connectivityManager?.unregisterNetworkCallback(it)
        }
        networkCallback = null
        connectivityManager = null
    }

    private fun checkCurrentConnection() {
        val capabilities = connectivityManager
            ?.getNetworkCapabilities(connectivityManager?.activeNetwork)

        val connected = capabilities?.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET
        ) ?: false

        _isConnected.postValue(connected)
        if (connected) updateInternetStatus()
    }

    private fun updateInternetStatus() {
        val capabilities = connectivityManager
            ?.getNetworkCapabilities(connectivityManager?.activeNetwork)

        val status = when {
            capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true ->
                "wifi"
            capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true ->
                "mobile"
            else -> "wifi" // default
        }

        _internetStatus.postValue(status)
    }

    fun getCurrentInternetStatus(): String {
        return _internetStatus.value ?: "wifi"
    }

    fun isCurrentlyConnected(): Boolean {
        return _isConnected.value ?: false
    }
}