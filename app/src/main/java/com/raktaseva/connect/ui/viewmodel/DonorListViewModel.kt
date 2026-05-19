package com.raktaseva.connect.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raktaseva.connect.data.repository.DonorRepository
import com.raktaseva.connect.models.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DonorListUiState(
    val donors: List<Pair<User, Double>> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class DonorListViewModel @Inject constructor(
    private val donorRepository: DonorRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DonorListUiState())
    val uiState: StateFlow<DonorListUiState> = _uiState.asStateFlow()

    fun loadNearbyDonors(bloodGroup: String, lat: Double, lng: Double, radiusKm: Double = 10.0) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            donorRepository.getNearbyDonors(bloodGroup, lat, lng, radiusKm)
                .onSuccess { donors -> _uiState.update { it.copy(donors = donors, isLoading = false) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
        }
    }
}
