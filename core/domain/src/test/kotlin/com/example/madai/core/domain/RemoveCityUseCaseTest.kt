package com.example.madai.core.domain

import com.example.madai.core.testing.data.newcastle
import com.example.madai.core.testing.data.tokyo
import com.example.madai.core.testing.repository.TestCityRepository
import com.example.madai.core.testing.repository.TestUserDataRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class RemoveCityUseCaseTest {
    private val cityRepository = TestCityRepository()
    private val userDataRepository = TestUserDataRepository()
    private val removeCity = RemoveCityUseCase(cityRepository, userDataRepository)

    @Test
    fun `removing the selected city selects the next one`() = runTest {
        cityRepository.saveCity(newcastle)
        cityRepository.saveCity(tokyo)
        userDataRepository.setSelectedCityId(newcastle.id)

        removeCity(newcastle.id)

        assertEquals(listOf(tokyo), cityRepository.savedCities.first())
        assertEquals(tokyo.id, userDataRepository.userData.first().selectedCityId)
    }

    @Test
    fun `removing the last selected city selects the previous one`() = runTest {
        cityRepository.saveCity(newcastle)
        cityRepository.saveCity(tokyo)
        userDataRepository.setSelectedCityId(tokyo.id)

        removeCity(tokyo.id)

        assertEquals(newcastle.id, userDataRepository.userData.first().selectedCityId)
    }

    @Test
    fun `removing the only city clears the selection`() = runTest {
        cityRepository.saveCity(newcastle)
        userDataRepository.setSelectedCityId(newcastle.id)

        removeCity(newcastle.id)

        assertNull(userDataRepository.userData.first().selectedCityId)
    }

    @Test
    fun `removing an unselected city keeps the selection`() = runTest {
        cityRepository.saveCity(newcastle)
        cityRepository.saveCity(tokyo)
        userDataRepository.setSelectedCityId(newcastle.id)

        removeCity(tokyo.id)

        assertEquals(newcastle.id, userDataRepository.userData.first().selectedCityId)
    }
}
