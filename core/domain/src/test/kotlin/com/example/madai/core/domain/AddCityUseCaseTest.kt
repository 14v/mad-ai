package com.example.madai.core.domain

import com.example.madai.core.testing.data.newcastle
import com.example.madai.core.testing.repository.TestCityRepository
import com.example.madai.core.testing.repository.TestForecastRepository
import com.example.madai.core.testing.repository.TestUserDataRepository
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class AddCityUseCaseTest {
    private val cityRepository = TestCityRepository()
    private val forecastRepository = TestForecastRepository()
    private val userDataRepository = TestUserDataRepository()
    private val addCity = AddCityUseCase(cityRepository, forecastRepository, userDataRepository)

    @Test
    fun `adds, selects and refreshes the city`() = runTest {
        val result = addCity(newcastle)

        assertTrue(result.isSuccess)
        assertEquals(listOf(newcastle), cityRepository.savedCities.first())
        assertEquals(newcastle.id, userDataRepository.userData.first().selectedCityId)
        assertEquals(listOf(newcastle.id), forecastRepository.refreshedCityIds)
    }

    @Test
    fun `city is kept when the initial refresh fails`() = runTest {
        forecastRepository.refreshError = IOException("offline")

        val result = addCity(newcastle)

        assertTrue(result.isFailure)
        assertEquals(listOf(newcastle), cityRepository.savedCities.first())
        assertEquals(newcastle.id, userDataRepository.userData.first().selectedCityId)
    }
}
