package seg3x02.carhms.infrastructure.jobs

import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import seg3x02.carhms.application.dtos.queries.CloseHikeQuery
import seg3x02.carhms.application.dtos.queries.SendHikeReminderQuery
import seg3x02.carhms.application.usecases.CloseHike
import seg3x02.carhms.application.usecases.SendHikeReminder
import seg3x02.carhms.application.usecases.implementation.ClosingCandidates
import seg3x02.carhms.application.usecases.implementation.UseCaseHelpers
import seg3x02.carhms.domain.ClubTime.Companion.CLUB_ZONE
import seg3x02.carhms.infrastructure.security.SpringUserContext
import java.util.Date

@Component
class HikeJobs(
    private val env: UseCaseHelpers,
    private val users: SpringUserContext,
    private val close: CloseHike,
    private val remind: SendHikeReminder
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val candidates = ClosingCandidates(env)

    @Synchronized
    fun closeDue(): Int = users.asSystem {
        val evaluatedAt = env.clock.instant()
        candidates.due(evaluatedAt).count { id ->
            runCatching { close.execute(CloseHikeQuery(id, Date.from(evaluatedAt))) }
                .onFailure { log.error("A hike closure failed", it) }.isSuccess
        }
    }

    @Synchronized
    fun sendTomorrow(hikeId: String? = null) = users.asSystem {
        val tomorrow = env.today().plusDays(1).atStartOfDay(CLUB_ZONE).toInstant()
        remind.execute(SendHikeReminderQuery(Date.from(tomorrow), hikeId))
    }
}

@Configuration
@EnableScheduling
@ConditionalOnProperty(name = ["carhms.jobs.enabled"], havingValue = "true", matchIfMissing = true)
class HikeSchedule(private val jobs: HikeJobs) {
    @Scheduled(fixedDelayString = "\${carhms.jobs.close-delay-ms}", initialDelayString = "\${carhms.jobs.close-initial-ms}")
    fun closeDue() { jobs.closeDue() }

    @Scheduled(cron = "\${carhms.jobs.reminder-cron}", zone = "America/Toronto")
    fun remindTomorrow() { jobs.sendTomorrow() }
}

