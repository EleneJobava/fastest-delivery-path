package com.pfs.delivery.service

import com.pfs.delivery.dto.RoadRequest
import com.pfs.delivery.model.City
import com.pfs.delivery.model.Road
import com.pfs.delivery.repository.CityRepository
import com.pfs.delivery.repository.RoadRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class RoadService(
    private val cityRepository: CityRepository,
    private val roadRepository: RoadRepository
) {

    @Transactional
    fun createOrUpdateRoad(request: RoadRequest): Road {
        require(request.travelTimeMinutes >= 0) {
            "Travel time must be non-negative"
        }

        val fromCity = findOrCreateCity(request.fromCity)
        val toCity = findOrCreateCity(request.toCity)

        val road = Road(
            fromCity = fromCity,
            toCity = toCity,
            travelTimeMinutes = request.travelTimeMinutes
        )

        return roadRepository.save(road)
    }

    @Transactional
    fun createOrUpdateRoads(requests: List<RoadRequest>): List<Road> {
        return requests.map { createOrUpdateRoad(it) }
    }

    private fun findOrCreateCity(cityName: String): City {
        return cityRepository.findByNameIgnoreCase(cityName)
            .orElseGet {
                cityRepository.save(City(name = cityName))
            }
    }
}