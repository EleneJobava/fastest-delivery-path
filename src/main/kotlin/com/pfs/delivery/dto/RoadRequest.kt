package com.pfs.delivery.dto

data class RoadRequest(
    val fromCity: String,
    val toCity: String,
    val travelTimeMinutes: Int
)