package com.example.madai.core.domain

import com.example.madai.core.testing.data.berlin
import com.example.madai.core.testing.data.tokyo
import com.example.madai.core.testing.repository.TestCityRepository
import com.example.madai.core.testing.repository.TestUserDataRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class RestoreCityUseCaseTest {
    private val cityRepository = TestCityRepository()
    private val userDataRepository = TestUserDataRepository()
    private val removeCity = RemoveCityUseCase(cityRepository, userDataRepository)
    private val restoreCity = RestoreCityUseCase(cityRepository, userDataRepository)

    private suspend fun selectedCityId() = userDataRepository.userData.first().selectedCityId

    @Test
    fun `restoring the selected city restores its position and selection`() = runTest {
        cityRepository.saveCity(berlin)
        cityRepository.saveCity(tokyo)
        userDataRepository.setSelectedCityId(berlin.id)

        restoreCity(assertNotNull(removeCity(berlin.id)))

        assertEquals(listOf(berlin, tokyo), cityRepository.savedCities.first())
        assertEquals(berlin.id, selectedCityId())
    }

    @Test
    fun `restoring an unselected city keeps the selection`() = runTest {
        cityRepository.saveCity(berlin)
        cityRepository.saveCity(tokyo)
        userDataRepository.setSelectedCityId(berlin.id)

        restoreCity(assertNotNull(removeCity(tokyo.id)))

        assertEquals(berlin.id, selectedCityId())
    }

    @Test
    fun `restoring doesn't override a selection made after the removal`() = runTest {
        val paris = berlin.copy(id = 99, name = "Paris")
        listOf(berlin, tokyo, paris).forEach { cityRepository.saveCity(it) }
        userDataRepository.setSelectedCityId(berlin.id)

        val removal = assertNotNull(removeCity(berlin.id))
        userDataRepository.setSelectedCityId(paris.id)
        restoreCity(removal)

        assertEquals(paris.id, selectedCityId())
    }

    @Test
    fun `removing a city that isn't saved gives nothing to restore`() = runTest {
        assertNull(removeCity(berlin.id))
    }
}
