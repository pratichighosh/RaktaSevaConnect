package com.raktaseva.connect.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raktaseva.connect.data.repository.AuthRepository
import com.raktaseva.connect.data.repository.DonorRepository
import com.raktaseva.connect.data.repository.RequestRepository
import com.raktaseva.connect.models.BloodRequest
import com.raktaseva.connect.models.User
import com.raktaseva.connect.utils.LocationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val user: User? = null,
    val nearbyRequests: List<Pair<BloodRequest, Double>> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val donorRepository: DonorRepository,
    private val requestRepository: RequestRepository,
    private val locationHelper: LocationHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init { loadUserAndRequests() }

    private fun loadUserAndRequests() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.getCurrentUserProfile()
                .onSuccess { user ->
                    _uiState.update { it.copy(user = user, isLoading = false) }
                    updateLocationAndObserve(user)
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    private fun updateLocationAndObserve(user: User) {
        viewModelScope.launch {
            var lat = user.latitude
            var lng = user.longitude

            // Try to get fresh location
            if (locationHelper.hasLocationPermission()) {
                try {
                    val loc = locationHelper.getCurrentLocation()
                    lat = loc.latitude
                    lng = loc.longitude
                    donorRepository.updateLocation(user.uid, lat, lng)
                } catch (e: Exception) {
                    // Use stored location as fallback
                    android.util.Log.e("HomeVM", "Location error", e)
                }
            }

            // Observe nearby requests (skip if no location at all)
            if (lat != 0.0 || lng != 0.0) {
                try {
                    requestRepository.observeNearbyRequests(
                        user.bloodGroup, lat, lng
                    ).catch { e ->
                        android.util.Log.e("HomeVM", "Request flow error", e)
                        emit(emptyList())
                    }.collect { requests ->
                        _uiState.update { it.copy(nearbyRequests = requests) }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("HomeVM", "Observe error", e)
                    _uiState.update { it.copy(nearbyRequests = emptyList()) }
                }
            }
        }
    }

    fun toggleAvailability() {
        val user = _uiState.value.user ?: return
        viewModelScope.launch {
            val newAvailability = !user.isAvailable
            donorRepository.updateAvailability(user.uid, newAvailability)
                .onSuccess {
                    _uiState.update { it.copy(user = user.copy(isAvailable = newAvailability)) }
                }
        }
    }

    fun signOut() {
        authRepository.signOut()
    }

    fun refresh() { loadUserAndRequests() }
}
