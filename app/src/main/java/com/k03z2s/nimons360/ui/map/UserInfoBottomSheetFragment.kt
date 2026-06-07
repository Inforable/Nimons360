package com.k03z2s.nimons360.ui.map

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.databinding.BottomSheetUserInfoBinding
import com.k03z2s.nimons360.di.ServiceLocator
import com.k03z2s.nimons360.domain.model.MemberPresence
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class UserInfoBottomSheetFragment : BottomSheetDialogFragment() {

    private var _binding: BottomSheetUserInfoBinding? = null
    private val binding get() = _binding!!

    private var familyId: Int = -1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = BottomSheetUserInfoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        familyId = arguments?.getInt("familyId", -1) ?: -1

        val member = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable("member", MemberPresence::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable("member")
        } ?: return

        binding.tvAvatarLarge.text = member.fullName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
        // Layer the real profile photo over the initial when one is available.
        val photoUrl = com.k03z2s.nimons360.utils.ImageUrl.toAbsolute(arguments?.getString("photoUrl"))
        if (photoUrl != null) {
            binding.ivAvatarLarge.isVisible = true
            com.bumptech.glide.Glide.with(this)
                .load(photoUrl)
                .circleCrop()
                .into(binding.ivAvatarLarge)
        } else {
            binding.ivAvatarLarge.isVisible = false
        }
        binding.tvMemberName.text = member.fullName
        binding.tvMemberEmail.text = member.email
        binding.tvBatteryValue.text = "${member.batteryLevel}%"
        binding.tvLocationValue.text = "%.3f, %.3f".format(member.latitude, member.longitude)
        binding.tvNetworkValue.text = if (member.internetStatus == "wifi") "Wi-Fi" else "4G LTE"
        binding.ivNetworkIcon.setImageResource(
            if (member.internetStatus == "wifi") R.drawable.ic_network_wifi else R.drawable.ic_network_mobile
        )

        binding.btnClose.setOnClickListener { dismiss() }

        binding.tvChargingStatus.isVisible = member.isCharging
        if (member.isCharging) {
            binding.tvChargingStatus.text = "Charging"
        }

        setupGreeting(member)
    }

    private fun setupGreeting(member: MemberPresence) {
        val now = LocalTime.now()
        val hour = now.hour
        // Greeting otomatis berdasarkan waktu saat ini
        val (label, emoji, period) = when {
            hour < 11 -> Triple("Good Morning", "🌅", "MORNING")
            hour < 18 -> Triple("Good Afternoon", "☀️", "AFTERNOON")
            else -> Triple("Good Night", "🌙", "NIGHT")
        }
        val timeStr = now.format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH))

        binding.tvGreetingEmoji.text = emoji
        binding.tvGreetingPeriod.text = "$period · $timeStr"
        binding.tvGreetingTitle.text = "$label!"
        binding.btnSendGreeting.text = "Send $label $emoji"

        binding.btnSendGreeting.setOnClickListener {
            sendGreeting(member.userId, "$label! $emoji")
        }
    }

    private fun sendGreeting(targetUserId: Int, message: String) {
        if (familyId == -1) {
            Toast.makeText(requireContext(), "Couldn't determine a shared family for this member", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSendGreeting.isEnabled = false
        val notificationRepository = ServiceLocator.getNotificationRepository(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            notificationRepository.sendGreeting(familyId, targetUserId, message).fold(
                onSuccess = { response ->
                    val msg = if (response.delivered) {
                        "Greeting sent!"
                    } else {
                        "Greeting couldn't be delivered (recipient has notifications off)"
                    }
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                    dismiss()
                },
                onFailure = { exception ->
                    _binding?.btnSendGreeting?.isEnabled = true
                    Toast.makeText(
                        requireContext(),
                        exception.message ?: "Failed to send greeting",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(member: MemberPresence, familyId: Int, photoUrl: String? = null) =
            UserInfoBottomSheetFragment().apply {
                arguments = bundleOf("member" to member, "familyId" to familyId, "photoUrl" to photoUrl)
            }
    }
}