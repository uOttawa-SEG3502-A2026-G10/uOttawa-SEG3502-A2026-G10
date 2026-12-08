package seg3x02.carhms.infrastructure.persistence.repository

import org.springframework.data.repository.CrudRepository
import seg3x02.carhms.infrastructure.persistence.entities.AdministratorEntity

interface AdministratorRepository : CrudRepository<AdministratorEntity, String>
