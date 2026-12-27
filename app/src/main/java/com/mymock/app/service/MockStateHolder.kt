package com.mymock.app.service

import com.mymock.app.domain.model.MockSessionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockStateHolder @Inject constructor() {
    private val _state = MutableStateFlow(MockSessionState())
    val state: StateFlow<MockSessionState> = _state.asStateFlow()

    fun setActive(
        latitude: Double,
        longitude: Double,
        label: String?,
        savedLocationId: Long? = null,
        accuracyMeters: Float = 5.0f,
        updateIntervalMs: Long = 1000L
    ) {
        _state.value = MockSessionState(
            isMocking = true,
            latitude = latitude,
            longitude = longitude,
            label = label,
            savedLocationId = savedLocationId,
            accuracyMeters = accuracyMeters,
            updateIntervalMs = updateIntervalMs,
            startedAt = System.currentTimeMillis(),
            errorMessage = null
        )
    }

    fun setInactive(errorMessage: String? = null) {
        _state.update {
            it.copy(
                isMocking = false,
                savedLocationId = null,
                startedAt = null,
                errorMessage = errorMessage
            )
        }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }
}
