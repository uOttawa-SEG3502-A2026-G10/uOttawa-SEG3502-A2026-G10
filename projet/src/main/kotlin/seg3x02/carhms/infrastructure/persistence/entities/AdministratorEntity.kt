package seg3x02.carhms.infrastructure.persistence.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "administrators")
class AdministratorEntity(@Id @Column(length = 320) var email: String)
