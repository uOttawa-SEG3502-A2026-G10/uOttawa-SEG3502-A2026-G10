package seg3x02.carhms.infrastructure.configuration

import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.support.TransactionSynchronization
import org.springframework.transaction.support.TransactionSynchronizationManager
import org.springframework.transaction.support.TransactionTemplate
import seg3x02.carhms.application.services.*
import seg3x02.carhms.application.usecases.implementation.*
import seg3x02.carhms.domain.DomainEvent
import seg3x02.carhms.domain.EventEmitter
import seg3x02.carhms.domain.HikeId
import seg3x02.carhms.domain.hikersorganizers.*
import seg3x02.carhms.domain.hikingevents.*
import seg3x02.carhms.domain.notifications.*
import seg3x02.carhms.domain.registrations.*
import seg3x02.carhms.domain.trails.TrailRepository
import seg3x02.carhms.domain.trails.TrailsFacade
import java.time.Clock
import java.util.UUID

@Configuration
class CairnConfiguration {
    @Bean
    fun clock(): Clock = Clock.systemUTC()

    @Bean
    fun hikerFactory() = object : HikerFactory {
        override fun create(email: seg3x02.carhms.domain.Email, passwordHash: String, profile: HikerProfile, waiver: Waiver) =
            Hiker(email, passwordHash, profile, waiver)
    }

    @Bean
    fun hikeFactory() = object : HikeFactory {
        override fun create(organizer: seg3x02.carhms.domain.Email, details: HikeDetails, at: java.time.Instant) =
            Hike(HikeId(UUID.randomUUID().toString()), organizer, details, at)
    }

    @Bean
    fun registrationFactory() = object : RegistrationFactory {
        override fun create(hikeId: HikeId, hiker: seg3x02.carhms.domain.Email, at: java.time.Instant, status: RegistrationStatus) =
            Registration(UUID.randomUUID().toString(), hikeId, hiker, at, status)
    }

    @Bean
    fun notificationFactory() = object : NotificationFactory {
        override fun create(hikeId: HikeId, recipient: seg3x02.carhms.domain.Email, kind: String, subject: String,
            body: String, at: java.time.Instant) =
            Notification(UUID.randomUUID().toString(), hikeId, recipient, kind, subject, body, at)
    }

    @Bean
    fun passwordHasher(encoder: PasswordEncoder) = object : PasswordHasher {
        override fun hash(password: String) = encoder.encode(password)
    }

    @Bean
    fun transactions(manager: PlatformTransactionManager) = object : TransactionRunner {
        private val template = TransactionTemplate(manager)
        @Suppress("UNCHECKED_CAST")
        override fun <T> run(action: () -> T): T = template.execute { action() } as T
    }

    @Bean
    fun events(publisher: ApplicationEventPublisher) = object : EventEmitter {
        private val log = LoggerFactory.getLogger(EventEmitter::class.java)
        override fun emit(event: DomainEvent) {
            TransactionSynchronizationManager.registerSynchronization(object : TransactionSynchronization {
                override fun afterCommit() {
                    runCatching { publisher.publishEvent(event) }
                        .onFailure { log.warn("Listener failed for committed {} event", event.type) }
                }
            })
        }
    }

    @Bean
    fun useCases(
        hikers: HikerRepository, invitations: InvitationRepository, hikerFactory: HikerFactory,
        hikes: HikeRepository, hikeFactory: HikeFactory,
        registrations: RegistrationRepository, registrationFactory: RegistrationFactory,
        trails: TrailRepository, notifications: NotificationRepository, notificationFactory: NotificationFactory,
        users: UserContext, passwords: PasswordHasher, emails: EmailService, weather: WeatherService,
        events: EventEmitter, transactions: TransactionRunner, clock: Clock
    ) = UseCaseHelpers(HikersFacade(hikers, invitations, hikerFactory), HikesFacade(hikes, hikeFactory),
        RegistrationsFacade(registrations, registrationFactory), TrailsFacade(trails),
        NotificationsFacade(notifications, notificationFactory), users, passwords, emails, weather, events, transactions, clock)

    @Bean fun browse(env: UseCaseHelpers) = BrowseHikesImpl(env)
    @Bean fun register(env: UseCaseHelpers) = RegisterHikerImpl(env)
    @Bean fun update(env: UseCaseHelpers) = UpdateHikerImpl(env)
    @Bean fun create(env: UseCaseHelpers) = CreateHikeImpl(env)
    @Bean fun signUp(env: UseCaseHelpers) = SignUpForHikeImpl(env)
    @Bean fun cancelSignUp(env: UseCaseHelpers) = CancelSignUpImpl(env)
    @Bean fun cancelHike(env: UseCaseHelpers) = CancelHikeImpl(env)
    @Bean fun close(env: UseCaseHelpers) = CloseHikeImpl(env)
    @Bean fun reminder(env: UseCaseHelpers) = SendHikeReminderImpl(env)
    @Bean fun reads(env: UseCaseHelpers, browse: BrowseHikesImpl) = ReadModels(env, AggregateTrailReports(env), browse)
}
