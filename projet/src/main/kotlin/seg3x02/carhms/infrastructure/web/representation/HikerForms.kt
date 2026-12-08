package seg3x02.carhms.infrastructure.web.representation

import java.time.LocalDate

data class RegistrationForm(
    val invitationCode: String, val email: String, val password: String, val names: String,
    val phoneNumber: String, val homeAddress: String, val dateOfBirth: LocalDate, val emergencyContactName: String,
    val emergencyContactPhone: String, val skillLevel: String, val waiverAccepted: Boolean = false,
    val guardianName: String? = null, val guardianWaiverAccepted: Boolean = false
)

data class ProfileForm(
    val names: String, val phoneNumber: String, val homeAddress: String, val dateOfBirth: LocalDate,
    val emergencyContactName: String, val emergencyContactPhone: String, val skillLevel: String
)

data class MembershipForm(
    val membershipStatus: String? = null, val certificateNumber: String? = null,
    val certificateIssueDate: LocalDate? = null, val certificateExpiryDate: LocalDate? = null, val organizerLevel: String? = null
)
