package seg3x02.carhms.domain.hikersorganizers

import seg3x02.carhms.domain.Email

interface HikerRepository {
    fun find(email: Email): Hiker?
    fun findForUpdate(email: Email): Hiker? = find(email)
    fun save(hiker: Hiker)
    fun add(hiker: Hiker) = save(hiker)
}
