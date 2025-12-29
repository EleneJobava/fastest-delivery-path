package com.pfs.delivery.repository

import com.pfs.delivery.model.Road
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface RoadRepository : JpaRepository<Road, Long> {
    fun findAllByFromCityId(cityId: Long): List<Road>
}