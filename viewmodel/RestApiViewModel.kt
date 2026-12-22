package com.example.pw10.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pw10.data.model.FeederTelemetryDto
import com.example.pw10.data.model.StationSummaryResponse
import com.example.pw10.data.remote.SubstationRetrofitClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RestApiViewModel : ViewModel() {
    private val api = SubstationRetrofitClient.api

    private val _summary = MutableStateFlow<StationSummaryResponse?>(null)
    val summary: StateFlow<StationSummaryResponse?> = _summary.asStateFlow()

    private val _rawFeeders = MutableStateFlow<List<FeederTelemetryDto>>(emptyList())
    private val _filter = MutableStateFlow("")
    val filter: StateFlow<String> = _filter.asStateFlow()

    private val _sortByPowerDesc = MutableStateFlow(true)
    val sortByPowerDesc: StateFlow<Boolean> = _sortByPowerDesc.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _cacheNotice = MutableStateFlow("Дані ще не завантажено")
    val cacheNotice: StateFlow<String> = _cacheNotice.asStateFlow()

    // Локальний кеш у пам'яті для офлайн-доступу та зменшення повторних запитів
    private var cachedSummary: StationSummaryResponse? = null
    private var cachedFeeders: List<FeederTelemetryDto> = emptyList()

    val feeders: StateFlow<List<FeederTelemetryDto>> =
        combine(_rawFeeders, _filter, _sortByPowerDesc) { list, q, desc ->
            val filtered = if (q.isBlank()) list else list.filter { it.name.contains(q, ignoreCase = true) }
            if (desc) filtered.sortedByDescending { it.powerMw } else filtered.sortedBy { it.powerMw }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFilter(value: String) { _filter.value = value }
    fun toggleSort() { _sortByPowerDesc.value = !_sortByPowerDesc.value }

    /**
     * Базовий запит до одного REST-endpoint з валідацією JSON.
     */
    fun loadSummaryOnly(simulateError: Boolean) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            SubstationRetrofitClient.mockInterceptor.alwaysFail = simulateError
            try {
                val res = api.getStationSummary()
                require(res.totalLoadMw >= 0) { "Некоректне значення навантаження в JSON" }
                _summary.value = res
                cachedSummary = res
                _cacheNotice.value = "Отримано свіжі дані через Retrofit"
            } catch (e: Exception) {
                _errorMessage.value = "Помилка REST-запиту: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Просунуте завантаження з кількох endpoint-ів, повторними спробами (retry)
     * та fallback на локальний кеш при недоступності мережі.
     */
    fun loadAllWithRetry(simulateTransientFailures: Int = 0, alwaysFail: Boolean = false) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            SubstationRetrofitClient.mockInterceptor.remainingFailuresToSimulate = simulateTransientFailures
            SubstationRetrofitClient.mockInterceptor.alwaysFail = alwaysFail

            var lastError: Exception? = null
            for (attempt in 1..3) {
                try {
                    _cacheNotice.value = "Запит до API (спроба $attempt/3)..."
                    val sum = api.getStationSummary()
                    val feedList = api.getFeeders()

                    _summary.value = sum
                    _rawFeeders.value = feedList
                    cachedSummary = sum
                    cachedFeeders = feedList
                    _cacheNotice.value = "Успішно завантажено з REST API (спроба $attempt)"
                    _isLoading.value = false
                    return@launch
                } catch (e: Exception) {
                    lastError = e
                    delay(400)
                }
            }

            // Якщо всі 3 спроби невдалі — перехід на локальний кеш (офлайн-доступ)
            if (cachedSummary != null && cachedFeeders.isNotEmpty()) {
                _summary.value = cachedSummary
                _rawFeeders.value = cachedFeeders
                _cacheNotice.value = "Офлайн-режим: використано кеш"
            }
            _errorMessage.value = "Помилка після 3 спроб: ${lastError?.message}"
            _isLoading.value = false
        }
    }

    fun calculateForecastPeakMw(list: List<FeederTelemetryDto>): Double {
        return list.sumOf { it.powerMw } * 1.15
    }
}