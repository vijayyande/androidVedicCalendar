package app.vedic.panchang.core

object Cities {
    private const val IST = "Asia/Kolkata"

    val all: List<Location> = listOf(
        Location("delhi", "New Delhi", 28.6139, 77.2090, IST),
        Location("mumbai", "Mumbai", 19.0760, 72.8777, IST),
        Location("kolkata", "Kolkata", 22.5726, 88.3639, IST),
        Location("chennai", "Chennai", 13.0827, 80.2707, IST),
        Location("bengaluru", "Bengaluru", 12.9716, 77.5946, IST),
        Location("hyderabad", "Hyderabad", 17.3850, 78.4867, IST),
        Location("ahmedabad", "Ahmedabad", 23.0225, 72.5714, IST),
        Location("pune", "Pune", 18.5204, 73.8567, IST),
        Location("jaipur", "Jaipur", 26.9124, 75.7873, IST),
        Location("lucknow", "Lucknow", 26.8467, 80.9462, IST),
        Location("varanasi", "Varanasi", 25.3176, 82.9739, IST),
        Location("ujjain", "Ujjain", 23.1765, 75.7885, IST),
        Location("patna", "Patna", 25.5941, 85.1376, IST),
        Location("bhopal", "Bhopal", 23.2599, 77.4126, IST),
        Location("chandigarh", "Chandigarh", 30.7333, 76.7794, IST),
        Location("amritsar", "Amritsar", 31.6340, 74.8723, IST),
        Location("guwahati", "Guwahati", 26.1445, 91.7362, IST),
        Location("bhubaneswar", "Bhubaneswar", 20.2961, 85.8245, IST),
        Location("nagpur", "Nagpur", 21.1458, 79.0882, IST),
        Location("tirupati", "Tirupati", 13.6288, 79.4192, IST),
        Location("madurai", "Madurai", 9.9252, 78.1198, IST),
        Location("kochi", "Kochi", 9.9312, 76.2673, IST),
        Location("tvm", "Thiruvananthapuram", 8.5241, 76.9366, IST),
        Location("kathmandu", "Kathmandu", 27.7172, 85.3240, "Asia/Kathmandu"),
        Location("colombo", "Colombo", 6.9271, 79.8612, "Asia/Colombo"),
        Location("dubai", "Dubai", 25.2048, 55.2708, "Asia/Dubai"),
        Location("singapore", "Singapore", 1.3521, 103.8198, "Asia/Singapore"),
        Location("london", "London", 51.5072, -0.1276, "Europe/London"),
        Location("newyork", "New York", 40.7128, -74.0060, "America/New_York"),
        Location("sanfrancisco", "San Francisco", 37.7749, -122.4194, "America/Los_Angeles"),
        Location("toronto", "Toronto", 43.6532, -79.3832, "America/Toronto"),
        Location("sydney", "Sydney", -33.8688, 151.2093, "Australia/Sydney"),
    )

    fun byId(id: String?): Location = all.firstOrNull { it.id == id } ?: all[0]
}
