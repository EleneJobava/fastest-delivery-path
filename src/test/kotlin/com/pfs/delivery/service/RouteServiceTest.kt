package com.pfs.delivery.service

import com.pfs.delivery.model.City
import com.pfs.delivery.model.Road
import com.pfs.delivery.repository.CityRepository
import com.pfs.delivery.repository.RoadRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito.*
import org.springframework.boot.test.context.SpringBootTest
import java.util.*
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@SpringBootTest
class RouteServiceTest {

    private val cityRepository: CityRepository = mock(CityRepository::class.java)
    private val roadRepository: RoadRepository = mock(RoadRepository::class.java)
    private val routeService = RouteService(cityRepository, roadRepository)

    @Test
    fun `should find fastest route between two cities`() {
        val jakarta = City(id = 1, name = "Jakarta")
        val bandung = City(id = 2, name = "Bandung")
        val semarang = City(id = 3, name = "Semarang")
        val surabaya = City(id = 4, name = "Surabaya")

        val road1 = Road(id = 1, fromCity = jakarta, toCity = bandung, travelTimeMinutes = 180)
        val road2 = Road(id = 2, fromCity = bandung, toCity = semarang, travelTimeMinutes = 240)
        val road3 = Road(id = 3, fromCity = semarang, toCity = surabaya, travelTimeMinutes = 210)

        `when`(cityRepository.findByNameIgnoreCase("Jakarta")).thenReturn(Optional.of(jakarta))
        `when`(cityRepository.findByNameIgnoreCase("Surabaya")).thenReturn(Optional.of(surabaya))
        `when`(roadRepository.findAll()).thenReturn(listOf(road1, road2, road3))

        val result = routeService.findFastestRoute("Jakarta", "Surabaya")

        assertNotNull(result)
        assertEquals(4, result.pathCities.size)
        assertEquals(630, result.totalTravelTimeMinutes)
        assertEquals("Jakarta", result.pathCities[0])
        assertEquals("Surabaya", result.pathCities[3])
    }

    @Test
    fun `should throw exception when source city not found`() {
        `when`(cityRepository.findByNameIgnoreCase("NonExistent")).thenReturn(Optional.empty())

        assertThrows<NoRouteException> {
            routeService.findFastestRoute("NonExistent", "Surabaya")
        }
    }

    @Test
    fun `should throw exception when no route exists`() {
        val jakarta = City(id = 1, name = "Jakarta")
        val tokyo = City(id = 2, name = "Tokyo")

        `when`(cityRepository.findByNameIgnoreCase("Jakarta")).thenReturn(Optional.of(jakarta))
        `when`(cityRepository.findByNameIgnoreCase("Tokyo")).thenReturn(Optional.of(tokyo))
        `when`(roadRepository.findAll()).thenReturn(emptyList())

        assertThrows<NoRouteException> {
            routeService.findFastestRoute("Jakarta", "Tokyo")
        }
    }
}