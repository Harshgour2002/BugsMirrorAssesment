package com.example.compactanalyzerapplication

import VulnerableAppInfo
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import componentAnalyzer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val analyzer: componentAnalyzer
) : ViewModel() {

    private val _state = MutableStateFlow<Result<List<VulnerableAppInfo>>?>(null)
    val state: StateFlow<Result<List<VulnerableAppInfo>>?> = _state

    fun scan() {
        viewModelScope.launch {
            analyzer.scanVulnerableComponents().collect {
                _state.value = it
            }
        }
    }

    fun getRiskScore(data: List<VulnerableAppInfo>): Int {
        return analyzer.calculateRiskScore(data)
    }
}