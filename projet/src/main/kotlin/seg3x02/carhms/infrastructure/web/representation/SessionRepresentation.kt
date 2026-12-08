package seg3x02.carhms.infrastructure.web.representation

data class SessionRepresentation(
    val email: String?,
    val admin: Boolean,
    val organizer: Boolean,
    val demo: Boolean,
    val mailUrl: String?
)
