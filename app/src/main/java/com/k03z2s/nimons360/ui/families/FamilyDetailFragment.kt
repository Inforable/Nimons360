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
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.di.ServiceLocator

class FamilyDetailFragment : Fragment() {

    private val viewModel: FamilyDetailViewModel by viewModels {
        val familyRepository = ServiceLocator.getFamilyRepository(requireContext())
        FamilyDetailViewModelFactory(familyRepository)
    }

    private lateinit var ivFamilyIcon: ImageView
    private lateinit var tvFamilyName: TextView
    private lateinit var tvMemberCount: TextView
    private lateinit var tvMembershipStatus: TextView
    private lateinit var toolbar: Toolbar
    private lateinit var cardFamilyCode: View
    private lateinit var tvFamilyCode: TextView
    private lateinit var btnCopyCode: ImageButton
    private lateinit var layoutJoinInfo: View
    private lateinit var rvMembers: RecyclerView
    private lateinit var btnJoinAction: Button
    private lateinit var tvJoinHint: TextView
    private lateinit var btnLeaveAction: TextView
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
        toolbar = view.findViewById(R.id.toolbar)
        tvMemberCount = view.findViewById(R.id.tvMemberCount)
        tvMembershipStatus = view.findViewById(R.id.tvMembershipStatus)
        cardFamilyCode = view.findViewById(R.id.cardFamilyCode)
        tvFamilyCode = view.findViewById(R.id.tvFamilyCode)
        btnCopyCode = view.findViewById(R.id.btnCopyCode)
        layoutJoinInfo = view.findViewById(R.id.layoutJoinInfo)
        rvMembers = view.findViewById(R.id.rvMembers)
        btnJoinAction = view.findViewById(R.id.btnJoinAction)
        tvJoinHint = view.findViewById(R.id.tvJoinHint)
        btnLeaveAction = view.findViewById(R.id.btnLeaveAction)
        progressBar = view.findViewById(R.id.progressBar)
        tvError = view.findViewById(R.id.tvError)

        setupRecyclerView()
        observeViewModel()

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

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
                    toolbar.title = detail.name
                    tvMemberCount.text = "${detail.members.size} members • Created ${formatDate(detail.createdAt)}"

                    Glide.with(this)
                        .load(detail.iconUrl)
                        .placeholder(R.drawable.ic_family_placeholder)
                        .error(R.drawable.ic_family_placeholder)
                        .into(ivFamilyIcon)

                    if (detail.isMember) {
                        tvMembershipStatus.visibility = View.GONE
                        
                        cardFamilyCode.visibility = View.VISIBLE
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

                        layoutJoinInfo.visibility = View.GONE
                        btnJoinAction.visibility = View.GONE
                        tvJoinHint.visibility = View.GONE
                        
                        btnLeaveAction.visibility = View.VISIBLE
                        btnLeaveAction.setOnClickListener {
                            showLeaveConfirmationDialog()
                        }
                    } else {
                        tvMembershipStatus.visibility = View.VISIBLE
                        cardFamilyCode.visibility = View.GONE
                        
                        layoutJoinInfo.visibility = View.VISIBLE
                        btnJoinAction.visibility = View.VISIBLE
                        tvJoinHint.visibility = View.VISIBLE
                        
                        btnJoinAction.setOnClickListener {
                            showJoinFamilyDialog()
                        }
                        
                        btnLeaveAction.visibility = View.GONE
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

    private fun formatDate(dateStr: String): String {
        // Mock formatter: if API returns ISO date like "2024-03-12T10:00:00Z"
        // This is a naive substring approach for the sake of example without depending on java.time
        return try {
            val parts = dateStr.split("-")
            if (parts.size >= 2) {
                val months = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
                val monthIndex = parts[1].toIntOrNull()?.minus(1) ?: 0
                val year = parts[0]
                if (monthIndex in 0..11) "${months[monthIndex]} $year" else dateStr
            } else dateStr
        } catch (e: Exception) {
            dateStr
        }
    }
}
