package seg3x02.carhms.infrastructure.persistence.repository

import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository
import seg3x02.carhms.domain.hikersorganizers.Invitation
import seg3x02.carhms.domain.hikersorganizers.InvitationRepository
import seg3x02.carhms.infrastructure.persistence.entities.InvitationEntity

interface InvitationJpaRepository : CrudRepository<InvitationEntity, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from InvitationEntity i where i.code = :code")
    fun findForUpdate(code: String): InvitationEntity?
}

@Repository
class JpaInvitations(private val invitations: InvitationJpaRepository) : InvitationRepository {
    override fun find(code: String) = invitations.findForUpdate(code)?.let { Invitation(it.code, it.used) }

    override fun save(invitation: Invitation) {
        checkNotNull(invitations.findByIdOrNull(invitation.code)).used = invitation.used
    }
}
