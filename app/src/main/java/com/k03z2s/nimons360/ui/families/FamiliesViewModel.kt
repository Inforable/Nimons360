package com.k03z2s.nimons360.ui.families

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.k03z2s.nimons360.data.local.dao.PinnedFamilyDao
import com.k03z2s.nimons360.data.local.entity.PinnedFamilyEntity
import com.k03z2s.nimons360.data.remote.api.ApiService
import com.k03z2s.nimons360.data.remote.model.FamilyItem
import com.k03z2s.nimons360.data.remote.model.MyFamilyItem
import com.k03z2s.nimons360.data.repository.FamilyRepository
import com.k03z2s.nimons360.domain.model.FamilyUiItem
import kotlinx.coroutines.launch

enum class FamilyFilter { ALL, MY_FAMILIES }

sealed class FamiliesUiState {
    object Loading : FamiliesUiState()
    data class Success(
        val pinned: List<FamilyUiItem>,
        val all: List<FamilyUiItem>,
        val hasMore: Boolean = false,
        val isPaginationLoading: Boolean = false,
        val currentPage: Int = 0
    ) : FamiliesUiState()
    data class Error(val message: String) : FamiliesUiState()
}

class FamiliesViewModel(
    private val familyRepository: FamilyRepository,
    private val userId: Int
) : ViewModel() {

    private val _uiState = MutableLiveData<FamiliesUiState>()
    val uiState: LiveData<FamiliesUiState> = _uiState

    private val _activeFilter = MutableLiveData(FamilyFilter.ALL)
    val activeFilter: LiveData<FamilyFilter> = _activeFilter

    private var allFamiliesCache:  List<FamilyItem>   = emptyList()
    private var myFamiliesCache:   List<MyFamilyItem> = emptyList()
    private var pinnedIdsCache:    Set<Int>           = emptySet()

    private var searchQuery: String = ""
    
    // Pagination
    private val PAGE_SIZE = 15
    private var currentAllFamiliesPage = 0
    private var displayedAllFamilies: List<FamilyUiItem> = emptyList()

    fun loadFamilies() {
        Log.d("FamiliesViewModel", "loadFamilies() called")
        viewModelScope.launch {
            _uiState.value = FamiliesUiState.Loading
            Log.d("FamiliesViewModel", "State set to Loading")
            try {
                // Get all families
                Log.d("FamiliesViewModel", "Getting all families...")
                val allResult = familyRepository.getAllFamilies()
                allResult.fold(
                    onSuccess = { families ->
                        Log.d("FamiliesViewModel", "Got ${families.size} all families")
                        allFamiliesCache = families
                    },
                    onFailure = { exception ->
                        Log.w("FamiliesViewModel", "Failed to get all families: ${exception.message}, using my families as fallback")
                        allFamiliesCache = emptyList()
                    }
                )

                // Get my families
                Log.d("FamiliesViewModel", "Getting my families...")
                val myResult = familyRepository.getMyFamilies()
                myResult.fold(
                    onSuccess = { families ->
                        Log.d("FamiliesViewModel", "Got ${families.size} my families")
                        myFamiliesCache = families
                    },
                    onFailure = { exception ->
                        Log.w("FamiliesViewModel", "Failed to get my families: ${exception.message}")
                        myFamiliesCache = emptyList()
                    }
                )

                // Get pinned IDs from database 
                Log.d("FamiliesViewModel", "Getting pinned IDs...")
                val pinnedResult = familyRepository.getPinnedFamilyIds(userId)
                pinnedResult.fold(
                    onSuccess = { pinnedIds ->
                        Log.d("FamiliesViewModel", "Got ${pinnedIds.size} pinned families")
                        pinnedIdsCache = pinnedIds
                    },
                    onFailure = { exception ->
                        Log.w("FamiliesViewModel", "Failed to get pinned IDs: ${exception.message}")
                        pinnedIdsCache = emptySet()
                    }
                )

                Log.d("FamiliesViewModel", "Calling applyFilterAndSearch...")
                applyFilterAndSearch()
                Log.d("FamiliesViewModel", "loadFamilies() COMPLETED")

            } catch (e: Exception) {
                Log.e("FamiliesViewModel", "loadFamilies error", e)
                _uiState.value = FamiliesUiState.Error("Terjadi kesalahan: ${e.message}")
            }
        }
    }

    fun setFilter(filter: FamilyFilter) {
        _activeFilter.value = filter
        currentAllFamiliesPage = 0
        displayedAllFamilies = emptyList()
        applyFilterAndSearch()
    }

    fun setSearchQuery(query: String) {
        searchQuery = query.trim()
        currentAllFamiliesPage = 0
        displayedAllFamilies = emptyList()
        applyFilterAndSearch()
    }

    fun loadMoreFamilies() {
        applyFilterAndSearch(loadMore = true)
    }

    fun togglePin(family: FamilyUiItem) {
        viewModelScope.launch {
            try {
                if (family.isPinned) {
                    // Sudah di-pin -> unpin
                    familyRepository.unpinFamily(family.id, userId).fold(
                        onSuccess = {
                            pinnedIdsCache = pinnedIdsCache - family.id
                            applyFilterAndSearch()
                        },
                        onFailure = { exception ->
                            _uiState.value = FamiliesUiState.Error(
                                exception.message ?: "Gagal unpin family"
                            )
                        }
                    )
                } else {
                    // Belum di-pin -> pin
                    familyRepository.pinFamily(
                        familyId = family.id,
                        userId = userId,
                        familyName = family.name,
                        iconUrl = family.iconUrl
                    ).fold(
                        onSuccess = {
                            pinnedIdsCache = pinnedIdsCache + family.id
                            applyFilterAndSearch()
                        },
                        onFailure = { exception ->
                            _uiState.value = FamiliesUiState.Error(
                                exception.message ?: "Gagal pin family"
                            )
                        }
                    )
                }
            } catch (e: Exception) {
                Log.e("FamiliesViewModel", "togglePin error", e)
                _uiState.value = FamiliesUiState.Error("Gagal mengubah pin")
            }
        }
    }

    private fun applyFilterAndSearch(loadMore: Boolean = false) {
        val sourceList: List<FamilyUiItem> = when (_activeFilter.value) {
            FamilyFilter.MY_FAMILIES -> {
                myFamiliesCache.map { item ->
                    FamilyUiItem(
                        id          = item.id,
                        name        = item.name,
                        iconUrl     = item.iconUrl,
                        isPinned    = item.id in pinnedIdsCache,
                        isMyFamily  = true,
                        memberCount = item.members.size
                    )
                }
            }
            else -> {
                allFamiliesCache.map { item ->
                    FamilyUiItem(
                        id         = item.id,
                        name       = item.name,
                        iconUrl    = item.iconUrl,
                        isPinned   = item.id in pinnedIdsCache,
                        isMyFamily = item.id in myFamiliesCache.map { it.id }.toSet()
                    )
                }
            }
        }

        val filtered = if (searchQuery.isEmpty()) {
            sourceList
        } else {
            sourceList.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }

        val pinned = filtered.filter { it.isPinned }
        val nonPinned = filtered.filter { !it.isPinned }

        // Apply pagination
        if (!loadMore) {
            currentAllFamiliesPage = 0
            displayedAllFamilies = emptyList()
        }
        
        val startIndex = currentAllFamiliesPage * PAGE_SIZE
        val endIndex = (currentAllFamiliesPage + 1) * PAGE_SIZE
        
        if (startIndex < nonPinned.size) {
            val pageItems = nonPinned.subList(startIndex, minOf(endIndex, nonPinned.size))
            displayedAllFamilies = if (loadMore) displayedAllFamilies + pageItems else pageItems
            currentAllFamiliesPage++
        }
        
        val hasMore = (currentAllFamiliesPage * PAGE_SIZE) < nonPinned.size

        _uiState.value = FamiliesUiState.Success(
            pinned = pinned,
            all = displayedAllFamilies,
            hasMore = hasMore,
            isPaginationLoading = false,
            currentPage = currentAllFamiliesPage
        )
    }
}