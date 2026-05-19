package com.raktaseva.connect.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raktaseva.connect.data.repository.AuthRepository
import com.raktaseva.connect.models.BloodGroup
import com.raktaseva.connect.utils.GeohashUtil
import com.raktaseva.connect.utils.LocationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: String? = null,
    val signUpSuccess: Boolean = false,
    val signInSuccess: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val locationHelper: LocationHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState(isLoggedIn = authRepository.isLoggedIn))
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(error = "Please fill in all fields") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            authRepository.signIn(email, password)
                .onSuccess { _uiState.update { it.copy(isLoading = false, signInSuccess = true, isLoggedIn = true) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message ?: "Sign in failed") } }
        }
    }

    fun signUp(
        name: String, email: String, password: String,
        phone: String, bloodGroup: String, lastDonationDate: Long
    ) {
        if (name.isBlank() || email.isBlank() || password.isBlank() || phone.isBlank()) {
            _uiState.update { it.copy(error = "Please fill in all required fields") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(error = "Password must be at least 6 characters") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                var lat = 0.0; var lng = 0.0; var geohash = ""
                if (locationHelper.hasLocationPermission()) {
                    try {
                        val location = locationHelper.getCurrentLocation()
                        lat = location.latitude; lng = location.longitude
                        geohash = GeohashUtil.encode(lat, lng)
                    } catch (_: Exception) { }
                }
                authRepository.signUp(name = name, email = email, password = password,
                    phone = phone, bloodGroup = bloodGroup, lastDonationDate = lastDonationDate,
                    latitude = lat, longitude = lng, geohash = geohash)
                    .onSuccess { _uiState.update { it.copy(isLoading = false, signUpSuccess = true, isLoggedIn = true) } }
                    .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun clearError() { _uiState.update { it.copy(error = null) } }
    fun resetNavigation() { _uiState.update { it.copy(signInSuccess = false, signUpSuccess = false) } }
}
