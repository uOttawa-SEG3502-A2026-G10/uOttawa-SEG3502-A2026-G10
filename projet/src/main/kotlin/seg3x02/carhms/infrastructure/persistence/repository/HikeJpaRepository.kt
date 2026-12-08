package seg3x02.carhms.infrastructure.persistence.repository

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import seg3x02.carhms.domain.Email
import seg3x02.carhms.domain.HikeId
import seg3x02.carhms.domain.hikingevents.Hike
import seg3x02.carhms.domain.hikingevents.HikeRepository
import seg3x02.carhms.domain.hikingevents.LifecycleEntry
import seg3x02.carhms.infrastructure.persistence.entities.HikeEntity

interface HikeJpaRepository : CrudRepository<HikeEntity, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select h from HikeEntity h where h.id = :id")
    fun findForUpdate(id: String): HikeEntity?

    fun findAllByOrderByIdAsc(): List<HikeEntity>
}

@Repository
class JpaHikes(private val hikes: HikeJpaRepository, private val json: ObjectMapper) : HikeRepository {
    override fun find(id: HikeId) = hikes.findForUpdate(id.value)?.toDomain()

    override fun all() = hikes.findAllByOrderByIdAsc().map { it.toDomain() }

    override fun save(hike: Hike) {
        hikes.save(HikeEntity(hike.id.value, hike.organizerEmail.value, hike.details.trailId,
            json.writeValueAsString(hike.details), json.writeValueAsString(hike.history)))
    }

    private fun HikeEntity.toDomain(): Hike {
        val entries = json.readValue<List<LifecycleEntry>>(history)
        return Hike(HikeId(id), Email.of(organizer), json.readValue(details), entries.first().at, entries)
    }
}
