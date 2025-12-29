package com.pfs.delivery.controller

import com.pfs.delivery.dto.RoadRequest
import com.pfs.delivery.model.Road
import com.pfs.delivery.service.RoadService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/roads")
class RoadController(private val roadService: RoadService) {

    @PostMapping
    fun createRoads(@RequestBody roads: List<RoadRequest>): ResponseEntity<List<Road>> {
        return try {
            val result = roadService.createOrUpdateRoads(roads)
            ResponseEntity.ok(result)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().build()
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build()
        }
    }
}