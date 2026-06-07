package com.k03z2s.nimons360.ui.customizepin

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.databinding.FragmentCustomizePinBinding
import com.k03z2s.nimons360.databinding.ItemPinOptionBinding
import com.k03z2s.nimons360.service.PinDownloadService
import java.io.File

class CustomizePinFragment : Fragment() {

    private var _binding: FragmentCustomizePinBinding? = null
    private val binding get() = _binding!!

    private data class PinOption(
        val serverName: String,
        val displayName: String
    )

    private val pinOptions = listOf(
        PinOption("avatar", "Avatar"),
        PinOption("redpin", "Pin Point"),
        PinOption("lizard", "Lizard"),
        PinOption("star", "Star"),
        PinOption("moon", "Moon"),
        PinOption("smile", "Smile")
    )

    private lateinit var cardBindings: List<ItemPinOptionBinding>

    private val downloadReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            refreshAllCards()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCustomizePinBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        cardBindings = listOf(
            binding.pinCardAvatar,
            binding.pinCardPinpoint,
            binding.pinCardLizard,
            binding.pinCardStar,
            binding.pinCardMoon,
            binding.pinCardSmile
        )

        cardBindings.forEachIndexed { index, card ->
            val option = pinOptions[index]
            card.tvPinName.text = option.displayName
            card.btnPinAction.setOnClickListener { onPinActionClicked(option, card) }
        }

        binding.btnResetDefault.setOnClickListener {
            getPrefs().edit()
                .remove(PinDownloadService.PREFS_KEY_PATH)
                .putString(PinDownloadService.PREFS_KEY_NAME, "default")
                .apply()
            refreshAllCards()
            Toast.makeText(requireContext(), "Pin dikembalikan ke bawaan (Default)", Toast.LENGTH_SHORT).show()
        }

        refreshAllCards()
    }

    override fun onResume() {
        super.onResume()
        requireContext().registerReceiver(
            downloadReceiver,
            IntentFilter(Intent.ACTION_SYNC),
            Context.RECEIVER_NOT_EXPORTED
        )
        refreshAllCards()
    }

    override fun onPause() {
        super.onPause()
        try { requireContext().unregisterReceiver(downloadReceiver) } catch (_: Exception) {}
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun onPinActionClicked(option: PinOption, card: ItemPinOptionBinding) {
        val localFile = localFileFor(option.serverName)
        val activeName = getPrefs().getString(PinDownloadService.PREFS_KEY_NAME, "default")

        when {
            activeName == option.serverName -> {
                Toast.makeText(requireContext(), "Pin ini sudah digunakan", Toast.LENGTH_SHORT).show()
            }
            option.serverName == "avatar" -> {
                activateAvatarPin(option)
            }
            localFile.exists() -> {
                activatePin(option, localFile)
            }
            else -> {
                Toast.makeText(requireContext(), "Mengunduh pin ${option.displayName}\u2026", Toast.LENGTH_SHORT).show()
                PinDownloadService.start(requireContext(), option.serverName)
                card.tvPinStatus.text = "Sedang diunduh\u2026"
                card.btnPinAction.isEnabled = false

                card.root.postDelayed(object : Runnable {
                    override fun run() {
                        if (localFile.exists()) {
                            refreshAllCards()
                        } else if (_binding != null) {
                            card.root.postDelayed(this, 1500)
                        }
                    }
                }, 1500)
            }
        }
    }

    private fun activateAvatarPin(option: PinOption) {
        getPrefs().edit()
            .remove(PinDownloadService.PREFS_KEY_PATH)
            .putString(PinDownloadService.PREFS_KEY_NAME, option.serverName)
            .apply()
        refreshAllCards()
        Toast.makeText(requireContext(), "Pin \"${option.displayName}\" diaktifkan!", Toast.LENGTH_SHORT).show()
    }

    private fun activatePin(option: PinOption, file: File) {
        getPrefs().edit()
            .putString(PinDownloadService.PREFS_KEY_PATH, file.absolutePath)
            .putString(PinDownloadService.PREFS_KEY_NAME, option.serverName)
            .apply()
        refreshAllCards()
        Toast.makeText(requireContext(), "Pin \"${option.displayName}\" diaktifkan!", Toast.LENGTH_SHORT).show()
    }

    private fun refreshAllCards() {
        val activeName = getPrefs().getString(PinDownloadService.PREFS_KEY_NAME, "default")

        binding.tvActivePinName.text = pinOptions.find { it.serverName == activeName }?.displayName ?: "Default"
        binding.tvActivePinName.contentDescription = "Pin aktif saat ini: ${binding.tvActivePinName.text}"
        binding.btnResetDefault.visibility = if (activeName == "default") View.GONE else View.VISIBLE

        cardBindings.forEachIndexed { index, card ->
            val option = pinOptions[index]
            val localFile = localFileFor(option.serverName)
            val isActive = activeName == option.serverName
            val isDownloaded = option.serverName == "avatar" || localFile.exists()

            card.tvPinName.text = option.displayName

            when {
                isActive -> {
                    card.tvPinStatus.text = "Sedang digunakan"
                    card.tvPinStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary_blue))
                    card.btnPinAction.text = "Digunakan"
                    card.btnPinAction.isEnabled = false
                    card.btnPinAction.backgroundTintList = ContextCompat.getColorStateList(requireContext(), R.color.primaryColor)
                    card.btnPinAction.setTextColor(ContextCompat.getColor(requireContext(), R.color.onPrimaryColor))
                }
                isDownloaded -> {
                    card.tvPinStatus.text = if (option.serverName == "avatar") "Bawaan" else "Sudah diunduh"
                    card.tvPinStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.textSecondary))
                    card.btnPinAction.text = "Gunakan"
                    card.btnPinAction.isEnabled = true
                    card.btnPinAction.backgroundTintList = ContextCompat.getColorStateList(requireContext(), R.color.primaryColor)
                    card.btnPinAction.setTextColor(ContextCompat.getColor(requireContext(), R.color.onPrimaryColor))
                }
                else -> {
                    card.tvPinStatus.text = "Belum diunduh"
                    card.tvPinStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.textSecondary))
                    card.btnPinAction.text = "Unduh"
                    card.btnPinAction.isEnabled = true
                    card.btnPinAction.backgroundTintList = ContextCompat.getColorStateList(requireContext(), R.color.tab_inactive_bg)
                    card.btnPinAction.setTextColor(ContextCompat.getColor(requireContext(), R.color.textPrimary))
                }
            }

            // Accessibility: unique spoken labels so repeated cards aren't announced identically
            card.btnPinAction.contentDescription = "${card.btnPinAction.text} ${option.displayName}"
            card.tvPinStatus.contentDescription = "${option.displayName}, ${card.tvPinStatus.text}"

            if (isDownloaded) {
                if (option.serverName == "avatar") {
                    card.ivPinPreview.setImageDrawable(
                        ContextCompat.getDrawable(requireContext(), R.drawable.bg_avatar_circle)
                    )
                } else {
                    val bmp = BitmapFactory.decodeFile(localFile.absolutePath)
                    if (bmp != null) card.ivPinPreview.setImageBitmap(bmp)
                }
            } else {
                card.ivPinPreview.setImageDrawable(
                    ContextCompat.getDrawable(requireContext(), R.drawable.ic_location_pin)
                )
            }
        }
    }

    private fun localFileFor(serverName: String): File =
        File(requireContext().filesDir, "pin_$serverName.png")

    private fun getPrefs() =
        requireContext().getSharedPreferences(PinDownloadService.PREFS_NAME, Context.MODE_PRIVATE)
}
