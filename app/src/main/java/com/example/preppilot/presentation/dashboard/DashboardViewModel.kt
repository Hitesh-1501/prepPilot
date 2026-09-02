package com.example.preppilot.presentation.dashboard

import androidx.lifecycle.ViewModel
import com.example.preppilot.domain.model.dashboard.DashboardTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

class DashboardViewModel @Inject constructor(): ViewModel() {
    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var showPopulatedDashboard = true

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        _uiState.value = if(showPopulatedDashboard) {
            DashboardSampleData.populatedState
        } else {
            DashboardSampleData.emptyState
        }
    }

    fun onTabSelected(tab: DashboardTab) {
        _uiState.update { state ->
            when(state) {
                is DashboardUiState.Empty -> state.copy(selectedTab = tab)
                is DashboardUiState.Populated -> state.copy(selectedTab = tab)
                DashboardUiState.Loading,
                is DashboardUiState.Error -> state
            }
        }
    }

    fun showEmptyDashboardPreview() {
        showPopulatedDashboard = false
        _uiState.value = DashboardSampleData.emptyState
    }

    fun showPopulatedDashboardPreview() {
        showPopulatedDashboard = true
        _uiState.value = DashboardSampleData.populatedState
    }

}