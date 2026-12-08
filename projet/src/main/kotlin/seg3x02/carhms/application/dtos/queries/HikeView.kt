package seg3x02.carhms.application.dtos.queries

import seg3x02.carhms.domain.hikingevents.MeetingPoint
import java.time.Instant
import java.time.LocalDate

/** Fields needed by the web client in addition to the original browse summary. */
data class HikeView(
    val id: String,
    val title: String,
    val trailName: String,
    val date: LocalDate,
    val difficulty: String,
    val organizerName: String,
    val remainingPlaces: Int,
    val description: String,
    val startsAt: Instant,
    val durationMinutes: Int,
    val registrationDeadline: Instant,
    val status: String,
    val trailId: String,
    val departurePoint: String,
    val geometry: String,
    val meetingPoint: MeetingPoint?
)

data class BrowseView(val hikes: List<HikeView>, val recommendedHikeIds: Set<String>)
