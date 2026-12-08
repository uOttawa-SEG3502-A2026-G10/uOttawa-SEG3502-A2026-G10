package seg3x02.carhms.application.usecases.implementation

import seg3x02.carhms.application.dtos.queries.BrowseHikesQuery
import seg3x02.carhms.application.dtos.queries.BrowseView
import seg3x02.carhms.application.dtos.queries.HikeView
import seg3x02.carhms.domain.Email
import seg3x02.carhms.domain.authentication.Role
import seg3x02.carhms.domain.hikersorganizers.Certification
import seg3x02.carhms.domain.hikersorganizers.HikerProfile
import seg3x02.carhms.domain.hikersorganizers.MembershipStatus
import seg3x02.carhms.domain.hikingevents.Hike
import seg3x02.carhms.domain.hikingevents.HikeStatus
import seg3x02.carhms.domain.registrations.RegistrationStatus
import seg3x02.carhms.domain.trailreports.TrailReportsFacade
import seg3x02.carhms.domain.trailreports.TrailUsage
import seg3x02.carhms.domain.trails.Trail
import java.time.LocalDate

data class TrailView(val id: String, val name: String, val difficulty: String, val departurePoint: String, val geometry: String)
data class ProfileView(val email: String, val profile: HikerProfile, val membership: String, val certification: Certification?)
data class RegistrationView(val hike: HikeView, val status: String, val waitlistPosition: Int?)
data class SessionInfo(val email: String? = null, val admin: Boolean = false, val organizer: Boolean = false)

class ReadModels(
    private val env: UseCaseHelpers,
    private val reports: TrailReportsFacade,
    private val browseHikes: BrowseHikesImpl
) {
    fun browse(query: BrowseHikesQuery): BrowseView = env.transactions.run {
        val result = browseHikes.view(query)
        if (result.hikes.isEmpty()) return@run BrowseView(emptyList(), result.recommendedHikeIds)
        val hikes = env.hikes.all().associateBy { it.id.value }
        val views = result.hikes.mapNotNull { summary ->
            hikes[summary.id]?.let { hike ->
                val trail = env.trails.get(hike.details.trailId)
                hikeView(hike, trail, summary.organizerName, summary.remainingPlaces)
            }
        }
        BrowseView(views, result.recommendedHikeIds)
    }

    fun session(): SessionInfo = env.transactions.run {
        val principal = env.users.current() ?: return@run SessionInfo()
        val email = principal.email ?: return@run SessionInfo()
        if (principal.isAdmin()) return@run SessionInfo(email.value, admin = true)
        val hiker = env.hikers.get(email)
        val organizer = hiker.membership == MembershipStatus.ACTIVE && hiker.certification?.validOn(env.today()) == true
        SessionInfo(email.value, organizer = organizer)
    }

    fun trails(): List<TrailView> = env.transactions.run {
        env.trails.all().filter { it.hikingPermitted }.map {
            TrailView(it.id, it.name, it.difficulty.difficultyName(), it.departurePoint, it.geometry)
        }
    }

    fun fullHikes(): List<HikeView> = env.transactions.run {
        val now = env.clock.instant()
        env.hikes.all().filter { it.status == HikeStatus.COMPLETE && now < it.details.registrationDeadline }
            .map { summary(it) }.sortedBy { it.startsAt }
    }

    fun managedHikes(): List<HikeView> = env.transactions.run {
        val principal = requireNotNull(env.users.current())
        env.hikes.all().filter { principal.isAdmin() || it.organizerEmail == principal.email }
            .map { summary(it) }.sortedBy { it.startsAt }
    }

    fun registrations(): List<RegistrationView> = env.transactions.run {
        val principal = requireNotNull(env.users.current())
        require(Role.HIKER in principal.roles)
        env.hikes.all().flatMap { hike ->
            env.registrations.all(hike.id).filter { it.hikerEmail == principal.email }.map {
                val position = if (it.status == RegistrationStatus.WAITLISTED) env.registrations.position(it) else null
                RegistrationView(summary(hike), it.status.name, position)
            }
        }
    }

    fun profile(email: String): ProfileView = env.transactions.run {
        val target = Email.of(email)
        env.authorization.requireSelfOrAdmin(env.users.current(), target)
        val hiker = env.hikers.get(target)
        ProfileView(target.value, hiker.profile, hiker.membership.name, hiker.certification)
    }

    fun usage(trailId: String, from: LocalDate, to: LocalDate): TrailUsage = env.transactions.run {
        env.authorization.requireAdmin(env.users.current())
        require(from <= to) { "End date must be on or after start date" }
        env.trails.get(trailId)
        reports.usage(trailId, from, to)
    }

    private fun summary(hike: Hike) = hikeView(
        hike,
        env.trails.get(hike.details.trailId),
        env.hikers.get(hike.organizerEmail).profile.names,
        hike.details.capacity - env.registrations.confirmed(hike.id).size
    )

    private fun hikeView(hike: Hike, trail: Trail, organizerName: String, remainingPlaces: Int) = HikeView(
        hike.id.value, hike.details.title, trail.name, hike.date, trail.difficulty.difficultyName(),
        organizerName, remainingPlaces, hike.details.description, hike.details.startsAt, hike.details.durationMinutes,
        hike.details.registrationDeadline, hike.status.name, trail.id, trail.departurePoint, trail.geometry,
        hike.details.meetingPoint
    )
}

class AggregateTrailReports(private val env: UseCaseHelpers) : TrailReportsFacade {
    override fun usage(trailId: String, from: LocalDate, to: LocalDate): TrailUsage {
        val hikes = env.hikes.all().filter { it.details.trailId == trailId && it.date in from..to }
        val notCancelled = hikes.filter { it.status != HikeStatus.CANCELLED }
        return TrailUsage(hikes.size, notCancelled.sumOf { env.registrations.confirmed(it.id).size }, hikes.size - notCancelled.size)
    }
}
