package com.k03z2s.nimons360.ui.map

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.k03z2s.nimons360.databinding.BottomSheetUserInfoBinding
import com.k03z2s.nimons360.domain.model.MemberPresence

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

        binding.tvAvatarLarge.text = member.fullName.first().uppercaseChar().toString()
        binding.tvMemberName.text = member.fullName
        binding.tvMemberEmail.text = member.email
        binding.tvBatteryValue.text = "${member.batteryLevel}%"
        binding.tvLocationValue.text = "%.3f, %.3f".format(member.latitude, member.longitude)
        binding.tvNetworkValue.text = if (member.internetStatus == "wifi") "Wi-Fi" else "4G LTE"

        binding.btnClose.setOnClickListener { dismiss() }

        binding.tvChargingStatus.isVisible = member.isCharging
        if (member.isCharging) {
            binding.tvChargingStatus.text = "Charging"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(member: MemberPresence, familyId: Int) = UserInfoBottomSheetFragment().apply {
            arguments = bundleOf("member" to member, "familyId" to familyId)
        }
    }
}