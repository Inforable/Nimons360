package com.k03z2s.nimons360.ui.families

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.textfield.TextInputEditText
import com.k03z2s.nimons360.R

class JoinFamilyBottomSheet(
    private val onJoinSubmit: (String) -> Unit
) : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottom_sheet_join_family, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etCode = view.findViewById<TextInputEditText>(R.id.etFamilyCode)
        val btnSubmit = view.findViewById<Button>(R.id.btnSubmitJoin)

        btnSubmit.setOnClickListener {
            val code = etCode.text.toString().trim()
            if (code.length == 6) {
                onJoinSubmit(code)
                dismiss()
            } else {
                etCode.error = "Code must be exactly 6 characters"
            }
        }
    }
}
