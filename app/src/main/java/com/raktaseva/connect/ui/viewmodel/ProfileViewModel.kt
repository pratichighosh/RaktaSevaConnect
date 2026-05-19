package com.raktaseva.connect.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raktaseva.connect.data.repository.AuthRepository
import com.raktaseva.connect.data.repository.DonorRepository
import com.raktaseva.connect.models.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val updateSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val donorRepository: DonorRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init { loadProfile() }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.getCurrentUserProfile()
                .onSuccess { user -> _uiState.update { it.copy(user = user, isLoading = false) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
        }
    }

    fun updateLastDonationDate(date: Long) {
        val uid = _uiState.value.user?.uid ?: return
        viewModelScope.launch {
            donorRepository.updateLastDonationDate(uid, date)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            user = state.user?.copy(lastDonationDate = date),
                            updateSuccess = true
                        )
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
        }
    }

    fun updateProfile(name: String, phone: String) {
        val uid = _uiState.value.user?.uid ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            donorRepository.updateProfile(uid, mapOf("name" to name, "phone" to phone))
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            user = state.user?.copy(name = name, phone = phone),
                            isLoading = false, updateSuccess = true
                        )
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
        }
    }

    fun signOut() { authRepository.signOut() }
    fun clearMessages() { _uiState.update { it.copy(error = null, updateSuccess = false) } }
}
