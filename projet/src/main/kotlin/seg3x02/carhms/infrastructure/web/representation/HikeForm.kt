package seg3x02.carhms.infrastructure.web.representation

import seg3x02.carhms.domain.hikingevents.MeetingPoint
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class HikeForm(
    val title: String, val description: String, val trailId: String, val date: LocalDate, val startTime: LocalTime,
    val durationMinutes: Int, val registrationDeadline: LocalDateTime, val capacity: Int, val meetingPoint: MeetingPoint?
)

data class CancellationForm(val reason: String)
