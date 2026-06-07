package com.k03z2s.nimons360.ui.families

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.databinding.FragmentCreateFamilyBinding
import com.k03z2s.nimons360.di.ServiceLocator

class CreateFamilyFragment : Fragment() {

    private var _binding: FragmentCreateFamilyBinding? = null
    private val binding get() = _binding!!

    // Lazy ViewModel initialization
    private val viewModel: CreateFamilyViewModel by lazy {
        val familyRepository = ServiceLocator.getFamilyRepository(requireContext())
        val factory = CreateFamilyViewModelFactory(familyRepository)
        androidx.lifecycle.ViewModelProvider(this, factory).get(CreateFamilyViewModel::class.java)
    }

    private var selectedIconUrl: String? = null

    private val iconAssets = listOf(
        "family_icon_1.png",
        "family_icon_2.png",
        "family_icon_3.png",
        "family_icon_4.png",
        "family_icon_5.png",
        "family_icon_6.png",
        "family_icon_7.png",
        "family_icon_8.png"
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateFamilyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        val adapter = FamilyIconAdapter(requireContext(), iconAssets) { selectedIcon ->
            selectedIconUrl = selectedIcon
            // Update avatar display dengan selected icon
            Glide.with(this)
                .load(selectedIcon)
                .centerInside()
                .into(binding.ivFamilyAvatar)
        }
        binding.rvFamilyIcons.layoutManager = GridLayoutManager(requireContext(), 4)
        binding.rvFamilyIcons.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnCreateFamily.setOnClickListener {
            val familyName = binding.etFamilyName.text.toString().trim()
            if (familyName.isEmpty()) {
                binding.etFamilyName.error = "Family name is required"
                return@setOnClickListener
            }
            if (familyName.contains("<") || familyName.contains(">")) {
                binding.etFamilyName.error = "Invalid characters detected"
                return@setOnClickListener
            }
            if (selectedIconUrl == null) {
                Snackbar.make(binding.root, "Please select an icon", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.createFamily(familyName, selectedIconUrl!!)
        }

        binding.btnCancel.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is CreateFamilyUiState.Idle -> {
                    binding.progressBar.isVisible = false
                    binding.btnCreateFamily.isEnabled = true
                    binding.btnCancel.isEnabled = true
                }
                is CreateFamilyUiState.Loading -> {
                    binding.progressBar.isVisible = true
                    binding.btnCreateFamily.isEnabled = false
                    binding.btnCancel.isEnabled = false
                }
                is CreateFamilyUiState.Success -> {
                    binding.progressBar.isVisible = false
                    Snackbar.make(binding.root, "Family Created Successfully!", Snackbar.LENGTH_SHORT).show()
                    viewModel.resetState()

                    val bundle = Bundle().apply { putInt("familyId", state.familyId) }
                    findNavController().navigate(R.id.action_createFamilyFragment_to_familyDetailFragment, bundle)
                }
                is CreateFamilyUiState.Error -> {
                    binding.progressBar.isVisible = false
                    binding.btnCreateFamily.isEnabled = true
                    binding.btnCancel.isEnabled = true
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                        .setAction("Retry") {
                            val name = binding.etFamilyName.text.toString().trim()
                            if (name.isNotEmpty() && selectedIconUrl != null) {
                                viewModel.createFamily(name, selectedIconUrl!!)
                            }
                        }
                        .show()
                    viewModel.resetState()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
