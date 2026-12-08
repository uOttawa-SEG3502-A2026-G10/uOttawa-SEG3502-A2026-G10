package seg3x02.carhms.infrastructure.persistence.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "trails")
class TrailEntity(
    @Id @Column(length = 100) var id: String,
    @Column(nullable = false, columnDefinition = "text") var snapshot: String
)
