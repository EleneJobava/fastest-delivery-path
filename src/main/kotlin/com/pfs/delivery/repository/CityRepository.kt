package com.pfs.delivery.repository

import com.pfs.delivery.model.City
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface CityRepository : JpaRepository<City, Long> {
    fun findByNameIgnoreCase(name: String): Optional<City>
    fun existsByNameIgnoreCase(name: String): Boolean
}