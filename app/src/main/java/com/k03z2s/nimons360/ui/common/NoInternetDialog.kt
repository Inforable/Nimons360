package com.k03z2s.nimons360.ui.common

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.k03z2s.nimons360.databinding.DialogNoInternetBinding

class NoInternetDialog : DialogFragment() {

    private var _binding: DialogNoInternetBinding? = null
    private val binding get() = _binding!!

    companion object {
        const val TAG = "NoInternetDialog"

        fun newInstance(): NoInternetDialog {
            return NoInternetDialog()
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogNoInternetBinding.inflate(LayoutInflater.from(context))

        val dialog = Dialog(requireContext())
        dialog.setContentView(binding.root)

        dialog.setCancelable(false)
        dialog.setCanceledOnTouchOutside(false)

        return dialog
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.85).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}