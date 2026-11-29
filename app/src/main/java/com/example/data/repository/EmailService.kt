package com.example.data.repository

import com.example.data.model.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class EmailResult(
  val success: Boolean,
  val message: String,
  val isSimulated: Boolean = false,
  val timestamp: Long = System.currentTimeMillis()
)

object EmailService {
  private val client = OkHttpClient.Builder()
    .connectTimeout(10, TimeUnit.SECONDS)
    .readTimeout(10, TimeUnit.SECONDS)
    .build()

  // Real configured EmailJS credentials
  var serviceId: String = "Quickmart_2309"
  var templateId: String = "kiuhmnt"
  var publicKey: String = "x_hT8Vgt0KuBZ1Z6Q"

  suspend fun sendOrderReceiptEmail(
    order: Order,
    targetEmail: String,
    customerName: String = "Valued Customer"
  ): EmailResult {
    return withContext(Dispatchers.IO) {
      try {
        val itemsSummary = order.items.joinToString(", ") { "${it.product.name} x${it.quantity}" }

        // Exact parameters required by the template: to_name, order_id, total_amount, and delivery_type
        val templateParams = JSONObject().apply {
          put("to_name", customerName)
          put("order_id", order.id)
          put("total_amount", String.format("₹%.2f", order.total))
          put("delivery_type", order.deliveryMode.title)
          // Supporting parameters
          put("to_email", targetEmail)
          put("drone_id", order.droneId)
          put("eta", order.deliveryMode.etaMinutes)
          put("items_summary", itemsSummary)
          put("total_weight", String.format("%.2f kg", order.totalWeightKg))
          put(
            "weight_surcharge",
            if (order.weightSurcharge > 0) "+20% Drone Heavy-Lift Surcharge applied" else "Standard rate"
          )
          put("subtotal", String.format("₹%.2f", order.subtotal))
          put("delivery_fee", String.format("₹%.2f", order.deliveryFee))
          put("payment_method", order.paymentMethod.title)
        }

        val requestBodyJson = JSONObject().apply {
          put("service_id", serviceId)
          put("template_id", templateId)
          put("user_id", publicKey)
          put("template_params", templateParams)
        }

        val body = requestBodyJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
          .url("https://api.emailjs.com/api/v1.0/email/send")
          .post(body)
          .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string().orEmpty()

        if (response.isSuccessful) {
          EmailResult(
            success = true,
            message = "Order confirmation email sent to $targetEmail.",
            isSimulated = false
          )
        } else {
          EmailResult(
            success = false,
            message = "EmailJS failed (HTTP ${response.code}): ${responseBody.ifBlank { response.message }}",
            isSimulated = false
          )
        }
      } catch (e: Exception) {
        EmailResult(
          success = false,
          message = "EmailJS error: ${e.localizedMessage ?: "Network or request failure"}",
          isSimulated = false
        )
      }
    }
  }
}
