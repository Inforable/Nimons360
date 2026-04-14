package com.k03z2s.nimons360.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.databinding.DialogSignOutBinding

class SignOutDialog : DialogFragment() {

    private var _binding: DialogSignOutBinding? = null
    private val binding get() = _binding!!

    private var onConfirmClick: (() -> Unit)? = null

    companion object {
        fun newInstance(onConfirmClick: () -> Unit): SignOutDialog {
            return SignOutDialog().apply {
                this.onConfirmClick = onConfirmClick
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogSignOutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.85).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupClickListeners()
    }

    private fun setupClickListeners() {

        // Cancel
        binding.btnCancel.setOnClickListener {
            dismiss()
        }

        // Sign Out
        binding.btnSignOut.setOnClickListener {
            onConfirmClick?.invoke()
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}