package com.k03z2s.nimons360.ui.map

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.os.bundleOf
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.domain.model.MemberPresence

class UserInfoBottomSheetFragment : BottomSheetDialogFragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.bottom_sheet_user_info, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val member = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable("member", MemberPresence::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable("member")
        } ?: return

        view.findViewById<TextView>(R.id.tvAvatarLarge).text =
            member.fullName.first().uppercaseChar().toString()

        view.findViewById<TextView>(R.id.tvMemberName).text = member.fullName
        view.findViewById<TextView>(R.id.tvMemberEmail).text = member.email
        view.findViewById<TextView>(R.id.tvBatteryValue).text = "${member.batteryLevel}%"
        view.findViewById<TextView>(R.id.tvLocationValue).text =
            "%.3f, %.3f".format(member.latitude, member.longitude)

        view.findViewById<TextView>(R.id.tvNetworkValue).text =
            if (member.internetStatus == "wifi") "Wi-Fi" else "4G LTE"

        view.findViewById<Button>(R.id.btnClose).setOnClickListener { dismiss() }
        val tvCharging = view.findViewById<TextView>(R.id.tvChargingStatus)
        if (member.isCharging){
            tvCharging.visibility = View.VISIBLE
            tvCharging.text = "Charging"
        } else {
            tvCharging.visibility = View.GONE
        }
    }

    companion object {
        fun newInstance(member: MemberPresence) = UserInfoBottomSheetFragment().apply {
            arguments = bundleOf("member" to member)
        }
    }
}