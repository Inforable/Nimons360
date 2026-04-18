package com.k03z2s.nimons360.ui.families

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.k03z2s.nimons360.data.repository.FamilyRepository

class FamiliesViewModelFactory(
    private val familyRepository: FamilyRepository,
    private val userId: Int
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FamiliesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FamiliesViewModel(familyRepository, userId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
