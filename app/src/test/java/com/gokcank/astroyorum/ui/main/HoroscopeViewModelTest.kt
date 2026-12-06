package com.gokcank.astroyorum.ui.main

import com.gokcank.astroyorum.data.DailyAstroData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HoroscopeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun fetchHoroscopes_transitionsFromLoadingToSuccess() = runTest(testDispatcher) {
        val sample = DailyAstroData(horoscopes = mapOf("Aries" to "Bugün güçlü bir başlangıç günü."))
        val viewModel = HoroscopeViewModel { sample }

        assertEquals(HoroscopeUiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()

        assertEquals(HoroscopeUiState.Success(sample), viewModel.uiState.value)
    }

    @Test
    fun fetchHoroscopes_showsErrorOnNullOrEmptyAndRecoversOnRetry() = runTest(testDispatcher) {
        var attempt = 0
        val sample = DailyAstroData(horoscopes = mapOf("Capricorn" to "Azim ve disiplin."))
        val viewModel = HoroscopeViewModel {
            attempt++
            when (attempt) {
                1 -> null
                2 -> DailyAstroData(horoscopes = emptyMap())
                else -> sample
            }
        }

        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is HoroscopeUiState.Error)

        viewModel.fetchHoroscopes()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is HoroscopeUiState.Error)

        viewModel.fetchHoroscopes()
        advanceUntilIdle()
        assertEquals(HoroscopeUiState.Success(sample), viewModel.uiState.value)
    }
}
