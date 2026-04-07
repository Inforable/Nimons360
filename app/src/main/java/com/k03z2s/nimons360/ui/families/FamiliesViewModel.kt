package com.k03z2s.nimons360.ui.families

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k03z2s.nimons360.data.local.dao.PinnedFamilyDao
import com.k03z2s.nimons360.data.local.entity.PinnedFamilyEntity
import com.k03z2s.nimons360.data.remote.api.ApiService
import com.k03z2s.nimons360.data.remote.model.FamilyItem
import com.k03z2s.nimons360.data.remote.model.MyFamilyItem
import com.k03z2s.nimons360.domain.model.FamilyUiItem
import kotlinx.coroutines.launch

sealed class FamiliesUiState {
    object Loading : FamiliesUiState()
    data class Success(val families: List<FamilyUiItem>) : FamiliesUiState()
    data class Error(val message: String) : FamiliesUiState()
}

enum class FamilyFilter { ALL, MY_FAMILIES }

class FamiliesViewModel(
    private val apiService: ApiService,
    private val pinnedDao: PinnedFamilyDao,
    private val userId: Int
) : ViewModel() {

    private val _uiState = MutableLiveData<FamiliesUiState>()
    val uiState: LiveData<FamiliesUiState> = _uiState

    private val _activeFilter = MutableLiveData(FamilyFilter.ALL)
    val activeFilter: LiveData<FamilyFilter> = _activeFilter

    private var allFamiliesCache: List<FamilyItem> = emptyList()
    private var myFamiliesCache: List<MyFamilyItem> = emptyList()
    private var pinnedIdsCache: Set<Int> = emptySet()

    fun loadFamilies() {
        viewModelScope.launch {
            _uiState.value = FamiliesUiState.Loading
            try {
                pinnedIdsCache = pinnedDao.getPinnedIds(userId).toSet()
                val response = apiService.getAllFamilies()
                if (response.isSuccessful) {
                    allFamiliesCache = response.body()?.data ?: emptyList()
                    applyFilter()
                } else {
                    _uiState.value = FamiliesUiState.Error("Gagal memuat daftar family")
                }
            } catch (e: Exception) {
                _uiState.value = FamiliesUiState.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    fun setFilter(filter: FamilyFilter) {
        _activeFilter.value = filter
        if (filter == FamilyFilter.MY_FAMILIES && myFamiliesCache.isEmpty()) {
            loadMyFamilies()
        } else {
            applyFilter()
        }
    }

    fun togglePin(family: FamilyUiItem) {
        viewModelScope.launch {
            if (family.isPinned) {
                pinnedDao.unpin(family.id, userId)
                pinnedIdsCache = pinnedIdsCache - family.id
            } else {
                pinnedDao.pin(PinnedFamilyEntity(family.id, userId, family.name, family.iconUrl))
                pinnedIdsCache = pinnedIdsCache + family.id
            }
            applyFilter()
        }
    }

    private fun applyFilter() {
        val sourceList = when (_activeFilter.value) {
            FamilyFilter.MY_FAMILIES -> myFamiliesCache.map {
                FamilyUiItem(it.id, it.name, it.iconUrl, it.id in pinnedIdsCache, true, it.members.size)
            }
            else -> allFamiliesCache.map {
                FamilyUiItem(it.id, it.name, it.iconUrl, it.id in pinnedIdsCache)
            }
        }

        val sorted = sourceList.sortedByDescending { it.isPinned }
        _uiState.value = FamiliesUiState.Success(sorted)
    }
    
    private fun loadMyFamilies() {
        viewModelScope.launch {
            try {
                val response = apiService.getMyFamilies()
                if (response.isSuccessful) {
                    myFamiliesCache = response.body()?.data ?: emptyList()
                    applyFilter()
                } else {
                    _uiState.value = FamiliesUiState.Error("Gagal memuat family")
                }
            } catch (e: Exception) {
                _uiState.value = FamiliesUiState.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }
}