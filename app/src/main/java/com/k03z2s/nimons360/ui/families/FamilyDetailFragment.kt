package com.k03z2s.nimons360.ui.families

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.data.remote.RetrofitClient

class FamilyDetailFragment : Fragment() {

    private val viewModel: FamilyDetailViewModel by viewModels {
        FamilyDetailViewModelFactory(RetrofitClient.instance)
    }

    private lateinit var ivFamilyIcon: ImageView
    private lateinit var tvFamilyName: TextView
    private lateinit var tvMemberCount: TextView
    private lateinit var tvMembershipStatus: TextView
    private lateinit var layoutFamilyCode: LinearLayout
    private lateinit var tvFamilyCode: TextView
    private lateinit var btnCopyCode: ImageButton
    private lateinit var rvMembers: RecyclerView
    private lateinit var btnAction: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvError: TextView

    private lateinit var memberAdapter: FamilyMemberAdapter
    private var currentFamilyId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_family_detail, container, false)

        ivFamilyIcon = view.findViewById(R.id.ivFamilyIcon)
        tvFamilyName = view.findViewById(R.id.tvFamilyName)
        tvMemberCount = view.findViewById(R.id.tvMemberCount)
        tvMembershipStatus = view.findViewById(R.id.tvMembershipStatus)
        layoutFamilyCode = view.findViewById(R.id.layoutFamilyCode)
        tvFamilyCode = view.findViewById(R.id.tvFamilyCode)
        btnCopyCode = view.findViewById(R.id.btnCopyCode)
        rvMembers = view.findViewById(R.id.rvMembers)
        btnAction = view.findViewById(R.id.btnAction)
        progressBar = view.findViewById(R.id.progressBar)
        tvError = view.findViewById(R.id.tvError)

        setupRecyclerView()
        observeViewModel()

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentFamilyId = arguments?.getInt("familyId") ?: -1
        if (currentFamilyId != -1) {
            viewModel.loadFamilyDetail(currentFamilyId)
        } else {
            tvError.visibility = View.VISIBLE
            tvError.text = "Invalid Family ID"
        }
    }

    private fun setupRecyclerView() {
        memberAdapter = FamilyMemberAdapter()
        rvMembers.adapter = memberAdapter
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DetailUiState.Idle -> { }
                is DetailUiState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    tvError.visibility = View.GONE
                }
                is DetailUiState.Success -> {
                    progressBar.visibility = View.GONE
                    tvError.visibility = View.GONE

                    val detail = state.detail

                    // Update UI Details
                    tvFamilyName.text = detail.name
                    tvMemberCount.text = "${detail.members.size} Members"

                    Glide.with(this)
                        .load(detail.iconUrl)
                        .placeholder(R.drawable.ic_family_placeholder)
                        .error(R.drawable.ic_family_placeholder)
                        .into(ivFamilyIcon)

                    if (detail.isMember) {
                        tvMembershipStatus.text = "You are a member"
                        
                        layoutFamilyCode.visibility = View.VISIBLE
                        tvFamilyCode.text = detail.familyCode ?: "N/A"

                        btnCopyCode.setOnClickListener {
                            val code = detail.familyCode
                            if (!code.isNullOrEmpty()) {
                                val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Family Code", code)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(requireContext(), "Family code copied to clipboard", Toast.LENGTH_SHORT).show()
                            }
                        }

                        btnAction.text = "Leave Family"
                        btnAction.visibility = View.VISIBLE
                        btnAction.setOnClickListener {
                            showLeaveConfirmationDialog()
                        }
                    } else {
                        tvMembershipStatus.text = "Not a member"
                        layoutFamilyCode.visibility = View.GONE
                        
                        btnAction.text = "Join Family"
                        btnAction.visibility = View.VISIBLE
                        btnAction.setOnClickListener {
                            showJoinFamilyDialog()
                        }
                    }

                    // Update list member
                    memberAdapter.submitList(detail.members)
                }
                is DetailUiState.Error -> {
                    progressBar.visibility = View.GONE
                    tvError.visibility = View.VISIBLE
                    tvError.text = state.message
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.actionState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is ActionState.Idle -> { }
                is ActionState.Loading -> {
                    // Could show a mini loader or disable button, using a toast for now to avoid complexity
                }
                is ActionState.JoinSuccess -> {
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                    viewModel.resetActionState()
                    viewModel.loadFamilyDetail(currentFamilyId) // Refresh to show we are now a member
                }
                is ActionState.LeaveSuccess -> {
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                    viewModel.resetActionState()
                    findNavController().navigateUp() // Spec required navigating up on leave
                }
                is ActionState.Error -> {
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                    viewModel.resetActionState()
                }
            }
        }
    }

    private fun showJoinFamilyDialog() {
        val bottomSheet = JoinFamilyBottomSheet { enteredCode ->
            viewModel.joinFamily(currentFamilyId, enteredCode)
        }
        bottomSheet.show(childFragmentManager, "JoinFamilyBottomSheet")
    }

    private fun showLeaveConfirmationDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Leave Family")
            .setMessage("Are you sure you want to leave this family?")
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .setPositiveButton("Leave") { dialog, _ ->
                viewModel.leaveFamily(currentFamilyId)
                dialog.dismiss()
            }
            .show()
    }
}
