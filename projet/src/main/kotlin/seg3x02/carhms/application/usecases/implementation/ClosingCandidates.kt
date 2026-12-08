package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.domain.hikingevents.HikeStatus
import java.time.Instant

class ClosingCandidates(private val env: UseCaseHelpers) {
    fun due(at: Instant) = env.transactions.run {
        env.authorization.requireSystem(env.users.current())
        env.hikes.all().filter {
            it.status in setOf(HikeStatus.OPEN, HikeStatus.COMPLETE) && it.details.registrationDeadline <= at
        }.map { it.id.value }
    }
}
