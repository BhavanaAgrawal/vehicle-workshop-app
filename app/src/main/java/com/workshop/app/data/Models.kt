package com.workshop.app.data

enum class Priority {
    LOW, MEDIUM, HIGH
}

enum class ServiceStatus {
    QUEUED, IN_PROGRESS, READY, DELIVERED
}

enum class CaptureSlot {
    FRONT, BACK, NUMBER_PLATE, DRIVER
}

data class VehicleEntry(
    val id: String,
    val licensePlate: String,
    val makeModel: String,
    val fuelType: String,
    val odometer: String,
    val ownerName: String,
    val ownerPhone: String,
    val ownerEmail: String,
    val issueDescription: String,
    val priority: Priority,
    val assignedMechanic: String,
    val scheduledDate: String,
    var status: ServiceStatus,
    val checkInTime: Long,
    val frontImage: String? = null,
    val backImage: String? = null,
    val numberPlateImage: String? = null,
    val driverImage: String? = null
)
