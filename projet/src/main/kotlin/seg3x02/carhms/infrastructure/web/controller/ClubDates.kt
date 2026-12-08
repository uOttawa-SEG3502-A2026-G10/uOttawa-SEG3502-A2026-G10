package seg3x02.carhms.infrastructure.web.controller

import seg3x02.carhms.domain.ClubTime.Companion.CLUB_ZONE
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Date

internal fun LocalDate.clubDate(): Date = Date.from(atStartOfDay(CLUB_ZONE).toInstant())
internal fun LocalDateTime.clubDate(): Date = Date.from(atZone(CLUB_ZONE).toInstant())
