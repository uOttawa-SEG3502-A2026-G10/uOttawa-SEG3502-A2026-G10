package seg3x02.carhms.infrastructure.persistence.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "notifications")
class NotificationEntity(
    @Id @Column(length = 100) var id: String,
    @Column(name = "hike_id", nullable = false, length = 100) var hikeId: String,
    @Column(nullable = false, length = 320) var recipient: String,
    @Column(nullable = false, length = 200) var kind: String,
    @Column(nullable = false, columnDefinition = "text") var subject: String,
    @Column(nullable = false, columnDefinition = "text") var body: String,
    @Column(name = "created_at", nullable = false) var createdAt: Instant,
    @Column(nullable = false, length = 20) var status: String,
    @Column(columnDefinition = "text") var failure: String?
)
