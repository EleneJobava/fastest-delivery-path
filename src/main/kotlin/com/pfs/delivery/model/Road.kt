package com.pfs.delivery.model

import jakarta.persistence.*

@Entity
@Table(name = "roads")
data class Road(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne
    @JoinColumn(name = "from_city_id", nullable = false)
    val fromCity: City,

    @ManyToOne
    @JoinColumn(name = "to_city_id", nullable = false)
    val toCity: City,

    @Column(nullable = false)
    val travelTimeMinutes: Int
)