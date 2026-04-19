package com.k03z2s.nimons360.ui.home

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.databinding.FragmentHomeBinding
import com.k03z2s.nimons360.domain.model.FamilyUiItem
import com.k03z2s.nimons360.ui.families.FamiliesAdapter
import com.k03z2s.nimons360.di.ServiceLocator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels {
        val familyRepository = ServiceLocator.getFamilyRepository(requireContext())
        HomeViewModelFactory(familyRepository)
    }

    private lateinit var myFamiliesAdapter: MyFamiliesAdapter
    private lateinit var discoverFamiliesAdapter: DiscoverFamiliesAdapter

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
        setupFAB()
        observeViewModel()        // Defer data loading to onResume to prevent freeze on fragment transition
    }

    override fun onResume() {
        super.onResume()
        Log.d("HomeFragment", "onResume() - deferring data load with 300ms delay")
        // Load data after fragment is visible dengan delay yang cukup untuk smooth transition
        lifecycleScope.launch(Dispatchers.Main) {
            delay(300) // 300ms delay agar UI punya waktu untuk fully render fragment
            Log.d("HomeFragment", "onResume() - calling fetchData() now")
            viewModel.fetchData()
        }
    }

    private fun setupRecyclerViews() {
        myFamiliesAdapter = MyFamiliesAdapter(
            onItemClick = { family -> navigateToFamilyDetail(family.id) }
        )
        binding.rvMyFamilies.layoutManager = LinearLayoutManager(
            requireContext(),
            LinearLayoutManager.HORIZONTAL,
            false
        )
        binding.rvMyFamilies.adapter = myFamiliesAdapter

        discoverFamiliesAdapter = DiscoverFamiliesAdapter(
            onItemClick = { family -> navigateToFamilyDetail(family.id) },
            onJoinClick = { family -> joinFamily(family) }
        )
        binding.rvDiscoverFamilies.layoutManager = LinearLayoutManager(
            requireContext(),
            LinearLayoutManager.VERTICAL,
            false
        )
        binding.rvDiscoverFamilies.adapter = discoverFamiliesAdapter
    }

    private fun setupFAB() {
        binding.fabAddFamily.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_createFamilyFragment)
        }
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is HomeUiState.Idle -> {
                    // Do nothing
                }
                is HomeUiState.Loading -> {
                }
                is HomeUiState.Success -> {
                    // Map domain models for My Families
                    val myFamiliesList = state.myFamilies.data.map {
                        FamilyUiItem(
                            id = it.id,
                            name = it.name,
                            isPinned = false,
                            iconUrl = it.iconUrl ?: "",
                            memberCount = it.members.size,
                            memberNames = it.members.map { member -> member.fullName }
                        )
                    }
                    myFamiliesAdapter.submitList(myFamiliesList)

                    // Map domain models for Discover Families
                    val discoverList = state.discoverFamilies.data.map {
                        FamilyUiItem(
                            id = it.id,
                            name = it.name,
                            isPinned = false,
                            iconUrl = it.iconUrl ?: "",
                            memberCount = it.members.size,
                            memberNames = it.members.map { member -> member.fullName }
                        )
                    }
                    discoverFamiliesAdapter.submitList(discoverList)
                }
                is HomeUiState.Error -> {
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                        .setAction("Retry") { viewModel.fetchData() }
                        .show()
                }
            }
        }
    }

    private fun joinFamily(family: FamilyUiItem) {
        // Show dialog to input join code
        val editText = android.widget.EditText(requireContext()).apply {
            hint = "Enter join code"
            inputType = android.text.InputType.TYPE_CLASS_TEXT
        }
        
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Join ${family.name}")
            .setMessage("Enter the code to join this family")
            .setView(editText)
            .setPositiveButton("Join") { dialog, _ ->
                val code = editText.text.toString().trim()
                if (code.isNotEmpty()) {
                    viewModel.joinFamily(family.id, code)
                } else {
                    Snackbar.make(binding.root, "Please enter a code", Snackbar.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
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