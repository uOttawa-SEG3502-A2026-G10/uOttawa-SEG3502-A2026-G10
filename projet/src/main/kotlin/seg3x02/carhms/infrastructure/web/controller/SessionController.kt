package seg3x02.carhms.infrastructure.web.controller

import org.springframework.beans.factory.annotation.Value
import org.springframework.core.env.Environment
import org.springframework.core.env.Profiles
import org.springframework.http.CacheControl
import org.springframework.http.ResponseEntity
import org.springframework.security.web.csrf.CsrfToken
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import seg3x02.carhms.application.usecases.implementation.ReadModels
import seg3x02.carhms.infrastructure.web.representation.SessionRepresentation

@RestController
@RequestMapping("/api/session")
class SessionController(
    private val read: ReadModels,
    private val environment: Environment,
    @Value("\${carhms.demo.mail-url}") private val mailUrl: String
) {
    @GetMapping
    fun session(csrfToken: CsrfToken): ResponseEntity<SessionRepresentation> {
        // Materialize the cookie for the client's next state-changing request.
        csrfToken.token
        val account = read.session()
        val demo = environment.acceptsProfiles(Profiles.of("demo"))
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(SessionRepresentation(account.email, account.admin, account.organizer, demo, mailUrl.takeIf { demo && account.admin }))
    }
}
