package seg3x02.carhms.infrastructure.persistence

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Profile
import org.springframework.core.annotation.Order
import org.springframework.core.io.ClassPathResource
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import seg3x02.carhms.application.services.TransactionRunner
import seg3x02.carhms.domain.ClubTime.Companion.CLUB_ZONE
import seg3x02.carhms.domain.Email
import seg3x02.carhms.domain.HikeId
import seg3x02.carhms.domain.Level
import seg3x02.carhms.domain.hikersorganizers.*
import seg3x02.carhms.domain.hikingevents.Hike
import seg3x02.carhms.domain.hikingevents.HikeDetails
import seg3x02.carhms.domain.hikingevents.HikeRepository
import seg3x02.carhms.domain.hikingevents.MeetingPoint
import seg3x02.carhms.domain.registrations.Registration
import seg3x02.carhms.domain.registrations.RegistrationRepository
import seg3x02.carhms.domain.registrations.RegistrationStatus
import seg3x02.carhms.domain.trails.OpeningSeason
import seg3x02.carhms.domain.trails.Trail
import seg3x02.carhms.infrastructure.persistence.entities.AdministratorEntity
import seg3x02.carhms.infrastructure.persistence.entities.InvitationEntity
import seg3x02.carhms.infrastructure.persistence.repository.AdministratorRepository
import seg3x02.carhms.infrastructure.persistence.repository.InvitationJpaRepository
import seg3x02.carhms.infrastructure.persistence.repository.JpaTrails
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.temporal.ChronoUnit

// This initialises the DB with some demo data

@Component
@Order(0)
class NccSnapshot(private val trails: JpaTrails, private val json: ObjectMapper, private val transactions: TransactionRunner) :
    ApplicationRunner {
    override fun run(args: ApplicationArguments) {
        val features = ClassPathResource("ncc/trails.geojson").inputStream.use { json.readTree(it) }.path("features")
        transactions.run {
            importTrail(features, "pionniers", "Sentier des Pionniers", "Pioneers", Level.BEGINNER, "Stationnement P3")
            importTrail(features, "sucrerie", "Sentier de la Sucrerie", "Sugarbush", Level.BEGINNER, "Centre des visiteurs")
            importTrail(features, "lauriault", "Sentier Lauriault", "Lauriault", Level.ADVANCED, "Stationnement P6")
        }
    }

    private fun importTrail(features: JsonNode, id: String, name: String, sourceName: String, level: Level, departure: String) {
        val segments = features.filter {
            val properties = it.path("properties")
            properties.path("TRAIL_NAME").asText() == sourceName && properties.path("HIKING").asText() == "Y" &&
                properties.path("SEASON").asText().startsWith("Year-Round")
        }
        if (segments.isEmpty()) {
            check(trails.find(id) != null) { "No published or cached data for NCC trail $id" }
            return
        }
        val collection = json.createObjectNode().put("type", "FeatureCollection")
        collection.putArray("features").addAll(segments)
        val properties = segments.first().path("properties")
        trails.save(Trail(id, name, level, OpeningSeason(), true, departure, "Sentier",
            properties.path("SURFACE").asText(), properties.path("SECTOR").asText(), "Parc de la Gatineau",
            properties.path("PARKING").asText() == "Y", collection.toString()))
    }
}

@Component
@Profile("demo")
@Order(1)
class DemoData(
    private val hikers: HikerRepository,
    private val hikes: HikeRepository,
    private val registrations: RegistrationRepository,
    private val administrators: AdministratorRepository,
    private val invitations: InvitationJpaRepository,
    private val transactions: TransactionRunner,
    private val encoder: PasswordEncoder,
    private val clock: Clock
) : ApplicationRunner {
    override fun run(args: ApplicationArguments) {
        transactions.run seed@{
            if (hikers.find(organizer) != null) return@seed
            val now = clock.instant().truncatedTo(ChronoUnit.SECONDS)
            val today = LocalDate.now(clock.withZone(CLUB_ZONE))
            val tomorrow = today.plusDays(1).atTime(14, 0).atZone(CLUB_ZONE).toInstant()
            val admin = Email.of("admin@cairn.example")
            val hiker = Email.of("randonneur@cairn.example")
            val other = Email.of("randonneur2@cairn.example")
            addAccount(admin, "Administration Cairn", today)
            administrators.save(AdministratorEntity(admin.value))
            addAccount(organizer, "Camille Organisatrice", today,
                Certification("CARHMS-001", today.minusDays(30), today.plusYears(2), Level.EXPERT))
            addAccount(hiker, "Alex Randonnée", today)
            addAccount(other, "Morgan Sentier", today)
            listOf("CAIRN-INVITE-01", "CAIRN-INVITE-02", "CAIRN-INVITE-03", "CAIRN-INVITE-04").forEach {
                invitations.save(InvitationEntity(it, used = false))
            }
            addHike("demo-signup", "Démo · Une place disponible", tomorrow.plus(2, ChronoUnit.DAYS),
                now.plus(1, ChronoUnit.DAYS), now, 1)
            addHike("demo-overdue", "Démo · Fermeture automatique", tomorrow, now.minusSeconds(60), now.minusSeconds(600))
            listOf("demo-weather" to "Démo · Rappel météo", "demo-outage" to "Démo · Rappel en panne météo").forEach { (id, title) ->
                val deadline = minOf(now.plusSeconds(3600), tomorrow.minusSeconds(3600))
                addHike(id, title, tomorrow, deadline, now.minusSeconds(60))
                registrations.save(Registration("$id-registration", HikeId(id), hiker, now, RegistrationStatus.CONFIRMED))
            }
        }
    }

    private fun addAccount(email: Email, name: String, today: LocalDate, certification: Certification? = null) {
        hikers.add(Hiker(email, encoder.encode("Cairn-Demo-2026!"),
            HikerProfile(name, "819-555-0100", "Adresse fictive, Gatineau", today.minusYears(30),
                EmergencyContact("Contact fictif", "819-555-0101"), Level.INTERMEDIATE), Waiver(today, null),
            certification = certification))
    }

    private fun addHike(id: String, title: String, startsAt: Instant, deadline: Instant, created: Instant, capacity: Int = 5) {
        hikes.save(Hike(HikeId(id), organizer, HikeDetails(title, "Randonnée de démonstration CAR-HMS.",
            "sucrerie", startsAt, 90, deadline, capacity, MeetingPoint(45.5039, -75.8113)), created))
    }

    private val organizer = Email.of("organisateur@cairn.example")
}
