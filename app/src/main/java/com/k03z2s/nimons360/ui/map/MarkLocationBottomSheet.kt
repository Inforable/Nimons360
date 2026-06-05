package com.k03z2s.nimons360.ui.map

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.k03z2s.nimons360.data.local.entity.FavoriteLocationEntity
import com.k03z2s.nimons360.data.local.entity.LocationPhotoEntity
import com.k03z2s.nimons360.databinding.BottomSheetMarkLocationBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class MarkLocationBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetMarkLocationBinding? = null
    private val binding get() = _binding!!

    private val selectedImageUris = mutableListOf<Uri>()
    private var tempCameraUri: Uri? = null

    private val pickMediaLauncher = registerForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(5)) { uris ->
        if (uris.isNotEmpty()){
            selectedImageUris.addAll(uris)
            binding.tvPhotoCount.text = "${selectedImageUris.size} photos selected"
        }
    }

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { isSuccess ->
        if (isSuccess && tempCameraUri != null){
            selectedImageUris.add(tempCameraUri!!)
            binding.tvPhotoCount.text = "${selectedImageUris.size} photos selected"
        }
    }

    private val requestCameraPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchCamera()
        else Toast.makeText(requireContext(), "Camera permission denied", Toast.LENGTH_SHORT).show()
    }

    private val requestGalleryPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchGallery()
        else Toast.makeText(requireContext(), "Storage permission denied", Toast.LENGTH_SHORT).show()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = BottomSheetMarkLocationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val initialLat = arguments?.getDouble("lat") ?: 0.0
        val initialLon = arguments?.getDouble("lon") ?: 0.0
        val id = arguments?.getInt("id") ?: 0
        val name = arguments?.getString("name") ?: ""
        val desc = arguments?.getString("desc") ?: ""
        val isFavorite = arguments?.getBoolean("isFavorite") ?: false

        binding.etLat.setText(initialLat.toString())
        binding.etLon.setText(initialLon.toString())
        
        if (id != 0) {
            binding.tvTitle.text = "Edit Location"
            binding.etLocationName.setText(name)
            binding.etLocationDesc.setText(desc)
            binding.cbIsFavorite.isChecked = isFavorite
        }

        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnClose.setOnClickListener { dismiss() }

        binding.chipCurrentLocation.setOnClickListener {
            if (androidx.core.content.ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                val fusedLocationClient = com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(requireActivity())
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    if (location != null) {
                        binding.etLat.setText(location.latitude.toString())
                        binding.etLon.setText(location.longitude.toString())
                        Toast.makeText(requireContext(), "Current location applied", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "Location not found", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(requireContext(), "Location permission not granted", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnGaleri.setOnClickListener {
            val galleryPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_IMAGES
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }
            if (ContextCompat.checkSelfPermission(requireContext(), galleryPermission) == PackageManager.PERMISSION_GRANTED) {
                launchGallery()
            } else {
                requestGalleryPermission.launch(galleryPermission)
            }
        }
        binding.btnKamera.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                launchCamera()
            } else {
                requestCameraPermission.launch(Manifest.permission.CAMERA)
            }
        }
        binding.btnSave.setOnClickListener {
            saveLocationToDatabase()
        }

    }
    private fun launchCamera() {
        val tempFile = File(requireContext().filesDir, "kamera_${System.currentTimeMillis()}.jpg")
        tempFile.createNewFile()
        tempCameraUri = FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.fileprovider", tempFile)
        takePictureLauncher.launch(tempCameraUri)
    }

    private fun launchGallery() {
        pickMediaLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    private fun saveLocationToDatabase() {
        val name = binding.etLocationName.text.toString().trim()
        val desc = binding.etLocationDesc.text.toString().trim()
        val lat = binding.etLat.text.toString().toDoubleOrNull() ?: 0.0
        val lon = binding.etLon.text.toString().toDoubleOrNull() ?: 0.0
        val isFavorite = binding.cbIsFavorite.isChecked // Membaca status checkbox
        val id = arguments?.getInt("id") ?: 0

        if (name.isEmpty()) {
            binding.etLocationName.error = "Name is required"
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val db = com.k03z2s.nimons360.di.ServiceLocator.getAppDatabase(requireContext())
            val userId = com.k03z2s.nimons360.di.ServiceLocator.getTokenManager(requireContext()).getUserId()
            
            var locationId = id.toLong()
            if (id == 0) {
                val newLocation = FavoriteLocationEntity(
                    userId = userId,
                    name = name,
                    description = desc,
                    latitude = lat,
                    longitude = lon,
                    isFavorite = isFavorite
                )
                locationId = db.favoriteLocationDao().addFavorite(newLocation)
            } else {
                val existingLoc = db.favoriteLocationDao().getFavoriteById(id)
                if (existingLoc != null) {
                    val updatedLocation = existingLoc.copy(
                        name = name,
                        description = desc,
                        latitude = lat,
                        longitude = lon,
                        isFavorite = isFavorite
                    )
                    db.favoriteLocationDao().updateFavorite(updatedLocation)
                }
            }
            
            val photoEntities = mutableListOf<LocationPhotoEntity>()
            for (uri in selectedImageUris) {
                val savedPath = copyUriToInternalStorage(requireContext(), uri)
                if (savedPath != null) {
                    photoEntities.add(
                        LocationPhotoEntity(
                            locationId = locationId.toInt(),
                            filePath = savedPath
                        )
                    )
                }
            }
            if (photoEntities.isNotEmpty()) {
                db.favoriteLocationDao().insertLocationPhotos(photoEntities)
            }
            withContext(Dispatchers.Main) {
                Toast.makeText(requireContext(), "Location Saved!", Toast.LENGTH_SHORT).show()
                dismiss()
            }
        }
    }
    private fun copyUriToInternalStorage(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val outputFile = File(context.filesDir, "foto_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(outputFile)

            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()

            outputFile.absolutePath
        } catch (e: Exception) { null }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(
            lat: Double, 
            lon: Double, 
            id: Int = 0, 
            name: String = "", 
            desc: String = "",
            isFavorite: Boolean = false
        ): MarkLocationBottomSheet {
            val fragment = MarkLocationBottomSheet()
            val args = Bundle().apply {
                putDouble("lat", lat)
                putDouble("lon", lon)
                putInt("id", id)
                putString("name", name)
                putString("desc", desc)
                putBoolean("isFavorite", isFavorite)
            }
            fragment.arguments = args
            return fragment
        }
    }
}