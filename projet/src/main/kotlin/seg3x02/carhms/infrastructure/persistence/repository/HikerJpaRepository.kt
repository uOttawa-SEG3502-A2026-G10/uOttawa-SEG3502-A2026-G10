package seg3x02.carhms.infrastructure.persistence.repository

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import jakarta.persistence.EntityManager
import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository
import seg3x02.carhms.domain.Email
import seg3x02.carhms.domain.hikersorganizers.Certification
import seg3x02.carhms.domain.hikersorganizers.Hiker
import seg3x02.carhms.domain.hikersorganizers.HikerRepository
import seg3x02.carhms.domain.hikersorganizers.MembershipStatus
import seg3x02.carhms.infrastructure.persistence.entities.HikerEntity

interface HikerJpaRepository : CrudRepository<HikerEntity, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select h from HikerEntity h where h.email = :email")
    fun findForUpdate(email: String): HikerEntity?
}

@Repository
class JpaHikers(
    private val hikers: HikerJpaRepository,
    private val entityManager: EntityManager,
    private val json: ObjectMapper
) : HikerRepository {
    override fun find(email: Email) = hikers.findByIdOrNull(email.value)?.toDomain()

    override fun findForUpdate(email: Email) = hikers.findForUpdate(email.value)?.toDomain()

    override fun add(hiker: Hiker) {
        // An invitation creates an account; concurrent registration must not merge into an existing row.
        entityManager.persist(HikerEntity(
            hiker.email.value, hiker.passwordHash, json.writeValueAsString(hiker.profile),
            json.writeValueAsString(hiker.waiver), hiker.membership.name,
            hiker.certification?.let(json::writeValueAsString)
        ))
    }

    override fun save(hiker: Hiker) {
        val entity = checkNotNull(hikers.findByIdOrNull(hiker.email.value))
        entity.profile = json.writeValueAsString(hiker.profile)
        entity.membership = hiker.membership.name
        entity.certification = hiker.certification?.let(json::writeValueAsString)
    }

    private fun HikerEntity.toDomain() = Hiker(
        Email.of(email), passwordHash, json.readValue(profile), json.readValue(waiver),
        MembershipStatus.valueOf(membership), certification?.let { json.readValue<Certification>(it) }
    )
}
