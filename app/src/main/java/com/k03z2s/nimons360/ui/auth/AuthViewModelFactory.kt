package com.k03z2s.nimons360.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.k03z2s.nimons360.data.repository.AuthRepository

class AuthViewModelFactory(
    private val repository: AuthRepository
) : ViewModelProvider.Factory {

    // Annotation
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        // Tipe checking
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            // Casting dgn membuat object AuthViewModel dan mengubahnya jadi tipe T
            return AuthViewModel(repository) as T
        }

        throw IllegalArgumentException("ViewModel class tidak dikenal: ${modelClass.name}")
    }
}