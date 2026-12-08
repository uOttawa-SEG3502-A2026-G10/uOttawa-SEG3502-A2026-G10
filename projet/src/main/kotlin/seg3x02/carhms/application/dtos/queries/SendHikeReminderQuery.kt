package seg3x02.carhms.application.dtos.queries

import java.util.*

data class SendHikeReminderQuery(
    val targetDate: Date,
    val hikeId: String? = null
)
