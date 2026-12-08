package seg3x02.carhms.infrastructure.persistence.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "hikers")
class HikerEntity(
    @Id @Column(length = 320) var email: String,
    @Column(name = "password_hash", nullable = false) var passwordHash: String,
    @Column(nullable = false, columnDefinition = "text") var profile: String,
    @Column(nullable = false, columnDefinition = "text") var waiver: String,
    @Column(nullable = false, length = 20) var membership: String,
    @Column(columnDefinition = "text") var certification: String?
)
