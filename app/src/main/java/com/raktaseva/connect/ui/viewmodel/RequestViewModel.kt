package com.raktaseva.connect.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raktaseva.connect.data.repository.AuthRepository
import com.raktaseva.connect.data.repository.RequestRepository
import com.raktaseva.connect.models.*
import com.raktaseva.connect.utils.GeohashUtil
import com.raktaseva.connect.utils.LocationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RequestUiState(
    val isLoading: Boolean = false,
    val success: Boolean = false,
    val error: String? = null,
    val request: BloodRequest? = null,
    val responses: List<DonorResponse> = emptyList()
)

@HiltViewModel
class RequestViewModel @Inject constructor(
    private val requestRepository: RequestRepository,
    private val authRepository: AuthRepository,
    private val locationHelper: LocationHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(RequestUiState())
    val uiState: StateFlow<RequestUiState> = _uiState.asStateFlow()

    fun createRequest(
        hospitalName: String, patientName: String, bloodGroup: String,
        unitsNeeded: Int, urgency: Urgency, contactPhone: String, notes: String
    ) {
        if (hospitalName.isBlank() || contactPhone.isBlank()) {
            _uiState.update { it.copy(error = "Please fill required fields") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                var lat = 0.0; var lng = 0.0; var geohash = ""
                if (locationHelper.hasLocationPermission()) {
                    try {
                        val loc = locationHelper.getCurrentLocation()
                        lat = loc.latitude; lng = loc.longitude
                        geohash = GeohashUtil.encode(lat, lng)
                    } catch (_: Exception) {}
                }
                val request = BloodRequest(
                    hospitalName = hospitalName, patientName = patientName,
                    bloodGroup = bloodGroup, unitsNeeded = unitsNeeded,
                    urgency = urgency.name, latitude = lat, longitude = lng,
                    geohash = geohash, contactPhone = contactPhone,
                    additionalNotes = notes
                )
                requestRepository.createRequest(request)
                    .onSuccess { _uiState.update { it.copy(isLoading = false, success = true) } }
                    .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun loadRequest(requestId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            requestRepository.getRequestById(requestId)
                .onSuccess { request ->
                    _uiState.update { it.copy(request = request, isLoading = false) }
                    loadResponses(requestId)
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
        }
    }

    private fun loadResponses(requestId: String) {
        viewModelScope.launch {
            requestRepository.getRequestResponses(requestId)
                .onSuccess { responses ->
                    _uiState.update { it.copy(responses = responses) }
                }
        }
    }

    fun acceptRequest(requestId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.getCurrentUserProfile()
                .onSuccess { user ->
                    requestRepository.acceptRequest(requestId, user)
                        .onSuccess { _uiState.update { it.copy(isLoading = false, success = true) }
                            loadRequest(requestId)
                        }
                        .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
        }
    }

    fun clearError() { _uiState.update { it.copy(error = null) } }
    fun resetSuccess() { _uiState.update { it.copy(success = false) } }
}
