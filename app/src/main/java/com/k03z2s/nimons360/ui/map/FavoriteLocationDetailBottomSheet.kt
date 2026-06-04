package com.k03z2s.nimons360.ui.map

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.k03z2s.nimons360.databinding.BottomSheetFavoriteLocationDetailBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import com.k03z2s.nimons360.di.ServiceLocator

class FavoriteLocationDetailBottomSheet(
    private val onDeleteClick: (Int) -> Unit,
    private val onEditClick: (Int) -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: BottomSheetFavoriteLocationDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetFavoriteLocationDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val id = arguments?.getInt("id") ?: 0
        val name = arguments?.getString("name") ?: ""
        val latitude = arguments?.getDouble("latitude") ?: 0.0
        val longitude = arguments?.getDouble("longitude") ?: 0.0
        val description = arguments?.getString("description") ?: ""

        binding.tvTitle.text = name
        binding.chipLocation.text = "${latitude}, ${longitude}"
        binding.tvDescription.text = description.ifEmpty { "No description available." }

        binding.btnClose.setOnClickListener { dismiss() }

        binding.btnDelete.setOnClickListener {
            onDeleteClick(id)
            dismiss()
        }

        binding.btnEdit.setOnClickListener {
            onEditClick(id)
            dismiss()
        }

        loadPhotos(id)
    }

    private fun loadPhotos(locationId: Int) {
        lifecycleScope.launch(Dispatchers.IO) {
            val db = ServiceLocator.getAppDatabase(requireContext())
            val photos = db.favoriteLocationDao().getPhotosByLocationId(locationId)
            
            withContext(Dispatchers.Main) {
                if (photos.isEmpty()) {
                    binding.llPhotos.visibility = View.GONE
                } else {
                    val density = requireContext().resources.displayMetrics.density
                    val sizePx = (100 * density).toInt()
                    val marginPx = (8 * density).toInt()
                    
                    photos.forEach { photo ->
                        val imageView = ImageView(requireContext()).apply {
                            layoutParams = LinearLayout.LayoutParams(sizePx, sizePx).apply {
                                marginEnd = marginPx
                            }
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            setImageURI(Uri.fromFile(File(photo.filePath)))
                        }
                        binding.llPhotos.addView(imageView)
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(
            id: Int,
            name: String,
            latitude: Double,
            longitude: Double,
            description: String,
            onDeleteClick: (Int) -> Unit,
            onEditClick: (Int) -> Unit
        ): FavoriteLocationDetailBottomSheet {
            val fragment = FavoriteLocationDetailBottomSheet(onDeleteClick, onEditClick)
            val args = Bundle()
            args.putInt("id", id)
            args.putString("name", name)
            args.putDouble("latitude", latitude)
            args.putDouble("longitude", longitude)
            args.putString("description", description)
            fragment.arguments = args
            return fragment
        }
    }
}
