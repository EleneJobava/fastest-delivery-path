package com.pfs.delivery.controller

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

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RoadControllerIntegrationTest {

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
    }

    @Test
    fun `should create single road`() {
        val request = listOf(
            mapOf(
                "fromCity" to "Jakarta",
                "toCity" to "Bandung",
                "travelTimeMinutes" to 180
            )
        )

        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val entity = HttpEntity(request, headers)

        val response = restTemplate.postForEntity("/roads", entity, List::class.java)

        assertEquals(200, response.statusCode.value())
        assertEquals(1, response.body!!.size)
    }

    @Test
    fun `should create multiple roads`() {
        val requests = listOf(
            mapOf("fromCity" to "Jakarta", "toCity" to "Bandung", "travelTimeMinutes" to 180),
            mapOf("fromCity" to "Bandung", "toCity" to "Semarang", "travelTimeMinutes" to 240)
        )

        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val entity = HttpEntity(requests, headers)

        val response = restTemplate.postForEntity("/roads", entity, List::class.java)

        assertEquals(200, response.statusCode.value())
        assertEquals(2, response.body!!.size)
    }
}