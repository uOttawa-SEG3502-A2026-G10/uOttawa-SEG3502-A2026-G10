package seg3x02.carhms.infrastructure.persistence.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "hikes")
class HikeEntity(
    @Id @Column(length = 100) var id: String,
    @Column(nullable = false, length = 320) var organizer: String,
    @Column(name = "trail_id", nullable = false, length = 100) var trailId: String,
    @Column(nullable = false, columnDefinition = "text") var details: String,
    @Column(nullable = false, columnDefinition = "text") var history: String
)
