package seg3x02.carhms.infrastructure.persistence.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "invitations")
class InvitationEntity(
    @Id @Column(length = 200) var code: String,
    @Column(nullable = false) var used: Boolean
)
