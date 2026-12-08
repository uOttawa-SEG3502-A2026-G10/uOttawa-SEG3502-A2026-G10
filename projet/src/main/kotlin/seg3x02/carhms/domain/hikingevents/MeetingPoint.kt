package seg3x02.carhms.domain.hikingevents

data class MeetingPoint(val latitude: Double, val longitude: Double) {
    init {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0) { "Invalid meeting point" }
    }
}
