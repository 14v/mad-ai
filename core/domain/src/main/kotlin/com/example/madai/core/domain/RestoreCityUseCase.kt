package com.example.madai.core.domain

import com.example.madai.core.data.repository.CityRepository
import com.example.madai.core.data.repository.UserDataRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Undoes [RemoveCityUseCase], including the selection unless the user has picked another city since. */
class RestoreCityUseCase @Inject constructor(
    private val cityRepository: CityRepository,
    private val userDataRepository: UserDataRepository,
) {
    suspend operator fun invoke(removal: CityRemoval) {
        cityRepository.restoreCity(removal.removed)

        val selectedCityId = userDataRepository.userData.first().selectedCityId
        if (removal.wasSelected && selectedCityId == removal.nextSelectedCityId) {
            userDataRepository.setSelectedCityId(removal.city.id)
        }
    }
}
