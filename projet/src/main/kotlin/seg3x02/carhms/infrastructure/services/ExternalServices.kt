package seg3x02.carhms.infrastructure.services

import com.fasterxml.jackson.databind.JsonNode
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.client.JdkClientHttpRequestFactory
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import seg3x02.carhms.application.services.EmailService
import seg3x02.carhms.application.services.Forecast
import seg3x02.carhms.application.services.WeatherService
import seg3x02.carhms.domain.notifications.Notification
import java.net.http.HttpClient
import java.time.Duration
import java.time.LocalDate

@Component
class SmtpEmail(private val sender: JavaMailSender, @Value("\${carhms.mail.from}") private val from: String) :
    EmailService {
    override fun send(notification: Notification) {
        sender.send(SimpleMailMessage().apply {
            setFrom(this@SmtpEmail.from)
            setTo(notification.recipient.value)
            subject = notification.subject
            text = notification.body
        })
    }
}

@Component
class OpenMeteo(
    @Value("\${carhms.weather.base-url}") baseUrl: String
) : WeatherService {
    private val log = LoggerFactory.getLogger(javaClass)
    private val requestFactory = JdkClientHttpRequestFactory(
        HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build()
    ).apply { setReadTimeout(Duration.ofSeconds(4)) }
    private val client = RestClient.builder().baseUrl(baseUrl).requestFactory(requestFactory).build()

    override fun forecast(departurePoint: String, date: LocalDate): Forecast? {
        val location = departureLocations[departurePoint] ?: return null
        return runCatching {
            val daily = client.get().uri { uri ->
                uri.path("/v1/forecast")
                    .queryParam("latitude", location.first).queryParam("longitude", location.second)
                    .queryParam("daily", "rain_sum", "showers_sum", "snowfall_sum")
                    .queryParam("timezone", "America/Toronto")
                    .queryParam("start_date", date).queryParam("end_date", date).build()
            }.retrieve().body(JsonNode::class.java)?.path("daily") ?: return null
            if (daily.path("time").path(0).asText() != date.toString()) return null
            val precipitation = listOf("rain_sum", "showers_sum", "snowfall_sum").map { daily.path(it).path(0) }
            if (precipitation.any { !it.isNumber }) return null
            Forecast(precipitation[0].asDouble() > 0 || precipitation[1].asDouble() > 0, precipitation[2].asDouble() > 0)
        }.onFailure { log.warn("Forecast unavailable; continuing without a weather warning") }.getOrNull()
    }

    private val departureLocations = mapOf(
        "Centre des visiteurs" to (45.5039 to -75.8113),
        "Stationnement P3" to (45.4399 to -75.7622),
        "Stationnement P6" to (45.4787 to -75.8474)
    )
}
