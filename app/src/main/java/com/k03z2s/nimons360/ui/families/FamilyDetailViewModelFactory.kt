package com.k03z2s.nimons360.ui.families

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.k03z2s.nimons360.data.repository.FamilyRepository

class FamilyDetailViewModelFactory(
    private val familyRepository: FamilyRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FamilyDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FamilyDetailViewModel(familyRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
