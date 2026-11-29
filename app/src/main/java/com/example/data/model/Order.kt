package com.example.data.model

enum class DeliveryMode(
  val title: String,
  val subtitle: String,
  val etaMinutes: String,
  val baseFee: Double,
  val badge: String
) {
  DRONE(
    title = "Sky-Corridor Drone",
    subtitle = "Autonomous aerial transit • Altitude 42m • Airspeed 38 km/h",
    etaMinutes = "8–10 mins",
    baseFee = 15.0,
    badge = "10-MIN SKY CORRIDOR"
  );

  companion object {
    val DEFAULT = DRONE
  }
}

enum class PaymentMethod(val title: String, val subtitle: String) {
  UPI("UPI Instant", "Google Pay, PhonePe, Paytm, or BHIM"),
  CARD("Credit / Debit Card", "Visa, Mastercard, RuPay & Amex")
}

data class Order(
  val id: String,
  val droneId: String = "DX-204",
  val items: List<CartItem>,
  val deliveryMode: DeliveryMode = DeliveryMode.DRONE,
  val subtotal: Double,
  val deliveryFee: Double,
  val weightSurcharge: Double,
  val totalWeightKg: Double,
  val total: Double,
  val paymentMethod: PaymentMethod,
  val recipientEmail: String,
  val recipientPhone: String = "",
  val customerName: String = "",
  val deliveryAddress: String = "",
  val status: String = "In Transit",
  val altitudeMeters: Int = 42,
  val airspeedKmh: Int = 38,
  val createdAtMillis: Long = System.currentTimeMillis()
)
