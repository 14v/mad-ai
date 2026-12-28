package com.example.madai.core.domain

import com.example.madai.core.data.repository.CityRepository
import com.example.madai.core.data.repository.RemovedCity
import com.example.madai.core.data.repository.UserDataRepository
import com.example.madai.core.model.City
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Removes a city; if it was selected, selects the next remaining city (or none). */
class RemoveCityUseCase @Inject constructor(
    private val cityRepository: CityRepository,
    private val userDataRepository: UserDataRepository,
) {
    /** @return a record to pass to [RestoreCityUseCase] for undo; `null` if the city wasn't saved. */
    suspend operator fun invoke(cityId: Long): CityRemoval? {
        val cities = cityRepository.savedCities.first()
        val removed = cityRepository.removeCity(cityId) ?: return null

        val wasSelected = userDataRepository.userData.first().selectedCityId == cityId
        if (!wasSelected) return CityRemoval(removed, wasSelected = false, nextSelectedCityId = null)

        val index = cities.indexOfFirst { it.id == cityId }
        val remaining = cities.filterNot { it.id == cityId }
        val next = remaining.getOrNull(index.coerceAtMost(remaining.lastIndex))
        userDataRepository.setSelectedCityId(next?.id)
        return CityRemoval(removed, wasSelected = true, nextSelectedCityId = next?.id)
    }
}

/** A completed removal that [RestoreCityUseCase] can undo. */
class CityRemoval internal constructor(
    internal val removed: RemovedCity,
    internal val wasSelected: Boolean,
    internal val nextSelectedCityId: Long?,
) {
    val city: City get() = removed.city
}
