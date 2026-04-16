package com.k03z2s.nimons360.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.data.remote.RetrofitClient
import com.k03z2s.nimons360.domain.model.FamilyUiItem
import com.k03z2s.nimons360.ui.families.FamiliesAdapter

class HomeFragment : Fragment() {

    private val viewModel: HomeViewModel by viewModels {
        HomeViewModelFactory(RetrofitClient.instance)
    }

    private lateinit var rvMyFamilies: RecyclerView
    private lateinit var rvDiscoverFamilies: RecyclerView
    private lateinit var tvEmptyMyFamilies: TextView
    private lateinit var tvEmptyDiscoverFamilies: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvError: TextView

    private lateinit var myFamiliesAdapter: FamiliesAdapter
    private lateinit var discoverFamiliesAdapter: FamiliesAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)
        
        rvMyFamilies = view.findViewById(R.id.rvMyFamilies)
        rvDiscoverFamilies = view.findViewById(R.id.rvDiscoverFamilies)
        tvEmptyMyFamilies = view.findViewById(R.id.tvEmptyMyFamilies)
        tvEmptyDiscoverFamilies = view.findViewById(R.id.tvEmptyDiscoverFamilies)
        progressBar = view.findViewById(R.id.progressBar)
        tvError = view.findViewById(R.id.tvError)

        setupRecyclerViews()
        observeViewModel()

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.fetchData()
    }

    private fun setupRecyclerViews() {
        myFamiliesAdapter = FamiliesAdapter(
            onItemClick = { family -> navigateToFamilyDetail(family.id) },
            onPinClick = { /* No pinning in Home screen */ }
        )
        rvMyFamilies.adapter = myFamiliesAdapter

        discoverFamiliesAdapter = FamiliesAdapter(
            onItemClick = { family -> navigateToFamilyDetail(family.id) },
            onPinClick = { /* No pinning in Discover screen */ }
        )
        rvDiscoverFamilies.adapter = discoverFamiliesAdapter
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is HomeUiState.Idle -> {
                    // Do nothing
                }
                is HomeUiState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    tvError.visibility = View.GONE
                }
                is HomeUiState.Success -> {
                    progressBar.visibility = View.GONE
                    tvError.visibility = View.GONE

                    // Map domain models for My Families
                    val myFamiliesList = state.myFamilies.data.map {
                        FamilyUiItem(id = it.id, name = it.name, isPinned = false, iconUrl = it.iconUrl ?: "")
                    }
                    myFamiliesAdapter.submitList(myFamiliesList)
                    tvEmptyMyFamilies.visibility = if (myFamiliesList.isEmpty()) View.VISIBLE else View.GONE

                    // Map domain models for Discover Families
                    val discoverList = state.discoverFamilies.data.map {
                        FamilyUiItem(id = it.id, name = it.name, isPinned = false, iconUrl = it.iconUrl ?: "")
                    }
                    discoverFamiliesAdapter.submitList(discoverList)
                    tvEmptyDiscoverFamilies.visibility = if (discoverList.isEmpty()) View.VISIBLE else View.GONE
                }
                is HomeUiState.Error -> {
                    progressBar.visibility = View.GONE
                    tvError.visibility = View.VISIBLE
                    tvError.text = state.message
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun navigateToFamilyDetail(familyId: Int) {
        // Find NavController and perform navigation
        // findNavController().navigate(R.id.action_navigation_home_to_familyDetailFragment, bundle)
        // Note: Route to be implemented in Priority B.
        Toast.makeText(requireContext(), "Clicked Family: $familyId", Toast.LENGTH_SHORT).show()
    }
}