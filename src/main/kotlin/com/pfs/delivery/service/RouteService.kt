package com.pfs.delivery.service

import com.pfs.delivery.dto.RoadInfo
import com.pfs.delivery.dto.RouteResponse
import com.pfs.delivery.model.City
import com.pfs.delivery.model.Road
import com.pfs.delivery.repository.CityRepository
import com.pfs.delivery.repository.RoadRepository
import org.springframework.stereotype.Service
import java.util.*

@Service
class RouteService(
    private val cityRepository: CityRepository,
    private val roadRepository: RoadRepository
) {

    fun findFastestRoute(sourceCity: String, destinationCity: String): RouteResponse {
        val source = cityRepository.findByNameIgnoreCase(sourceCity)
            .orElseThrow { NoRouteException("City not found: $sourceCity") }

        val destination = cityRepository.findByNameIgnoreCase(destinationCity)
            .orElseThrow { NoRouteException("City not found: $destinationCity") }

        val result = dijkstra(source, destination)
            ?: throw NoRouteException("No route found between $sourceCity and $destinationCity.")

        return result
    }

    private fun dijkstra(source: City, destination: City): RouteResponse? {
        val distances = mutableMapOf<Long, Int>()
        val previous = mutableMapOf<Long, Pair<Long, Road>>()
        val pq = PriorityQueue<Pair<Int, Long>>(compareBy { it.first })

        val sourceId = source.id!!
        val destinationId = destination.id!!

        distances[sourceId] = 0
        pq.offer(0 to sourceId)

        val allRoads = roadRepository.findAll()
        val roadsByFromCity = allRoads.groupBy { it.fromCity.id }

        while (pq.isNotEmpty()) {
            val (currentDist, currentCityId) = pq.poll()

            if (currentCityId == destinationId) {
                return reconstructPath(source, destination, previous)
            }

            if (currentDist > (distances[currentCityId] ?: Int.MAX_VALUE)) {
                continue
            }

            val outgoingRoads = roadsByFromCity[currentCityId] ?: emptyList()
            for (road in outgoingRoads) {
                val neighborId = road.toCity.id!!
                val newDist = currentDist + road.travelTimeMinutes

                if (newDist < (distances[neighborId] ?: Int.MAX_VALUE)) {
                    distances[neighborId] = newDist
                    previous[neighborId] = currentCityId to road
                    pq.offer(newDist to neighborId)
                }
            }
        }

        return null
    }

    private fun reconstructPath(
        source: City,
        destination: City,
        previous: Map<Long, Pair<Long, Road>>
    ): RouteResponse {
        val pathCities = mutableListOf<String>()
        val pathRoads = mutableListOf<RoadInfo>()
        var totalTime = 0

        val sourceId = source.id!!
        val destinationId = destination.id!!

        val reversePath = mutableListOf<Road>()
        var currentCityId = destinationId

        while (currentCityId != sourceId) {
            val (prevCityId, road) = previous[currentCityId]
                ?: throw IllegalStateException("Path reconstruction failed")
            reversePath.add(road)
            currentCityId = prevCityId
        }

        reversePath.reverse()

        pathCities.add(source.name)
        for (road in reversePath) {
            pathCities.add(road.toCity.name)
            pathRoads.add(
                RoadInfo(
                    fromCity = road.fromCity.name,
                    toCity = road.toCity.name,
                    travelTimeMinutes = road.travelTimeMinutes
                )
            )
            totalTime += road.travelTimeMinutes
        }

        return RouteResponse(
            pathCities = pathCities,
            pathRoads = pathRoads,
            totalTravelTimeMinutes = totalTime
        )
    }
}

class NoRouteException(message: String) : RuntimeException(message)