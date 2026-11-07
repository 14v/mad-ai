package com.example.madai.core.domain

import com.example.madai.core.data.repository.CityRepository
import com.example.madai.core.data.repository.UserDataRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Removes a city; if it was selected, selects the next remaining city (or none). */
class RemoveCityUseCase @Inject constructor(
    private val cityRepository: CityRepository,
    private val userDataRepository: UserDataRepository,
) {
    suspend operator fun invoke(cityId: Long) {
        val cities = cityRepository.savedCities.first()
        cityRepository.removeCity(cityId)

        if (userDataRepository.userData.first().selectedCityId == cityId) {
            val index = cities.indexOfFirst { it.id == cityId }
            val remaining = cities.filterNot { it.id == cityId }
            val next = remaining.getOrNull(index.coerceAtMost(remaining.lastIndex))
            userDataRepository.setSelectedCityId(next?.id)
        }
    }
}
