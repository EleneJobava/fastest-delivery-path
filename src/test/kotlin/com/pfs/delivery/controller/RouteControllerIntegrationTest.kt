package com.pfs.delivery.controller

import com.pfs.delivery.model.City
import com.pfs.delivery.model.Road
import com.pfs.delivery.repository.CityRepository
import com.pfs.delivery.repository.RoadRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RouteControllerIntegrationTest {

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var cityRepository: CityRepository

    @Autowired
    private lateinit var roadRepository: RoadRepository

    @BeforeEach
    fun setup() {
        roadRepository.deleteAll()
        cityRepository.deleteAll()

        val jakarta = cityRepository.save(City(name = "Jakarta"))
        val bandung = cityRepository.save(City(name = "Bandung"))
        val semarang = cityRepository.save(City(name = "Semarang"))
        val surabaya = cityRepository.save(City(name = "Surabaya"))

        roadRepository.save(Road(fromCity = jakarta, toCity = bandung, travelTimeMinutes = 180))
        roadRepository.save(Road(fromCity = bandung, toCity = semarang, travelTimeMinutes = 240))
        roadRepository.save(Road(fromCity = semarang, toCity = surabaya, travelTimeMinutes = 210))
    }

    @Test
    fun `should find fastest route`() {
        val request = mapOf(
            "sourceCity" to "Jakarta",
            "destinationCity" to "Surabaya"
        )

        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val entity = HttpEntity(request, headers)

        val response = restTemplate.postForEntity("/routes/fastest", entity, Map::class.java)

        assertEquals(200, response.statusCode.value())
        val body = response.body!!
        assertEquals(630, body["totalTravelTimeMinutes"])
        assertNotNull(body["pathCities"])
        assertNotNull(body["pathRoads"])
    }

    @Test
    fun `should return error when city not found`() {
        val request = mapOf(
            "sourceCity" to "Tokyo",
            "destinationCity" to "Surabaya"
        )

        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val entity = HttpEntity(request, headers)

        val response = restTemplate.postForEntity("/routes/fastest", entity, Map::class.java)

        assertEquals(404, response.statusCode.value())
    }

    @Test
    fun `should return error when no route exists`() {
        cityRepository.save(City(name = "Tokyo"))

        val request = mapOf(
            "sourceCity" to "Jakarta",
            "destinationCity" to "Tokyo"
        )

        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val entity = HttpEntity(request, headers)

        val response = restTemplate.postForEntity("/routes/fastest", entity, Map::class.java)

        assertEquals(404, response.statusCode.value())
    }
}