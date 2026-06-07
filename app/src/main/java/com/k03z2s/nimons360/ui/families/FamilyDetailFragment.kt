package com.k03z2s.nimons360.ui.families

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.data.remote.model.FamilyDetail
import com.k03z2s.nimons360.data.remote.model.FamilyMember
import com.k03z2s.nimons360.databinding.FragmentFamilyDetailBinding
import com.k03z2s.nimons360.di.ServiceLocator

class FamilyDetailFragment : Fragment() {

    private var _binding: FragmentFamilyDetailBinding? = null
    private val binding get() = _binding!!

    // Lazy ViewModel initialization
    private val viewModel: FamilyDetailViewModel by lazy {
        val familyRepository = ServiceLocator.getFamilyRepository(requireContext())
        val notificationRepository = ServiceLocator.getNotificationRepository(requireContext())
        val factory = FamilyDetailViewModelFactory(familyRepository, notificationRepository)
        androidx.lifecycle.ViewModelProvider(this, factory).get(FamilyDetailViewModel::class.java)
    }

    private lateinit var memberAdapter: FamilyMemberAdapter
    private var currentFamilyId: Int = -1

    // Members are revealed incrementally so a 100+ member family doesn't inflate
    // every row at once (the list is nested inside a NestedScrollView).
    private var allMembers: List<FamilyMember> = emptyList()
    private var shownMemberCount = 0
    private val memberPageSize = 20

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFamilyDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()

        binding.btnToggleMembers.setOnClickListener {
            val isCurrentlyVisible = binding.rvMembersContainer.isVisible
            binding.rvMembersContainer.isVisible = !isCurrentlyVisible
            binding.btnToggleMembers.text = if (isCurrentlyVisible) "Show" else "Hide"
            // Keep the "show more" affordance in sync with the list's visibility
            binding.btnShowMoreMembers.isVisible = !isCurrentlyVisible && shownMemberCount < allMembers.size
        }

        binding.btnShowMoreMembers.setOnClickListener {
            shownMemberCount = minOf(shownMemberCount + memberPageSize, allMembers.size)
            submitVisibleMembers()
        }

        currentFamilyId = arguments?.getInt("familyId") ?: -1
        if (currentFamilyId != -1) {
            viewModel.loadFamilyDetail(currentFamilyId)
        } else {
            binding.tvError.isVisible = true
            binding.tvError.text = "Invalid Family ID"
        }
    }

    private fun setupRecyclerView() {
        memberAdapter = FamilyMemberAdapter()
        binding.rvMembers.adapter = memberAdapter
    }

    private fun submitVisibleMembers() {
        memberAdapter.submitList(allMembers.take(shownMemberCount))
        val remaining = allMembers.size - shownMemberCount
        binding.btnShowMoreMembers.isVisible = remaining > 0 && binding.rvMembersContainer.isVisible
        if (remaining > 0) {
            binding.btnShowMoreMembers.text = "Tampilkan lebih banyak ($remaining lagi)"
        }
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DetailUiState.Idle -> { }
                is DetailUiState.Loading -> {
                    binding.progressBar.isVisible = true
                    binding.tvError.isVisible = false
                }
                is DetailUiState.Success -> {
                    binding.progressBar.isVisible = false
                    binding.tvError.isVisible = false

                    val detail = state.detail

                    binding.tvFamilyName.text = detail.name
                    (requireActivity() as com.k03z2s.nimons360.MainActivity).setHeaderTitle(detail.name)
                    binding.tvMemberCount.text = "${detail.members.size} members • Created ${formatDate(detail.createdAt)}"

                    Glide.with(this)
                        .load(detail.iconUrl)
                        .placeholder(R.drawable.ic_family)
                        .error(R.drawable.ic_family)
                        .into(binding.ivFamilyIcon)

                    if (detail.isMember) {
                        binding.tvMembershipStatus.isVisible = false
                        binding.cardFamilyCode.isVisible = true
                        binding.tvFamilyCode.text = detail.familyCode ?: "N/A"

                        binding.btnCopyCode.setOnClickListener {
                            val code = detail.familyCode
                            if (!code.isNullOrEmpty()) {
                                val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Family Code", code)
                                clipboard.setPrimaryClip(clip)
                                Snackbar.make(binding.root, "Family code copied to clipboard", Snackbar.LENGTH_SHORT).show()
                            }
                        }

                        binding.layoutJoinInfo.isVisible = false
                        binding.btnJoinAction.isVisible = false
                        binding.tvJoinHint.isVisible = false
                        binding.btnLeaveAction.isVisible = true
                        binding.btnLeaveAction.setOnClickListener {
                            showLeaveConfirmationDialog()
                        }

                        // ACTIONS section — hanya untuk member
                        binding.layoutMemberActions.isVisible = true
                        binding.btnSendMessage.setOnClickListener {
                            showSendMessageBottomSheet()
                        }
                        binding.btnShareFamily.setOnClickListener {
                            shareFamilyLink(detail)
                        }
                        binding.btnShareQr.setOnClickListener {
                            ShareFamilyQrBottomSheet
                                .newInstance(detail.id, detail.familyCode ?: "", detail.name)
                                .show(childFragmentManager, "ShareFamilyQrBottomSheet")
                        }
                    } else {
                        binding.tvMembershipStatus.isVisible = true
                        binding.cardFamilyCode.isVisible = false
                        binding.layoutJoinInfo.isVisible = true
                        binding.btnJoinAction.isVisible = true
                        binding.tvJoinHint.isVisible = true
                        binding.btnJoinAction.setOnClickListener {
                            showJoinFamilyDialog()
                        }
                        binding.btnLeaveAction.isVisible = false
                        binding.layoutMemberActions.isVisible = false
                    }

                    allMembers = detail.members
                    shownMemberCount = minOf(memberPageSize, allMembers.size)
                    submitVisibleMembers()
                }
                is DetailUiState.Error -> {
                    binding.progressBar.isVisible = false
                    binding.tvError.isVisible = true
                    binding.tvError.text = state.message
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                }
            }
        }

        viewModel.actionState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is ActionState.Idle -> { }
                is ActionState.Loading -> { }
                is ActionState.JoinSuccess -> {
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_SHORT).show()
                    viewModel.resetActionState()
                    viewModel.loadFamilyDetail(currentFamilyId, forceRefresh = true)
                }
                is ActionState.LeaveSuccess -> {
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_SHORT).show()
                    viewModel.resetActionState()
                    findNavController().navigateUp()
                }
                is ActionState.SendSuccess -> {
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_SHORT).show()
                    viewModel.resetActionState()
                }
                is ActionState.Error -> {
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                        .setAction("Retry") { viewModel.loadFamilyDetail(currentFamilyId, forceRefresh = true) }
                        .show()
                    viewModel.resetActionState()
                }
            }
        }
    }

    private fun showJoinFamilyDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_join_family, null)
        
        val etFamilyCode = dialogView.findViewById<TextInputEditText>(R.id.etFamilyCode)
        val btnCancelJoin = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCancelJoin)
        val btnConfirmJoin = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnConfirmJoin)
        
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setCancelable(false)
            .create()
        
        btnCancelJoin.setOnClickListener {
            dialog.dismiss()
        }
        
        btnConfirmJoin.setOnClickListener {
            val code = etFamilyCode.text.toString().trim()
            
            when {
                code.isEmpty() -> {
                    Snackbar.make(binding.root, "Please enter the family code", Snackbar.LENGTH_SHORT).show()
                }
                code.length < 6 -> {
                    Snackbar.make(binding.root, "Code should be 6 characters (you entered ${code.length})", Snackbar.LENGTH_SHORT).show()
                }
                code.length == 6 -> {
                    viewModel.joinFamily(currentFamilyId, code)
                    dialog.dismiss()
                }
            }
        }
        
        dialog.show()
    }

    private fun showLeaveConfirmationDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_leave_family, null)
        
        val tvLeaveMessage = dialogView.findViewById<TextView>(R.id.tvLeaveMessage)
        val btnCancelLeave = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCancelLeave)
        val btnConfirmLeave = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnConfirmLeave)
        
        // Get current family name from ViewModel or binding
        val familyName = binding.tvFamilyName.text.toString()
        tvLeaveMessage.text = "Are you sure you want to leave $familyName?"
        
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setCancelable(false)
            .create()
        
        btnCancelLeave.setOnClickListener {
            dialog.dismiss()
        }
        
        btnConfirmLeave.setOnClickListener {
            viewModel.leaveFamily(currentFamilyId)
            dialog.dismiss()
        }
        
        dialog.show()
    }

    private fun showSendMessageBottomSheet() {
        SendMessageBottomSheet { message ->
            viewModel.sendMessage(currentFamilyId, message)
        }.show(childFragmentManager, "SendMessageBottomSheet")
    }

    private fun shareFamilyLink(detail: FamilyDetail) {
        val deepLink = "nimons360://family/${detail.id}?code=${detail.familyCode ?: ""}"
        val shareText = "Join my family \"${detail.name}\" on Nimons360!\n$deepLink"

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(sendIntent, "Share Family Link"))
    }

    private fun formatDate(dateStr: String): String {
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
