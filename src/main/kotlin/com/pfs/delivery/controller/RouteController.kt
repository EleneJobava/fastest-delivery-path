package com.pfs.delivery.controller

import com.pfs.delivery.dto.ErrorResponse
import com.pfs.delivery.dto.RouteRequest
import com.pfs.delivery.dto.RouteResponse
import com.pfs.delivery.service.NoRouteException
import com.pfs.delivery.service.RouteService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/routes")
class RouteController(private val routeService: RouteService) {

    @PostMapping("/fastest")
    fun findFastestRoute(@RequestBody request: RouteRequest): ResponseEntity<Any> {
        return try {
            val result = routeService.findFastestRoute(request.sourceCity, request.destinationCity)
            ResponseEntity.ok(result)
        } catch (e: NoRouteException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponse(e.message ?: "Route not found"))
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse("An error occurred: ${e.message}"))
        }
    }
}