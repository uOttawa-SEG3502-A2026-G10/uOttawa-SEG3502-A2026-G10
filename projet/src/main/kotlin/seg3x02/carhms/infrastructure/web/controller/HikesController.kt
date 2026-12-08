package seg3x02.carhms.infrastructure.web.controller

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import seg3x02.carhms.application.dtos.queries.BrowseHikesQuery
import seg3x02.carhms.application.dtos.queries.CancelHikeQuery
import seg3x02.carhms.application.dtos.queries.CancelSignUpQuery
import seg3x02.carhms.application.dtos.queries.CreateHikeQuery
import seg3x02.carhms.application.dtos.queries.SignUpForHikeQuery
import seg3x02.carhms.application.usecases.CancelHike
import seg3x02.carhms.application.usecases.CancelSignUp
import seg3x02.carhms.application.usecases.CreateHike
import seg3x02.carhms.application.usecases.SignUpForHike
import seg3x02.carhms.application.usecases.implementation.ReadModels
import seg3x02.carhms.infrastructure.web.representation.CancellationForm
import seg3x02.carhms.infrastructure.web.representation.HikeForm
import java.security.Principal
import java.time.LocalDate

@RestController
@RequestMapping("/api")
class HikesController(
    private val read: ReadModels,
    private val create: CreateHike,
    private val signUp: SignUpForHike,
    private val withdraw: CancelSignUp,
    private val cancel: CancelHike
) {
    @GetMapping("/hikes")
    fun hikes(@RequestParam(required = false) trailName: String?, @RequestParam(required = false) date: LocalDate?,
        @RequestParam(required = false) difficulty: String?) =
        read.browse(BrowseHikesQuery(trailName, date?.clubDate(), difficulty))

    @GetMapping("/hikes/full")
    fun full() = read.fullHikes()

    @GetMapping("/trails")
    fun trails() = read.trails()

    @PostMapping("/hikes")
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@RequestBody form: HikeForm, principal: Principal) = create.execute(CreateHikeQuery(
        principal.name, form.title, form.description, form.trailId, form.date.clubDate(),
        form.date.atTime(form.startTime).clubDate(), form.durationMinutes, form.registrationDeadline.clubDate(),
        form.capacity, form.meetingPoint
    ))

    @PostMapping("/hikes/{id}/registrations")
    @ResponseStatus(HttpStatus.CREATED)
    fun signUp(@PathVariable id: String, principal: Principal) = signUp.execute(SignUpForHikeQuery(principal.name, id))

    @DeleteMapping("/hikes/{id}/registrations")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun withdraw(@PathVariable id: String, principal: Principal) = withdraw.execute(CancelSignUpQuery(principal.name, id))

    @GetMapping("/me/registrations")
    fun registrations() = read.registrations()

    @GetMapping("/managed-hikes")
    fun managed() = read.managedHikes()

    @PostMapping("/hikes/{id}/cancellation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun cancel(@PathVariable id: String, @RequestBody form: CancellationForm, principal: Principal) =
        cancel.execute(CancelHikeQuery(principal.name, id, form.reason))
}
