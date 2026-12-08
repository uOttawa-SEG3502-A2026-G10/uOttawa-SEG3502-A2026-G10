package seg3x02.carhms.infrastructure.persistence.repository

import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import seg3x02.carhms.domain.Email
import seg3x02.carhms.domain.HikeId
import seg3x02.carhms.domain.registrations.Registration
import seg3x02.carhms.domain.registrations.RegistrationRepository
import seg3x02.carhms.domain.registrations.RegistrationStatus
import seg3x02.carhms.infrastructure.persistence.entities.RegistrationEntity

interface RegistrationJpaRepository : CrudRepository<RegistrationEntity, String> {
    fun findByHikeIdOrderByRegisteredAtAscSequenceNoAsc(hikeId: String): List<RegistrationEntity>
}

@Repository
class JpaRegistrations(private val registrations: RegistrationJpaRepository) : RegistrationRepository {
    override fun forHike(hikeId: HikeId) = registrations.findByHikeIdOrderByRegisteredAtAscSequenceNoAsc(hikeId.value)
        .map { Registration(it.id, hikeId, Email.of(it.hiker), it.registeredAt, RegistrationStatus.valueOf(it.status)) }

    override fun save(registration: Registration) {
        val hiker = registration.hikerEmail.value
        val active = hiker.takeUnless { registration.status == RegistrationStatus.CANCELLED }
        registrations.save(RegistrationEntity(registration.id, registration.hikeId.value, hiker,
            registration.registeredAt, registration.status.name, active))
    }
}
