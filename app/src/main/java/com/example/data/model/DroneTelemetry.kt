package com.example.data.model

enum class DroneStatus(val stepIndex: Int, val label: String, val detailedStatus: String) {
  CONFIRMED(0, "Confirmed", "Order verified and assigned to Sky-Corridor dispatch"),
  AERO_PACKING(1, "Aero-Packing", "Payload secured in aerodynamic drone bay"),
  DISPATCHED(2, "Dispatched", "Rotor spool-up complete, ascending to corridor"),
  IN_TRANSIT(3, "In Transit", "Cruising Sky-Corridor at 42m altitude and 38 km/h"),
  DELIVERED(4, "Delivered", "Safely landed and unlatched on your doorstep landing pad")
}

data class DroneTelemetry(
  val droneId: String = "DX-204",
  val status: DroneStatus = DroneStatus.IN_TRANSIT,
  val altitudeMeters: Int = 42,
  val speedKmh: Int = 38,
  val batteryPercent: Int = 94,
  val windSpeedKnots: Int = 5,
  val headingDegrees: Float = 48f,
  val distanceRemainingKm: Double = 1.2,
  val etaMinutes: String = "8 mins",
  val progress: Float = 0.65f,
  val signalStrength: Int = 99,
  val gpsSats: Int = 16
)
