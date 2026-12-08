package seg3x02.carhms.infrastructure.persistence.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "registrations")
class RegistrationEntity(
    @Id @Column(length = 100) var id: String,
    @Column(name = "hike_id", nullable = false, length = 100) var hikeId: String,
    @Column(nullable = false, length = 320) var hiker: String,
    @Column(name = "registered_at", nullable = false) var registeredAt: Instant,
    @Column(nullable = false, length = 20) var status: String,
    @Column(name = "active_hiker", length = 320) var activeHiker: String?
) {
    // PostgreSQL assigns this tie-breaker on insertion; Hibernate never writes it.
    @Column(name = "sequence_no", insertable = false, updatable = false)
    var sequenceNo: Long? = null
}
