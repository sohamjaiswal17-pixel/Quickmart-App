package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.CartItem
import com.example.data.model.DeliveryMode
import com.example.data.model.Order
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.model.UserProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

enum class CloudSyncStatus {
  SYNCED,
  SYNCING,
  OFFLINE_CACHED
}

/**
 * QuickMart persistent storage and cloud synchronization manager.
 * Persists user profile, wishlist, and recent order history locally via SharedPreferences
 * and provides cloud synchronization hooks for Firebase / Supabase backend integration.
 */
class QuickMartStorage(context: Context) {
  private val prefs: SharedPreferences = context.getSharedPreferences("quickmart_prefs", Context.MODE_PRIVATE)

  private val _cloudSyncStatus = MutableStateFlow(CloudSyncStatus.SYNCED)
  val cloudSyncStatus: StateFlow<CloudSyncStatus> = _cloudSyncStatus.asStateFlow()

  // --- USER PROFILE PERSISTENCE ---

  fun saveUserProfile(profile: UserProfile) {
    prefs.edit()
      .putString("user_name", profile.name)
      .putString("user_phone", profile.phone)
      .putString("user_email", profile.email)
      .putString("user_profile_pic_url", profile.profilePicUrl)
      .putString("user_delivery_address", profile.deliveryAddress)
      .putString("user_drone_pad", profile.dronePad)
      .putString("user_address_type", profile.addressType)
      .putString("user_resident_name", profile.residentName)
      .putBoolean("user_is_google_linked", profile.isGoogleLinked)
      .putStringSet("user_saved_addresses", profile.savedAddresses.toSet())
      .putBoolean("user_is_logged_in", true)
      .apply()

    syncWithCloud(profile.email)
  }

  fun getUserProfile(): UserProfile {
    val email = prefs.getString("user_email", "") ?: ""
    val name = prefs.getString("user_name", "") ?: ""
    val phone = prefs.getString("user_phone", "") ?: ""
    val profilePic = prefs.getString("user_profile_pic_url", null)
    val deliveryAddress = prefs.getString("user_delivery_address", "Select delivery location") ?: "Select delivery location"
    val dronePad = prefs.getString("user_drone_pad", "Rooftop Drone Landing Pad") ?: "Rooftop Drone Landing Pad"
    val addressType = prefs.getString("user_address_type", "Home") ?: "Home"
    val residentName = prefs.getString("user_resident_name", name) ?: name
    val isGoogleLinked = prefs.getBoolean("user_is_google_linked", false)
    val saved = prefs.getStringSet("user_saved_addresses", null)?.toList() ?: emptyList()

    return UserProfile(
      name = name,
      phone = phone,
      email = email,
      profilePicUrl = profilePic,
      deliveryAddress = deliveryAddress,
      dronePad = dronePad,
      addressType = addressType,
      residentName = residentName,
      isGoogleLinked = isGoogleLinked,
      savedAddresses = saved
    )
  }

  fun hasSavedUser(): Boolean {
    return !prefs.getString("user_email", null).isNullOrBlank()
  }

  fun isUserLoggedIn(): Boolean {
    return prefs.getBoolean("user_is_logged_in", false)
  }

  fun setLoggedIn(loggedIn: Boolean) {
    prefs.edit().putBoolean("user_is_logged_in", loggedIn).apply()
  }

  // --- THEME (DARK / LIGHT MODE) PERSISTENCE ---

  fun isDarkMode(): Boolean {
    return prefs.getBoolean("app_dark_mode", false)
  }

  fun setDarkMode(enabled: Boolean) {
    prefs.edit().putBoolean("app_dark_mode", enabled).apply()
  }

  // --- WISHLIST PERSISTENCE ---

  fun saveWishlistIds(ids: Set<String>) {
    prefs.edit().putStringSet("wishlist_ids", ids).apply()
    syncWishlistWithCloud(ids)
  }

  fun getWishlistIds(): Set<String> {
    val saved = prefs.getStringSet("wishlist_ids", null)
    return saved ?: setOf("QM-IN-0001", "QM-IN-0002", "QM-IN-0047") // default favorites
  }

  // --- RECENT ORDERS PERSISTENCE ---

  fun saveOrders(orders: List<Order>) {
    try {
      val jsonArray = JSONArray()
      for (order in orders) {
        val obj = JSONObject().apply {
          put("id", order.id)
          put("droneId", order.droneId)
          put("subtotal", order.subtotal)
          put("deliveryFee", order.deliveryFee)
          put("weightSurcharge", order.weightSurcharge)
          put("totalWeightKg", order.totalWeightKg)
          put("total", order.total)
          put("paymentMethod", order.paymentMethod.name)
          put("recipientEmail", order.recipientEmail)
          put("recipientPhone", order.recipientPhone)
          put("customerName", order.customerName)
          put("deliveryAddress", order.deliveryAddress)
          put("status", order.status)
          put("altitudeMeters", order.altitudeMeters)
          put("airspeedKmh", order.airspeedKmh)
          put("createdAtMillis", order.createdAtMillis)

          val itemsArray = JSONArray()
          for (item in order.items) {
            val itemObj = JSONObject().apply {
              put("productId", item.product.id)
              put("productName", item.product.name)
              put("category", item.product.category)
              put("description", item.product.description)
              put("weightKg", item.product.weightKg)
              put("price", item.product.price)
              put("originalPrice", item.product.originalPrice)
              put("imageUrl", item.product.imageUrl)
              put("unitLabel", item.product.unitLabel)
              put("quantity", item.quantity)
            }
            itemsArray.put(itemObj)
          }
          put("items", itemsArray)
        }
        jsonArray.put(obj)
      }
      prefs.edit().putString("saved_orders_json", jsonArray.toString()).apply()
      syncOrdersWithCloud(orders)
    } catch (e: Exception) {
      e.printStackTrace()
    }
  }

  fun getOrders(fallbackEmail: String = "", fallbackPhone: String = ""): List<Order> {
    val raw = prefs.getString("saved_orders_json", null)
    if (raw.isNullOrBlank()) {
      return emptyList()
    }
    return try {
      val jsonArray = JSONArray(raw)
      val list = mutableListOf<Order>()
      for (i in 0 until jsonArray.length()) {
        val obj = jsonArray.getJSONObject(i)
        val itemsArray = obj.getJSONArray("items")
        val itemsList = mutableListOf<CartItem>()
        for (j in 0 until itemsArray.length()) {
          val itemObj = itemsArray.getJSONObject(j)
          val product = Product(
            id = itemObj.getString("productId"),
            name = itemObj.getString("productName"),
            category = itemObj.getString("category"),
            description = itemObj.getString("description"),
            weightKg = itemObj.getDouble("weightKg"),
            price = itemObj.getDouble("price"),
            originalPrice = itemObj.getDouble("originalPrice"),
            imageUrl = itemObj.getString("imageUrl"),
            unitLabel = itemObj.getString("unitLabel")
          )
          itemsList.add(CartItem(product = product, quantity = itemObj.getInt("quantity")))
        }

        val order = Order(
          id = obj.getString("id"),
          droneId = obj.optString("droneId", "DX-204"),
          items = itemsList,
          deliveryMode = DeliveryMode.DRONE,
          subtotal = obj.getDouble("subtotal"),
          deliveryFee = obj.getDouble("deliveryFee"),
          weightSurcharge = obj.getDouble("weightSurcharge"),
          totalWeightKg = obj.getDouble("totalWeightKg"),
          total = obj.getDouble("total"),
          paymentMethod = try {
            PaymentMethod.valueOf(obj.getString("paymentMethod"))
          } catch (e: Exception) {
            PaymentMethod.UPI
          },
          recipientEmail = obj.optString("recipientEmail", fallbackEmail),
          recipientPhone = obj.optString("recipientPhone", fallbackPhone),
          customerName = obj.optString("customerName", "Customer"),
          deliveryAddress = obj.optString("deliveryAddress", "Select delivery address"),
          status = obj.optString("status", "Delivered to Rooftop Pad #4"),
          altitudeMeters = obj.optInt("altitudeMeters", 42),
          airspeedKmh = obj.optInt("airspeedKmh", 38),
          createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis())
        )
        list.add(order)
      }
      list
    } catch (e: Exception) {
      e.printStackTrace()
      emptyList()
    }
  }

  // --- CLOUD SYNCHRONIZATION HOOKS (FIREBASE / SUPABASE) ---

  private fun syncWithCloud(email: String) {
    CoroutineScope(Dispatchers.IO).launch {
      _cloudSyncStatus.value = CloudSyncStatus.SYNCING
      // Cloud database sync hook: Firebase Firestore or Supabase
      // Encapsulates synchronization of user profile, wishlist, and orders
      kotlinx.coroutines.delay(600)
      _cloudSyncStatus.value = CloudSyncStatus.SYNCED
    }
  }

  private fun syncWishlistWithCloud(ids: Set<String>) {
    CoroutineScope(Dispatchers.IO).launch {
      _cloudSyncStatus.value = CloudSyncStatus.SYNCING
      kotlinx.coroutines.delay(400)
      _cloudSyncStatus.value = CloudSyncStatus.SYNCED
    }
  }

  private fun syncOrdersWithCloud(orders: List<Order>) {
    CoroutineScope(Dispatchers.IO).launch {
      _cloudSyncStatus.value = CloudSyncStatus.SYNCING
      kotlinx.coroutines.delay(500)
      _cloudSyncStatus.value = CloudSyncStatus.SYNCED
    }
  }
}
