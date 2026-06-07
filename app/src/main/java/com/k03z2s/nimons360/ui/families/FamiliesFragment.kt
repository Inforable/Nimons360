package com.k03z2s.nimons360.ui.families

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.data.remote.RetrofitClient
import com.k03z2s.nimons360.databinding.FragmentFamiliesBinding
import com.k03z2s.nimons360.domain.model.FamilyUiItem
import com.k03z2s.nimons360.utils.TokenManager

class FamiliesFragment : Fragment(R.layout.fragment_families) {

    private var _binding: FragmentFamiliesBinding? = null
    private val binding get() = _binding!!

    private val tokenManager: com.k03z2s.nimons360.utils.TokenManager by lazy {
        com.k03z2s.nimons360.di.ServiceLocator.getTokenManager(requireContext())
    }

    // Lazy ViewModel initialization
    private val viewModel: FamiliesViewModel by lazy {
        val familyRepository = com.k03z2s.nimons360.di.ServiceLocator.getFamilyRepository(requireContext())
        val userId = tokenManager.getUserId()
        Log.d("FamiliesFragment", "ViewModel initialized with userId=$userId")
        if (userId == 0) {
            Log.e("FamiliesFragment", "ERROR: userId is 0 or invalid!")
        }
        val factory = FamiliesViewModelFactory(familyRepository, userId)
        androidx.lifecycle.ViewModelProvider(this, factory).get(FamiliesViewModel::class.java)
    }

    private lateinit var pinnedAdapter: FamiliesAdapter
    private lateinit var allFamiliesAdapter: FamiliesAdapter
    
    private var searchTextWatcher: TextWatcher? = null
    private var nestedScrollListener: androidx.core.widget.NestedScrollView.OnScrollChangeListener? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentFamiliesBinding.bind(view)

        Log.d("FamiliesFragment", "onViewCreated()")

        // Lightweight setup
        setupRecyclerViews()
        observeViewModel()

        binding.fabCreateFamily.setOnClickListener {
            findNavController().navigate(R.id.action_familiesFragment_to_createFamilyFragment)
        }
    }

    override fun onResume() {
        super.onResume()
        Log.d("FamiliesFragment", "Loading families data from onResume()")
        setupTabFilter()
        setupSearchBar()
        setupInfiniteScroll()
        viewModel.loadFamilies()
    }

    override fun onPause() {
        super.onPause()
        cleanupListeners()
    }

    private fun setupRecyclerViews() {
        pinnedAdapter = FamiliesAdapter(
            onItemClick = { family -> navigateToDetail(family.id) },
            onPinClick  = { family -> viewModel.togglePin(family) }
        )

        allFamiliesAdapter = FamiliesAdapter(
            onItemClick = { family -> navigateToDetail(family.id) },
            onPinClick  = { family -> viewModel.togglePin(family) }
        )

        binding.rvPinned.apply {
            adapter = pinnedAdapter
            layoutManager = LinearLayoutManager(requireContext())
            isNestedScrollingEnabled = false
            addItemDecoration(DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL))
        }

        binding.rvAllFamilies.apply {
            adapter = allFamiliesAdapter
            layoutManager = LinearLayoutManager(requireContext())
            // The RecyclerView lives inside a NestedScrollView, so it never scrolls itself.
            // Infinite scroll is driven by the NestedScrollView's scroll (see setupInfiniteScroll).
            isNestedScrollingEnabled = false
            addItemDecoration(DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL))
        }
    }

    private fun setupInfiniteScroll() {
        // Load-more must listen on the NestedScrollView (the actual scrolling container),
        // not on rvAllFamilies whose own scroll events never fire while nested.
        nestedScrollListener = androidx.core.widget.NestedScrollView.OnScrollChangeListener { v, _, scrollY, _, _ ->
            val nsv = v as androidx.core.widget.NestedScrollView
            val child = nsv.getChildAt(0) ?: return@OnScrollChangeListener
            val distanceToBottom = child.bottom - (nsv.height + scrollY)
            // Within ~2 item-heights of the bottom -> fetch the next page
            if (distanceToBottom <= 300) {
                val currentState = viewModel.uiState.value
                if (currentState is FamiliesUiState.Success && currentState.hasMore) {
                    viewModel.loadMoreFamilies()
                }
            }
        }
        binding.layoutContent.setOnScrollChangeListener(nestedScrollListener)
    }

    private fun setupTabFilter() {
        binding.btnFilterAll.setOnClickListener {
            viewModel.setFilter(FamilyFilter.ALL)
        }
        binding.btnFilterMyFamilies.setOnClickListener {
            viewModel.setFilter(FamilyFilter.MY_FAMILIES)
        }
    }

    private fun updateTabAppearance(activeFilter: FamilyFilter) {
        val isAll = activeFilter == FamilyFilter.ALL
        binding.btnFilterAll.isSelected = isAll
        binding.btnFilterMyFamilies.isSelected = !isAll

        val blueColor   = requireContext().getColor(R.color.primary_blue)
        val inactiveColor = requireContext().getColor(R.color.tab_inactive_bg)
        val whiteColor  = requireContext().getColor(R.color.white)
        val textPrimary = requireContext().getColor(R.color.text_primary)

        binding.btnFilterAll.backgroundTintList =
            android.content.res.ColorStateList.valueOf(if (isAll) blueColor else inactiveColor)
        binding.btnFilterAll.setTextColor(if (isAll) whiteColor else textPrimary)

        binding.btnFilterMyFamilies.backgroundTintList =
            android.content.res.ColorStateList.valueOf(if (!isAll) blueColor else inactiveColor)
        binding.btnFilterMyFamilies.setTextColor(if (!isAll) whiteColor else textPrimary)
    }


    private fun setupSearchBar() {
        searchTextWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setSearchQuery(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        binding.etSearchFamilies.addTextChangedListener(searchTextWatcher!!)
    }

    private fun cleanupListeners() {
        searchTextWatcher?.let { binding.etSearchFamilies.removeTextChangedListener(it) }

        if (nestedScrollListener != null) {
            binding.layoutContent.setOnScrollChangeListener(null as androidx.core.widget.NestedScrollView.OnScrollChangeListener?)
        }

        Log.d("FamiliesFragment", "Listeners cleaned up")
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is FamiliesUiState.Loading -> {
                    binding.progressBar.isVisible = true
                    binding.layoutContent.isVisible = false
                }
                is FamiliesUiState.Success -> {
                    binding.progressBar.isVisible = false
                    binding.layoutContent.isVisible = true
                    renderFamilies(state.pinned, state.all)
                    renderPaginationState(state)
                }
                is FamiliesUiState.Error -> {
                    binding.progressBar.isVisible = false
                    binding.layoutContent.isVisible = true
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
        viewModel.activeFilter.observe(viewLifecycleOwner) { filter ->
            updateTabAppearance(filter)
        }
    }

    private fun renderFamilies(pinned: List<FamilyUiItem>, all: List<FamilyUiItem>) {
        val hasPinned = pinned.isNotEmpty()
        binding.tvLabelPinned.isVisible = hasPinned
        binding.cardPinned.isVisible    = hasPinned
        pinnedAdapter.submitList(pinned)
        val hasAll = all.isNotEmpty()
        binding.tvLabelAllFamilies.isVisible = hasAll
        binding.cardAll.isVisible            = hasAll
        allFamiliesAdapter.submitList(all)
        binding.tvEmptyState.isVisible = !hasPinned && !hasAll
    }

    private fun renderPaginationState(state: FamiliesUiState.Success) {
        // Show pagination info if there are more items to load
        binding.paginationInfo.isVisible = state.hasMore
        if (state.hasMore) {
            binding.tvPageInfo.text = "Page ${state.currentPage} of ${(state.all.size / 15) + 1}"
        }
        
        // Show loading indicator for pagination
        binding.paginationLoading.isVisible = state.isPaginationLoading
    }

    private fun navigateToDetail(familyId: Int) {
        val action = FamiliesFragmentDirections.actionFamiliesFragmentToFamilyDetailFragment(familyId)
        findNavController().navigate(action)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}