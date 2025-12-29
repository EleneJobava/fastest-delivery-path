package com.pfs.delivery.dto

data class RouteResponse(
    val pathCities: List<String>,
    val pathRoads: List<RoadInfo>,
    val totalTravelTimeMinutes: Int
)

data class RoadInfo(
    val fromCity: String,
    val toCity: String,
    val travelTimeMinutes: Int
)