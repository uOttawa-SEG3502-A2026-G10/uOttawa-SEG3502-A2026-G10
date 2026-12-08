package seg3x02.carhms.infrastructure.web.controller

import org.springframework.web.bind.annotation.*
import seg3x02.carhms.application.dtos.queries.UpdateHikerQuery
import seg3x02.carhms.application.usecases.UpdateHiker
import seg3x02.carhms.application.usecases.implementation.ReadModels
import seg3x02.carhms.infrastructure.web.representation.MembershipForm
import java.time.LocalDate

@RestController
@RequestMapping("/api/admin")
class AdminController(private val update: UpdateHiker, private val read: ReadModels) {
    @GetMapping("/hikers/{email}")
    fun hiker(@PathVariable email: String) = read.profile(email)

    @PatchMapping("/hikers/{email}")
    fun updateMembership(@PathVariable email: String, @RequestBody form: MembershipForm) {
        update.execute(UpdateHikerQuery(email, membershipStatus = form.membershipStatus, certificateNumber = form.certificateNumber,
            certificateIssueDate = form.certificateIssueDate?.clubDate(), certificateExpiryDate = form.certificateExpiryDate?.clubDate(),
            organizerLevel = form.organizerLevel))
    }

    @GetMapping("/trail-usage")
    fun usage(@RequestParam trailId: String, @RequestParam from: LocalDate, @RequestParam to: LocalDate) =
        read.usage(trailId, from, to)
}
