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
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.databinding.FragmentHomeBinding
import com.k03z2s.nimons360.domain.model.FamilyUiItem
import com.k03z2s.nimons360.ui.families.FamiliesAdapter
import com.k03z2s.nimons360.di.ServiceLocator

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // Lazy ViewModel initialization
    private val viewModel: HomeViewModel by lazy {
        val familyRepository = ServiceLocator.getFamilyRepository(requireContext())
        val factory = HomeViewModelFactory(familyRepository)
        androidx.lifecycle.ViewModelProvider(this, factory).get(HomeViewModel::class.java)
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
        try {
            setupRecyclerViews()
            setupSwipeRefresh()
            setupFAB()
            observeViewModel()
        } catch (e: Exception) {
            Log.e("HomeFragment", "Crash in onViewCreated", e)
            Snackbar.make(binding.root, "Error: ${e.message}", Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onResume() {
        super.onResume()
        Log.d("HomeFragment", "onResume()")
        try {
            viewModel.fetchData()
        } catch (e: Exception) {
            Log.e("HomeFragment", "Crash in fetchData", e)
            Snackbar.make(binding.root, "Error loading data: ${e.message}", Snackbar.LENGTH_LONG).show()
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

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(R.color.primaryColor)
        binding.swipeRefresh.setOnRefreshListener {
            // Overscroll/pull-to-refresh renews the discover families (and my families)
            viewModel.fetchData()
        }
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
                    binding.swipeRefresh.isRefreshing = false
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
                    binding.swipeRefresh.isRefreshing = false
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                        .setAction("Retry") { viewModel.fetchData() }
                        .show()
                }
            }
        }
    }

    private fun joinFamily(family: FamilyUiItem) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_join_family, null)
        
        val etFamilyCode = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etFamilyCode)
        val btnCancelJoin = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCancelJoin)
        val btnConfirmJoin = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnConfirmJoin)
        
        val dialog = com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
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
                    viewModel.joinFamily(family.id, code)
                    dialog.dismiss()
                }
            }
        }
        
        dialog.show()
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