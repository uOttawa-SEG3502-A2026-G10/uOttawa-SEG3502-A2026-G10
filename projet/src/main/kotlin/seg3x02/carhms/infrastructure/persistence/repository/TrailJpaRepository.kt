package seg3x02.carhms.infrastructure.persistence.repository

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository
import seg3x02.carhms.domain.trails.Trail
import seg3x02.carhms.domain.trails.TrailRepository
import seg3x02.carhms.infrastructure.persistence.entities.TrailEntity

interface TrailJpaRepository : CrudRepository<TrailEntity, String> {
    fun findAllByOrderByIdAsc(): List<TrailEntity>
}

@Repository
class JpaTrails(private val trails: TrailJpaRepository, private val json: ObjectMapper) : TrailRepository {
    override fun find(id: String) = trails.findByIdOrNull(id)?.let { json.readValue<Trail>(it.snapshot) }

    override fun all() = trails.findAllByOrderByIdAsc().map { json.readValue<Trail>(it.snapshot) }

    fun save(trail: Trail) {
        trails.save(TrailEntity(trail.id, json.writeValueAsString(trail)))
    }
}
