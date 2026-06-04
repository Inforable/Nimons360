package com.k03z2s.nimons360.ui.families

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.k03z2s.nimons360.R

class SendMessageBottomSheet(
    private val onSendSubmit: (String) -> Unit
) : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottom_sheet_send_message, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etMessage = view.findViewById<TextInputEditText>(R.id.etMessage)
        val btnCancel = view.findViewById<MaterialButton>(R.id.btnCancelMessage)
        val btnConfirm = view.findViewById<MaterialButton>(R.id.btnConfirmMessage)

        btnCancel.setOnClickListener { dismiss() }

        btnConfirm.setOnClickListener {
            val message = etMessage.text.toString().trim()
            if (message.isEmpty()) {
                etMessage.error = "Please enter a message"
            } else {
                onSendSubmit(message)
                dismiss()
            }
        }
    }
}
