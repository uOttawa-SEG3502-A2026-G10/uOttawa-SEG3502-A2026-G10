package seg3x02.carhms.infrastructure.web.controller

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import seg3x02.carhms.application.dtos.queries.RegisterHikerQuery
import seg3x02.carhms.application.dtos.queries.UpdateHikerQuery
import seg3x02.carhms.application.usecases.RegisterHiker
import seg3x02.carhms.application.usecases.UpdateHiker
import seg3x02.carhms.application.usecases.implementation.ReadModels
import seg3x02.carhms.infrastructure.web.representation.ProfileForm
import seg3x02.carhms.infrastructure.web.representation.RegistrationForm
import java.security.Principal

@RestController
@RequestMapping("/api")
class HikersController(private val register: RegisterHiker, private val update: UpdateHiker, private val read: ReadModels) {
    @PostMapping("/hikers")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@RequestBody form: RegistrationForm) = register.execute(RegisterHikerQuery(
        form.invitationCode, form.email, form.password, form.names, form.phoneNumber, form.homeAddress,
        form.dateOfBirth.clubDate(), form.emergencyContactName, form.emergencyContactPhone, form.skillLevel,
        form.waiverAccepted, form.guardianName, form.guardianWaiverAccepted
    ))

    @GetMapping("/me/profile")
    fun profile(principal: Principal) = read.profile(principal.name)

    @PutMapping("/me/profile")
    fun updateProfile(@RequestBody form: ProfileForm, principal: Principal) {
        update.execute(UpdateHikerQuery(principal.name, form.names, form.phoneNumber, form.homeAddress,
            form.dateOfBirth.clubDate(), form.emergencyContactName, form.emergencyContactPhone, form.skillLevel))
    }
}
