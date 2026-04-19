package com.k03z2s.nimons360.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.di.ServiceLocator
import com.k03z2s.nimons360.databinding.FragmentProfileBinding
import com.k03z2s.nimons360.utils.TokenManager
import com.k03z2s.nimons360.utils.ErrorHandler
import com.k03z2s.nimons360.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels {
        val authRepository = ServiceLocator.getAuthRepository(requireContext())
        ProfileViewModelFactory(authRepository)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tokenManager = ServiceLocator.getTokenManager(requireContext())
        val cachedName = tokenManager.getUserName()
        if (!cachedName.isNullOrBlank()) {
            val firstLetter = cachedName.firstOrNull()?.uppercaseChar() ?: "?"
            binding.tvAvatar.text = firstLetter.toString()
            binding.tvName.text = cachedName
        }

        // Defer API call to onResume to prevent blocking
        setupClickListeners()
        observeProfileState()
        observeUpdateNameState()
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch(Dispatchers.Main) {
            delay(300) // Let fragment rendering complete
            
            // Set timeout to prevent indefinite hang
            withTimeoutOrNull(8000) { // 8 second timeout
                viewModel.getProfile()
            }
        }
    }

    // Setup
    private fun setupClickListeners() {

        // Edit
        binding.ivEdit.setOnClickListener {
            showEditNameBottomSheet()
        }

        // Sign Out
        binding.btnSignOut.setOnClickListener {
            showSignOutDialog()
        }
    }

    // Observe
    private fun observeProfileState() {
        viewModel.profileState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is ProfileState.Loading -> {
                    binding.llContent.isVisible = false
                }

                is ProfileState.Success -> {
                    binding.llContent.isVisible = true

                    // Char utk avatar
                    val firstLetter = state.user.fullName.firstOrNull()?.uppercaseChar() ?: "?"
                    binding.tvAvatar.text = firstLetter.toString()

                    binding.tvName.text = state.user.fullName
                    binding.tvEmail.text = state.user.email
                }

                is ProfileState.Error -> {
                    binding.llContent.isVisible = true
                    val errorMsg = state.exception?.let { ErrorHandler.getUserFriendlyMessage(it) } 
                        ?: state.message
                    Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun observeUpdateNameState() {
        viewModel.updateNameState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is UpdateNameState.Loading -> {
                    // Placeholder
                }

                is UpdateNameState.Success -> {
                    Toast.makeText(requireContext(), "Nama berhasil diperbarui", Toast.LENGTH_SHORT).show()
                    viewModel.resetUpdateNameState()
                }

                is UpdateNameState.Error -> {
                    val errorMsg = state.exception?.let { ErrorHandler.getUserFriendlyMessage(it) } 
                        ?: state.message
                    Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
                    viewModel.resetUpdateNameState()
                }

                null -> Unit
            }
        }
    }

    // Dialog & Bottom Sheet
    private fun showEditNameBottomSheet() {
        val currentName = binding.tvName.text.toString()

        val bottomSheet = EditNameBottomSheet.newInstance(currentName) { newName ->
            viewModel.updateName(newName)
        }
        bottomSheet.show(parentFragmentManager, "EditNameBottomSheet")
    }

    private fun showSignOutDialog() {
        val dialog = SignOutDialog.newInstance {
            viewModel.logout()

            requireActivity().let {
                it as MainActivity
                it.redirectToAuth()
            }
        }
        dialog.show(parentFragmentManager, "SignOutDialog")
    }

    // Cleanup
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}