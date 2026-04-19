package com.k03z2s.nimons360.ui.map

import android.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.k03z2s.nimons360.databinding.DialogAddFavoriteLocationBinding

class AddFavoriteLocationDialog : DialogFragment() {

    private var _binding: DialogAddFavoriteLocationBinding? = null
    private val binding get() = _binding!!

    private var onSaveClick: ((String, Double, Double) -> Unit)? = null

    companion object {
        private const val ARG_LAT = "arg_lat"
        private const val ARG_LON = "arg_lon"

        fun newInstance(
            latitude: Double,
            longitude: Double,
            onSaveClick: (String, Double, Double) -> Unit
        ): AddFavoriteLocationDialog {
            return AddFavoriteLocationDialog().apply {
                arguments = Bundle().apply {
                    putDouble(ARG_LAT, latitude)
                    putDouble(ARG_LON, longitude)
                }
                this.onSaveClick = onSaveClick
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddFavoriteLocationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.85).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.window?.setBackgroundDrawableResource(R.color.transparent)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val latitude = requireArguments().getDouble(ARG_LAT)
        val longitude = requireArguments().getDouble(ARG_LON)

        binding.tvCoordinatePreview.text =
            "Lat: ${"%.5f".format(latitude)}, Lon: ${"%.5f".format(longitude)}"

        binding.btnCancel.setOnClickListener { dismiss() }

        binding.btnSaveFavorite.setOnClickListener {
            val name = binding.etFavoriteName.text?.toString()?.trim().orEmpty()
            if (name.isEmpty()) {
                binding.etFavoriteName.error = "Nama lokasi wajib diisi"
                return@setOnClickListener
            }
            onSaveClick?.invoke(name, latitude, longitude)
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}