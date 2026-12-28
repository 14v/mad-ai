package com.example.madai.core.domain

import com.example.madai.core.testing.data.newcastle
import com.example.madai.core.testing.data.rioDeJaneiro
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
        cityRepository.saveCity(newcastle)
        cityRepository.saveCity(tokyo)
        userDataRepository.setSelectedCityId(newcastle.id)

        restoreCity(assertNotNull(removeCity(newcastle.id)))

        assertEquals(listOf(newcastle, tokyo), cityRepository.savedCities.first())
        assertEquals(newcastle.id, selectedCityId())
    }

    @Test
    fun `restoring an unselected city keeps the selection`() = runTest {
        cityRepository.saveCity(newcastle)
        cityRepository.saveCity(tokyo)
        userDataRepository.setSelectedCityId(newcastle.id)

        restoreCity(assertNotNull(removeCity(tokyo.id)))

        assertEquals(newcastle.id, selectedCityId())
    }

    @Test
    fun `restoring doesn't override a selection made after the removal`() = runTest {
        listOf(newcastle, tokyo, rioDeJaneiro).forEach { cityRepository.saveCity(it) }
        userDataRepository.setSelectedCityId(newcastle.id)

        val removal = assertNotNull(removeCity(newcastle.id))
        userDataRepository.setSelectedCityId(rioDeJaneiro.id)
        restoreCity(removal)

        assertEquals(rioDeJaneiro.id, selectedCityId())
    }

    @Test
    fun `removing a city that isn't saved gives nothing to restore`() = runTest {
        assertNull(removeCity(newcastle.id))
    }
}
