package com.k03z2s.nimons360.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k03z2s.nimons360.data.remote.model.MyFamilyListResponse
import com.k03z2s.nimons360.data.remote.model.DiscoverFamiliesResponse
import com.k03z2s.nimons360.data.repository.FamilyRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

sealed class HomeUiState {
    object Idle : HomeUiState()
    object Loading : HomeUiState()
    data class Success(
        val myFamilies: MyFamilyListResponse,
        val discoverFamilies: DiscoverFamiliesResponse
    ) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

class HomeViewModel(private val familyRepository: FamilyRepository) : ViewModel() {

    private val _uiState = MutableLiveData<HomeUiState>(HomeUiState.Idle)
    val uiState: LiveData<HomeUiState> get() = _uiState

    fun fetchData() {
        _uiState.value = HomeUiState.Loading
        viewModelScope.launch {
            try {
                // Fetch data concurrently (parallel) as required by Android performance best practices
                val myFamiliesDeferred = async { familyRepository.getMyFamilies() }
                val discoverDeferred = async { familyRepository.discoverFamilies() }

                val myFamiliesResult = myFamiliesDeferred.await()
                val discoverResult = discoverDeferred.await()

                myFamiliesResult.fold(
                    onSuccess = { myFamilies ->
                        discoverResult.fold(
                            onSuccess = { discover ->
                                // Both success
                                val myFamiliesResponse = MyFamilyListResponse(myFamilies)
                                val discoverResponse = DiscoverFamiliesResponse(discover)
                                _uiState.value = HomeUiState.Success(myFamiliesResponse, discoverResponse)
                            },
                            onFailure = { exception ->
                                // Discover failed, show error
                                _uiState.value = HomeUiState.Error(
                                    exception.message ?: "Gagal memuat discover family"
                                )
                            }
                        )
                    },
                    onFailure = { exception ->
                        // My families failed, show error
                        _uiState.value = HomeUiState.Error(
                            exception.message ?: "Gagal memuat family Anda"
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(e.message ?: "Terjadi kesalahan yang tidak terduga")
            }
        }
    }

    fun joinFamily(familyId: Int, code: String = "") {
        viewModelScope.launch {
            try {
                familyRepository.joinFamily(familyId, code).fold(
                    onSuccess = {
                        // Refresh data after successful join
                        fetchData()
                    },
                    onFailure = { exception ->
                        _uiState.value = HomeUiState.Error(
                            exception.message ?: "Gagal bergabung dengan family"
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(e.message ?: "Terjadi kesalahan saat bergabung")
            }
        }
    }
}
