package com.example.madai.core.domain

import com.example.madai.core.common.result.suspendRunCatching
import com.example.madai.core.data.repository.CityRepository
import com.example.madai.core.data.repository.ForecastRepository
import com.example.madai.core.data.repository.UserDataRepository
import com.example.madai.core.model.City
import javax.inject.Inject

/**
 * Saves a city, makes it the selected one and fetches its forecast.
 *
 * Use cases exist only where logic spans several repositories; simple reads go straight to a repository.
 */
class AddCityUseCase @Inject constructor(
    private val cityRepository: CityRepository,
    private val forecastRepository: ForecastRepository,
    private val userDataRepository: UserDataRepository,
) {
    /**
     * @return the result of the initial forecast download. A failure doesn't undo the save:
     * the city stays and its forecast will be fetched by the next sync.
     */
    suspend operator fun invoke(city: City): Result<Unit> {
        cityRepository.saveCity(city)
        userDataRepository.setSelectedCityId(city.id)
        return suspendRunCatching { forecastRepository.refresh(city.id) }
    }
}
