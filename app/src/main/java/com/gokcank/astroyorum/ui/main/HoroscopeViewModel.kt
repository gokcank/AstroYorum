package com.gokcank.astroyorum.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gokcank.astroyorum.data.HoroscopeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import com.gokcank.astroyorum.data.DailyAstroData

sealed class HoroscopeUiState {
    object Loading : HoroscopeUiState()
    data class Success(val data: DailyAstroData) : HoroscopeUiState()
    data class Error(val message: String) : HoroscopeUiState()

    /**
     * Resolves today's scores and lucky info for [sign], falling back to static sign defaults
     * when daily data is loading, unavailable, or missing individual fields.
     */
    fun resolvedScoresFor(sign: com.gokcank.astroyorum.data.ZodiacSign): com.gokcank.astroyorum.data.ZodiacScores {
        val fallback = com.gokcank.astroyorum.data.ZodiacScores(
            love = sign.loveScore,
            career = sign.careerScore,
            health = sign.healthScore,
            luckyNumber = sign.luckyNumber,
            luckyStone = sign.luckyStone,
            luckyColor = sign.luckyColor
        )
        val live = (this as? Success)?.data?.scores?.get(sign.englishName) ?: return fallback
        return live.copy(
            luckyNumber = if (live.luckyNumber > 0) live.luckyNumber else sign.luckyNumber,
            luckyStone = live.luckyStone.ifEmpty { sign.luckyStone },
            luckyColor = live.luckyColor.ifEmpty { sign.luckyColor }
        )
    }
}

class HoroscopeViewModel internal constructor(
    private val fetchDailyData: suspend () -> DailyAstroData?
) : ViewModel() {

    constructor() : this(fetchDailyData = { HoroscopeRepository().getDailyAstroData() })

    private val _uiState = MutableStateFlow<HoroscopeUiState>(HoroscopeUiState.Loading)
    val uiState: StateFlow<HoroscopeUiState> = _uiState.asStateFlow()

    init {
        fetchHoroscopes()
    }

    fun fetchHoroscopes() {
        viewModelScope.launch {
            _uiState.value = HoroscopeUiState.Loading

            val astroData = fetchDailyData()
            if (astroData != null && astroData.horoscopes.isNotEmpty()) {
                _uiState.value = HoroscopeUiState.Success(astroData)
            } else {
                _uiState.value = HoroscopeUiState.Error("İnternet bağlantısı kurulamadı. Lütfen bağlantınızı kontrol edip tekrar deneyin.")
            }
        }
    }
}
