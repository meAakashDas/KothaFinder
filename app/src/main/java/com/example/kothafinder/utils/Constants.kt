package com.example.kothafinder.utils

object DbNodes {
    const val USERS = "users"
    const val ROOMS = "rooms"
    const val SAVED_ROOMS = "saved_rooms"
    const val INQUIRIES = "inquiries"
}

object UserRoles {
    const val SEEKER = "seeker"
    const val OWNER = "owner"
    const val ADMIN = "admin"
}

object RoomStatus {
    const val PENDING = "pending"
    const val APPROVED = "approved"
    const val REJECTED = "rejected"
}

object InquiryStatus {
    const val PENDING = "pending"
    const val ACCEPTED = "accepted"
    const val DECLINED = "declined"
}

object IntentKeys {
    const val ROOM_ID = "room_id"
    const val INITIAL_AREA = "initial_area"
    const val START_TAB = "start_tab"
}

val KATHMANDU_AREAS = listOf(
    "New Baneshwor",
    "Koteshwor",
    "Lalitpur (Patan)",
    "Balkhu",
    "Chabahil",
    "Putalisadak",
    "Maitidevi",
    "Kalanki",
    "Boudha",
    "Lazimpat",
    "Thamel",
    "Maharajgunj",
    "Satdobato",
    "Bhaktapur"
)

val QUICK_PICK_AREAS = listOf(
    "New Baneshwor",
    "Koteshwor",
    "Lalitpur (Patan)",
    "Putalisadak",
    "Chabahil",
    "Balkhu",
    "Boudha"
)

val ROOM_TYPES = listOf(
    "Single Room",
    "Shared Room",
    "1BHK",
    "2BHK",
    "Flat"
)

val WATER_SUPPLY_OPTIONS = listOf(
    "24/7",
    "Scheduled",
    "Tanker/Limited"
)

val PARKING_OPTIONS = listOf(
    "None",
    "Bike",
    "Car",
    "Bike & Car"
)

val SORT_OPTIONS = listOf(
    "Newest",
    "Rent: Low to High",
    "Rent: High to Low"
)

val STAY_MONTH_OPTIONS = listOf(1, 3, 6, 12)
