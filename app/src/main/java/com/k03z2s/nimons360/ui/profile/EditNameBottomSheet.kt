package com.k03z2s.nimons360.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.k03z2s.nimons360.databinding.DialogEditNameBinding

class EditNameBottomSheet : BottomSheetDialogFragment() {

    private var _binding: DialogEditNameBinding? = null
    private val binding get() = _binding!!
    private var onSaveClick: ((String) -> Unit)? = null

    companion object {
        private const val ARG_CURRENT_NAME = "current_name"

        fun newInstance(
            currentName: String,
            onSaveClick: (String) -> Unit
        ): EditNameBottomSheet {
            return EditNameBottomSheet().apply {
                arguments = Bundle().apply {
                    putString(ARG_CURRENT_NAME, currentName)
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
        _binding = DialogEditNameBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Isi input 
        val currentName = arguments?.getString(ARG_CURRENT_NAME) ?: ""
        binding.etDisplayName.setText(currentName)

        binding.etDisplayName.selectAll()

        setupClickListeners()
    }

    private fun setupClickListeners() {

        // Cancel
        binding.btnCancel.setOnClickListener {
            dismiss()
        }

        // Save
        binding.btnSave.setOnClickListener {
            val newName = binding.etDisplayName.text.toString().trim()

            if (newName.isBlank()) {
                binding.tilDisplayName.error = "Nama tidak boleh kosong"
                return@setOnClickListener
            }

            onSaveClick?.invoke(newName)

            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}