package com.k03z2s.nimons360.ui.map

import android.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.k03z2s.nimons360.databinding.DialogDeleteFavoriteLocationBinding

class DeleteFavoriteLocationDialog : DialogFragment() {

    private var _binding: DialogDeleteFavoriteLocationBinding? = null
    private val binding get() = _binding!!

    private var onDeleteClick: ((Int) -> Unit)? = null

    companion object {
        private const val ARG_ID = "arg_id"
        private const val ARG_NAME = "arg_name"
        private const val ARG_LAT = "arg_lat"
        private const val ARG_LON = "arg_lon"

        fun newInstance(
            id: Int,
            name: String,
            latitude: Double,
            longitude: Double,
            onDeleteClick: (Int) -> Unit
        ): DeleteFavoriteLocationDialog {
            return DeleteFavoriteLocationDialog().apply {
                arguments = Bundle().apply {
                    putInt(ARG_ID, id)
                    putString(ARG_NAME, name)
                    putDouble(ARG_LAT, latitude)
                    putDouble(ARG_LON, longitude)
                }
                this.onDeleteClick = onDeleteClick
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogDeleteFavoriteLocationBinding.inflate(inflater, container, false)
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
        val favoriteId = requireArguments().getInt(ARG_ID)
        val name = requireArguments().getString(ARG_NAME).orEmpty()
        val latitude = requireArguments().getDouble(ARG_LAT)
        val longitude = requireArguments().getDouble(ARG_LON)

        binding.tvDeleteMessage.text =
            "Hapus lokasi favorit \"$name\"?\n\nLat: ${"%.5f".format(latitude)}, Lon: ${"%.5f".format(longitude)}"

        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnDelete.setOnClickListener {
            onDeleteClick?.invoke(favoriteId)
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}