package com.k03z2s.nimons360.ui.map

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = BottomSheetMarkLocationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?){
        super.onViewCreated(view, savedInstanceState)
        val initialLat = arguments?.getDouble("lat") ?: 0.0
        val initialLon = arguments?.getDouble("lon") ?: 0.0
        binding.etLat.setText(initialLat.toString())
        binding.etLon.setText(initialLon.toString())

        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnClose.setOnClickListener { dismiss() }

        binding.chipCurrentLocation.setOnClickListener {
            Toast.makeText(requireContext(), "Current location applied", Toast.LENGTH_SHORT).show()
        }

        binding.btnGaleri.setOnClickListener {
            pickMediaLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        binding.btnKamera.setOnClickListener {
            val tempFile =
                File(requireContext().filesDir, "kamera_${System.currentTimeMillis()}.jpg")
            tempCameraUri = FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.fileprovider", tempFile)
            takePictureLauncher.launch(tempCameraUri)
        }
        binding.btnSave.setOnClickListener {
            saveLocationToDatabase()
        }

    }
    private fun saveLocationToDatabase() {
        val name = binding.etLocationName.text.toString().trim()
        val desc = binding.etLocationDesc.text.toString().trim()
        val lat = binding.etLat.text.toString().toDoubleOrNull() ?: 0.0
        val lon = binding.etLon.text.toString().toDoubleOrNull() ?: 0.0
        val isFavorite = binding.cbIsFavorite.isChecked // Membaca status checkbox

        if (name.isEmpty()) {
            binding.etLocationName.error = "Name is required"
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val db = com.k03z2s.nimons360.di.ServiceLocator.getAppDatabase(requireContext())
            val userId = com.k03z2s.nimons360.di.ServiceLocator.getTokenManager(requireContext()).getUserId()
            val newLocation = FavoriteLocationEntity(
                userId = userId,
                name = name,
                description = desc,
                latitude = lat,
                longitude = lon,
                isFavorite = isFavorite
            )
            val locationId = db.favoriteLocationDao().addFavorite(newLocation)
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
        fun newInstance(lat: Double, lon: Double): MarkLocationBottomSheet {
            val fragment = MarkLocationBottomSheet()
            val args = Bundle()
            args.putDouble("lat", lat)
            args.putDouble("lon", lon)
            fragment.arguments = args
            return fragment
        }
    }
}