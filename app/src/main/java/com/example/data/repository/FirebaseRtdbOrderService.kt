package com.example.data.repository

import com.example.data.model.Order
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object FirebaseRtdbOrderService {
  private const val RTDB_URL = "https://quickmart-website-86f55-default-rtdb.firebaseio.com/"

  private val database: FirebaseDatabase by lazy {
    FirebaseDatabase.getInstance(RTDB_URL)
  }

  /**
   * Syncs the placed order to Firebase Realtime Database in the structure:
   * rtdb root / <sanitized_email> / <order_id> / {
   *   "Delivery Mode and ETA": ...,
   *   "Drone ID": ...,
   *   "Items": {
   *     "Item 1": "[Name] ([Quantity]) - total price",
   *     ...
   *   },
   *   "Total Cost": ...
   * }
   */
  suspend fun syncOrderToRtdb(order: Order, email: String): Result<Unit> = withContext(Dispatchers.IO) {
    try {
      val targetEmail = email.ifBlank { order.recipientEmail }
      // Replace any dots with commas for Firebase RTDB keys
      val sanitizedEmail = targetEmail.trim().replace(".", ",")
      if (sanitizedEmail.isBlank()) {
        return@withContext Result.failure(IllegalArgumentException("Email is empty"))
      }

      // Build Items map: Item 1, Item 2, etc.
      val itemsMap = mutableMapOf<String, String>()
      order.items.forEachIndexed { index, cartItem ->
        val itemKey = "Item ${index + 1}"
        val itemDesc = "${cartItem.product.name} (x${cartItem.quantity}) - ₹${String.format("%.2f", cartItem.totalPrice)}"
        itemsMap[itemKey] = itemDesc
      }

      val orderPayload = mapOf(
        "Delivery Mode and ETA" to "${order.deliveryMode.title} (${order.deliveryMode.etaMinutes})",
        "Drone ID" to order.droneId,
        "Items" to itemsMap,
        "Total Cost" to "₹${String.format("%.2f", order.total)}"
      )

      database.reference
        .child(sanitizedEmail)
        .child(order.id)
        .setValue(orderPayload)
        .await()

      Result.success(Unit)
    } catch (e: Exception) {
      e.printStackTrace()
      Result.failure(e)
    }
  }
}
