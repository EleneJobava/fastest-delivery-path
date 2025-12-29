package com.pfs.delivery.service

import com.pfs.delivery.dto.RoadRequest
import com.pfs.delivery.model.City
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
class RoadServiceTest {

    private val cityRepository: CityRepository = mock(CityRepository::class.java)
    private val roadRepository: RoadRepository = mock(RoadRepository::class.java)
    private val roadService = RoadService(cityRepository, roadRepository)

    @Test
    fun `should create road with existing cities`() {
        val jakarta = City(id = 1, name = "Jakarta")
        val bandung = City(id = 2, name = "Bandung")
        val request = RoadRequest("Jakarta", "Bandung", 180)

        `when`(cityRepository.findByNameIgnoreCase("Jakarta")).thenReturn(Optional.of(jakarta))
        `when`(cityRepository.findByNameIgnoreCase("Bandung")).thenReturn(Optional.of(bandung))
        `when`(roadRepository.save(any())).thenAnswer { it.arguments[0] }

        val result = roadService.createOrUpdateRoad(request)

        assertNotNull(result)
        assertEquals(180, result.travelTimeMinutes)
        verify(roadRepository, times(1)).save(any())
    }

    @Test
    fun `should create cities if they do not exist`() {
        val request = RoadRequest("NewCity1", "NewCity2", 100)
        val newCity1 = City(id = 1, name = "NewCity1")
        val newCity2 = City(id = 2, name = "NewCity2")

        `when`(cityRepository.findByNameIgnoreCase("NewCity1")).thenReturn(Optional.empty())
        `when`(cityRepository.findByNameIgnoreCase("NewCity2")).thenReturn(Optional.empty())
        `when`(cityRepository.save(any())).thenAnswer {
            val city = it.arguments[0] as City
            city.copy(id = if (city.name == "NewCity1") 1 else 2)
        }
        `when`(roadRepository.save(any())).thenAnswer { it.arguments[0] }

        val result = roadService.createOrUpdateRoad(request)

        assertNotNull(result)
        verify(cityRepository, times(2)).save(any())
        verify(roadRepository, times(1)).save(any())
    }

    @Test
    fun `should throw exception for negative travel time`() {
        val request = RoadRequest("Jakarta", "Bandung", -10)

        assertThrows<IllegalArgumentException> {
            roadService.createOrUpdateRoad(request)
        }
    }
}