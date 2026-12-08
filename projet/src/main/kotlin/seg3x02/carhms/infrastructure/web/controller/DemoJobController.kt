package seg3x02.carhms.infrastructure.web.controller

import org.springframework.context.annotation.Profile
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import seg3x02.carhms.infrastructure.jobs.HikeJobs

@RestController
@Profile("demo")
@RequestMapping("/api/admin/jobs")
class DemoJobController(private val jobs: HikeJobs) {
    @PostMapping("/close")
    fun close() = mapOf("processed" to jobs.closeDue())

    @PostMapping("/reminders")
    fun reminders(@RequestParam(required = false) hikeId: String?) {
        jobs.sendTomorrow(hikeId)
    }
}
