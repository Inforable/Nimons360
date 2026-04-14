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
import com.k03z2s.nimons360.domain.model.FamilyUiItem
import kotlinx.coroutines.launch

enum class FamilyFilter { ALL, MY_FAMILIES }

sealed class FamiliesUiState {
    object Loading : FamiliesUiState()
    data class Success(
        val pinned: List<FamilyUiItem>,
        val all: List<FamilyUiItem>
    ) : FamiliesUiState()
    data class Error(val message: String) : FamiliesUiState()
}

class FamiliesViewModel(
    private val apiService: ApiService,
    private val pinnedDao: PinnedFamilyDao,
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

    fun loadFamilies() {
        viewModelScope.launch {
            _uiState.value = FamiliesUiState.Loading
            try {
                pinnedIdsCache = pinnedDao.getPinnedIds(userId).toSet()

                val allResponse = apiService.getAllFamilies()
                if (allResponse.isSuccessful) {
                    allFamiliesCache = allResponse.body()?.data ?: emptyList()
                } else {
                    _uiState.value = FamiliesUiState.Error("Gagal memuat daftar family")
                    return@launch
                }

                val myResponse = apiService.getMyFamilies()
                if (myResponse.isSuccessful) {
                    myFamiliesCache = myResponse.body()?.data ?: emptyList()
                }

                applyFilterAndSearch()

            } catch (e: Exception) {
                Log.e("FamiliesViewModel", "loadFamilies error", e)
                _uiState.value = FamiliesUiState.Error("Terjadi kesalahan: ${e.message}")
            }
        }
    }

    fun setFilter(filter: FamilyFilter) {
        _activeFilter.value = filter
        applyFilterAndSearch()
    }

    fun setSearchQuery(query: String) {
        searchQuery = query.trim()
        applyFilterAndSearch()
    }

    fun togglePin(family: FamilyUiItem) {
        viewModelScope.launch {
            try {
                if (family.isPinned) {
                    // Sudah di-pin → unpin
                    pinnedDao.unpin(family.id, userId)
                    pinnedIdsCache = pinnedIdsCache - family.id
                } else {
                    // Belum di-pin → pin
                    pinnedDao.pin(
                        PinnedFamilyEntity(
                            familyId   = family.id,
                            userId     = userId,
                            familyName = family.name,
                            iconUrl    = family.iconUrl
                        )
                    )
                    pinnedIdsCache = pinnedIdsCache + family.id
                }
                applyFilterAndSearch()
            } catch (e: Exception) {
                Log.e("FamiliesViewModel", "togglePin error", e)
                _uiState.value = FamiliesUiState.Error("Gagal mengubah pin")
            }
        }
    }

    private fun applyFilterAndSearch() {
        val currentState = _uiState.value
        if (currentState is FamiliesUiState.Loading) return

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

        _uiState.value = FamiliesUiState.Success(
            pinned = pinned,
            all    = nonPinned
        )
    }
}
class FamiliesViewModelFactory(
    private val apiService: ApiService,
    private val pinnedDao: PinnedFamilyDao,
    private val userId: Int
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FamiliesViewModel::class.java)) {
            return FamiliesViewModel(apiService, pinnedDao, userId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}