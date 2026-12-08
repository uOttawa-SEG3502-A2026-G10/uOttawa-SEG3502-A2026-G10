package seg3x02.carhms.infrastructure.web.controller

import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class ControllerExceptionHandler {
    @ExceptionHandler(IllegalArgumentException::class)
    fun validation(error: IllegalArgumentException): ProblemDetail {
        val message = error.message ?: "Invalid value"
        val status = if (message == "Not authorized to cancel this hike") HttpStatus.FORBIDDEN else HttpStatus.BAD_REQUEST
        return ProblemDetail.forStatusAndDetail(status, message)
    }

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun conflict() = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Duplicate or conflicting data")
}
