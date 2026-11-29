package com.example.data.repository

import com.example.data.model.CartItem
import com.example.data.model.DeliveryMode
import com.example.data.model.Order
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

sealed class PaymentResult {
  data object Processing : PaymentResult()
  data class Success(val order: Order, val emailMessage: String) : PaymentResult()
  data class Failed(
    val reason: String,
    val errorCode: String,
    val suggestedAction: String
  ) : PaymentResult()
}

class OrderRepository(private var storage: QuickMartStorage? = null) {
  private val _activeOrder = MutableStateFlow<Order?>(null)
  val activeOrder: StateFlow<Order?> = _activeOrder.asStateFlow()

  private val _paymentState = MutableStateFlow<PaymentResult?>(null)
  val paymentState: StateFlow<PaymentResult?> = _paymentState.asStateFlow()

  private val _pastOrders = MutableStateFlow<List<Order>>(emptyList())
  val pastOrders: StateFlow<List<Order>> = _pastOrders.asStateFlow()

  fun initStorage(storage: QuickMartStorage, userEmail: String, userPhone: String, userName: String) {
    this.storage = storage
    _pastOrders.value = storage.getOrders(fallbackEmail = userEmail, fallbackPhone = userPhone)
  }

  suspend fun processPayment(
    items: List<CartItem>,
    deliveryMode: DeliveryMode,
    subtotal: Double,
    deliveryFee: Double,
    weightSurcharge: Double,
    totalWeightKg: Double,
    total: Double,
    paymentMethod: PaymentMethod,
    email: String,
    phone: String = "",
    customerName: String = "Customer",
    deliveryAddress: String = ""
  ): PaymentResult {
    _paymentState.value = PaymentResult.Processing
    delay(1500) // Payment gateway verification window

    // Sky-Corridor autonomous drone DX-204
    val order = Order(
      id = "QM-ORD-${Random.nextInt(10000, 99999)}",
      droneId = "DX-204",
      items = items,
      deliveryMode = deliveryMode,
      subtotal = subtotal,
      deliveryFee = deliveryFee,
      weightSurcharge = weightSurcharge,
      totalWeightKg = totalWeightKg,
      total = total,
      paymentMethod = paymentMethod,
      recipientEmail = email,
      recipientPhone = phone,
      customerName = customerName,
      deliveryAddress = deliveryAddress,
      status = "In Transit",
      altitudeMeters = 42,
      airspeedKmh = 38
    )

    // Trigger real EmailJS notification with user's authentic email
    val emailResult = EmailService.sendOrderReceiptEmail(
      order = order,
      targetEmail = email,
      customerName = customerName
    )

    // Sync order info to Firebase Realtime Database
    FirebaseRtdbOrderService.syncOrderToRtdb(
      order = order,
      email = email
    )

    _activeOrder.value = order
    val updatedOrders = listOf(order) + _pastOrders.value
    _pastOrders.value = updatedOrders
    storage?.saveOrders(updatedOrders)

    val success = PaymentResult.Success(order, emailResult.message)
    _paymentState.value = success
    return success
  }

  fun resetPaymentState() {
    _paymentState.value = null
  }
}
