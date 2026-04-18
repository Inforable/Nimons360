package com.k03z2s.nimons360.ui.home

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.databinding.FragmentHomeBinding
import com.k03z2s.nimons360.domain.model.FamilyUiItem
import com.k03z2s.nimons360.ui.families.FamiliesAdapter
import com.k03z2s.nimons360.di.ServiceLocator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels {
        val familyRepository = ServiceLocator.getFamilyRepository(requireContext())
        HomeViewModelFactory(familyRepository)
    }

    private lateinit var myFamiliesAdapter: FamiliesAdapter
    private lateinit var discoverFamiliesAdapter: FamiliesAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d("HomeFragment", "onViewCreated()")
        setupRecyclerViews()
        observeViewModel()        // Defer data loading to onResume to prevent freeze on fragment transition
    }

    override fun onResume() {
        super.onResume()
        Log.d("HomeFragment", "onResume() - deferring data load with 300ms delay")
        // Load data after fragment is visible dengan delay yang cukup untuk smooth transition
        GlobalScope.launch(Dispatchers.Main) {
            delay(300) // 300ms delay agar UI punya waktu untuk fully render fragment
            Log.d("HomeFragment", "onResume() - calling fetchData() now")
            viewModel.fetchData()
        }
    }

    private fun setupRecyclerViews() {
        myFamiliesAdapter = FamiliesAdapter(
            onItemClick = { family -> navigateToFamilyDetail(family.id) },
            onPinClick = { /* No pinning in Home screen */ }
        )
        binding.rvMyFamilies.adapter = myFamiliesAdapter

        discoverFamiliesAdapter = FamiliesAdapter(
            onItemClick = { family -> navigateToFamilyDetail(family.id) },
            onPinClick = { /* No pinning in Discover screen */ }
        )
        binding.rvDiscoverFamilies.adapter = discoverFamiliesAdapter
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is HomeUiState.Idle -> {
                    // Do nothing
                }
                is HomeUiState.Loading -> {
                    binding.progressBar.isVisible = true
                    binding.tvError.isVisible = false
                }
                is HomeUiState.Success -> {
                    binding.progressBar.isVisible = false
                    binding.tvError.isVisible = false

                    // Map domain models for My Families
                    val myFamiliesList = state.myFamilies.data.map {
                        FamilyUiItem(id = it.id, name = it.name, isPinned = false, iconUrl = it.iconUrl ?: "")
                    }
                    myFamiliesAdapter.submitList(myFamiliesList)
                    binding.tvEmptyMyFamilies.isVisible = myFamiliesList.isEmpty()

                    // Map domain models for Discover Families
                    val discoverList = state.discoverFamilies.data.map {
                        FamilyUiItem(id = it.id, name = it.name, isPinned = false, iconUrl = it.iconUrl ?: "")
                    }
                    discoverFamiliesAdapter.submitList(discoverList)
                    binding.tvEmptyDiscoverFamilies.isVisible = discoverList.isEmpty()
                }
                is HomeUiState.Error -> {
                    binding.progressBar.isVisible = false
                    binding.tvError.isVisible = true
                    binding.tvError.text = state.message
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                        .setAction("Retry") { viewModel.fetchData() }
                        .show()
                }
            }
        }
    }

    private fun navigateToFamilyDetail(familyId: Int) {
        val bundle = Bundle().apply { putInt("familyId", familyId) }
        findNavController().navigate(R.id.action_homeFragment_to_familyDetailFragment, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}