package com.k03z2s.nimons360.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.data.remote.RetrofitClient
import com.k03z2s.nimons360.data.repository.AuthRepository
import com.k03z2s.nimons360.databinding.FragmentProfileBinding
import com.k03z2s.nimons360.utils.TokenManager
import com.k03z2s.nimons360.MainActivity

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels {
        val tokenManager = TokenManager(requireContext())
        val apiService = RetrofitClient.create(requireContext())
        val repository = AuthRepository(apiService, tokenManager)
        ProfileViewModelFactory(repository)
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

        // Fetch data profile saat halaman dibuka
        viewModel.getProfile()

        setupClickListeners()
        observeProfileState()
        observeUpdateNameState()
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
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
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
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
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