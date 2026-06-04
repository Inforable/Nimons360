package com.k03z2s.nimons360.ui.families

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder
import com.k03z2s.nimons360.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class ShareFamilyQrBottomSheet : BottomSheetDialogFragment() {

    private var familyId: Int = -1
    private var familyCode: String = ""
    private var familyName: String = ""

    private var qrBitmap: Bitmap? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottom_sheet_share_qr, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        familyId = arguments?.getInt(ARG_FAMILY_ID, -1) ?: -1
        familyCode = arguments?.getString(ARG_FAMILY_CODE).orEmpty()
        familyName = arguments?.getString(ARG_FAMILY_NAME).orEmpty()

        val ivQr = view.findViewById<ImageView>(R.id.ivQr)
        val progressQr = view.findViewById<ProgressBar>(R.id.progressQr)
        val tvName = view.findViewById<TextView>(R.id.tvQrFamilyName)
        val btnShare = view.findViewById<MaterialButton>(R.id.btnShareQrImage)
        val btnClose = view.findViewById<MaterialButton>(R.id.btnCloseQr)

        tvName.text = familyName
        btnClose.setOnClickListener { dismiss() }

        generateQr(ivQr, progressQr, btnShare)

        btnShare.setOnClickListener { shareQrImage() }
    }

    private fun generateQr(ivQr: ImageView, progressQr: ProgressBar, btnShare: MaterialButton) {
        // Deep link yang sama dengan Share Family Link (#14) & handler (#15)
        val content = "nimons360://family/$familyId?code=$familyCode"
        progressQr.isVisible = true
        btnShare.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            val bitmap = withContext(Dispatchers.Default) {
                try {
                    BarcodeEncoder().encodeBitmap(content, BarcodeFormat.QR_CODE, 512, 512)
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to encode QR", e)
                    null
                }
            }
            progressQr.isVisible = false
            if (bitmap != null) {
                qrBitmap = bitmap
                ivQr.setImageBitmap(bitmap)
                btnShare.isEnabled = true
            } else {
                Toast.makeText(requireContext(), "Failed to generate QR code", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun shareQrImage() {
        val bitmap = qrBitmap ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val uri = withContext(Dispatchers.IO) {
                try {
                    val dir = File(requireContext().cacheDir, "qr").apply { mkdirs() }
                    val file = File(dir, "family_$familyId.png")
                    FileOutputStream(file).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    FileProvider.getUriForFile(
                        requireContext(),
                        "${requireContext().packageName}.fileprovider",
                        file
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to save QR image", e)
                    null
                }
            }

            if (uri == null) {
                Toast.makeText(requireContext(), "Couldn't prepare QR image", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "Join my family \"$familyName\" on Nimons360!")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(shareIntent, "Share Family QR"))
        }
    }

    companion object {
        private const val TAG = "ShareFamilyQrBottomSheet"
        private const val ARG_FAMILY_ID = "familyId"
        private const val ARG_FAMILY_CODE = "familyCode"
        private const val ARG_FAMILY_NAME = "familyName"

        fun newInstance(familyId: Int, familyCode: String, familyName: String) =
            ShareFamilyQrBottomSheet().apply {
                arguments = bundleOf(
                    ARG_FAMILY_ID to familyId,
                    ARG_FAMILY_CODE to familyCode,
                    ARG_FAMILY_NAME to familyName
                )
            }
    }
}
