package com.example.aquaintel.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aquaintel.data.model.WaterSample
import com.example.aquaintel.data.repository.WaterQualityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WaterQualityViewModel(
    private val repository: WaterQualityRepository = WaterQualityRepository()
) : ViewModel() {

    private val _samples = MutableStateFlow<List<WaterSample>>(emptyList())
    val samples: StateFlow<List<WaterSample>> = _samples.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadSamples()
    }

    fun loadSamples() {
        viewModelScope.launch {
            repository.getWaterSamples().collect { list ->
                _samples.value = list
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun validateAndAddSample(
        sourceName: String,
        phInput: String,
        turbidityInput: String,
        tdsInput: String,
        tempInput: String,
        doInput: String,
        notes: String,
        onSuccess: () -> Unit
    ) {
        val name = sourceName.ifBlank { "Unspecified Source" }
        val ph = phInput.toDoubleOrNull()
        val turbidity = turbidityInput.toDoubleOrNull()
        val tds = tdsInput.toDoubleOrNull()
        val temp = tempInput.toDoubleOrNull() ?: 25.0
        val doLevel = doInput.toDoubleOrNull() ?: 6.5

        if (ph == null || ph !in 0.0..14.0) {
            _errorMessage.value = "pH value must be a valid number between 0.0 and 14.0"
            return
        }
        if (turbidity == null || turbidity < 0.0) {
            _errorMessage.value = "Turbidity must be a non-negative number (NTU)"
            return
        }
        if (tds == null || tds < 0.0) {
            _errorMessage.value = "Total Dissolved Solids (TDS) must be a non-negative number (ppm)"
            return
        }

        _isSaving.value = true
        _errorMessage.value = null

        val newSample = WaterSample(
            sourceName = name,
            ph = ph,
            turbidity = turbidity,
            tds = tds,
            temperature = temp,
            dissolvedOxygen = doLevel,
            notes = notes
        )

        repository.addSample(newSample) { success ->
            _isSaving.value = false
            if (success) {
                onSuccess()
            } else {
                _errorMessage.value = "Failed to save sample to database."
            }
        }
    }

    fun updateSample(sample: WaterSample, onSuccess: () -> Unit = {}) {
        _isSaving.value = true
        repository.updateSample(sample) { success ->
            _isSaving.value = false
            if (success) onSuccess()
            else _errorMessage.value = "Failed to update water sample."
        }
    }

    fun deleteSample(sampleId: String) {
        repository.deleteSample(sampleId) { success ->
            if (!success) _errorMessage.value = "Failed to delete water sample."
        }
    }
}
