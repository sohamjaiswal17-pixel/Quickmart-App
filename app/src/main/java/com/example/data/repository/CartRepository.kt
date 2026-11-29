package com.example.data.repository

import com.example.data.model.CartItem
import com.example.data.model.DeliveryMode
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CartState(
  val items: List<CartItem> = emptyList(),
  val deliveryMode: DeliveryMode = DeliveryMode.DRONE,
  val selectedPaymentMethod: PaymentMethod = PaymentMethod.UPI,
  val recipientEmail: String = "",
  val isDonationSelected: Boolean = false,
  val donationAmount: Double = 10.0,
  val selectedDeliveryAddress: String = "Select delivery location",
  val appliedCoupon: String? = null,
  val couponDiscount: Double = 0.0
) {
  val itemCount: Int get() = items.sumOf { it.quantity }

  val subtotal: Double get() = items.sumOf { it.totalPrice }

  val originalSubtotal: Double get() = items.sumOf { it.product.originalPrice * it.quantity }

  val totalSavings: Double get() = (originalSubtotal - subtotal).coerceAtLeast(0.0) + couponDiscount

  val totalWeightKg: Double get() = items.sumOf { it.totalWeightKg }

  // Dynamic Weight Pricing: Exceeding 2kg triggers a 20% delivery surcharge
  val isHeavySurchargeApplied: Boolean get() = totalWeightKg > 2.0

  val weightSurcharge: Double
    get() = if (isHeavySurchargeApplied) deliveryMode.baseFee * 0.20 else 0.0

  val deliveryFee: Double get() = deliveryMode.baseFee + weightSurcharge

  val total: Double
    get() = (subtotal + deliveryFee + (if (isDonationSelected) donationAmount else 0.0) - couponDiscount).coerceAtLeast(0.0)
}

class CartRepository {
  private val _cartState = MutableStateFlow(CartState())
  val cartState: StateFlow<CartState> = _cartState.asStateFlow()

  fun addToCart(product: Product) {
    if (!product.inStock) return
    _cartState.update { current ->
      val existing = current.items.find { it.product.id == product.id }
      val updatedItems = if (existing != null) {
        current.items.map {
          if (it.product.id == product.id) it.copy(quantity = it.quantity + 1) else it
        }
      } else {
        current.items + CartItem(product = product, quantity = 1)
      }
      current.copy(items = updatedItems)
    }
  }

  fun decrementQuantity(productId: String) {
    _cartState.update { current ->
      val existing = current.items.find { it.product.id == productId } ?: return@update current
      val updatedItems = if (existing.quantity > 1) {
        current.items.map {
          if (it.product.id == productId) it.copy(quantity = it.quantity - 1) else it
        }
      } else {
        current.items.filterNot { it.product.id == productId }
      }
      current.copy(items = updatedItems)
    }
  }

  fun removeFromCart(productId: String) {
    _cartState.update { current ->
      current.copy(items = current.items.filterNot { it.product.id == productId })
    }
  }

  fun setDeliveryMode(mode: DeliveryMode) {
    _cartState.update { it.copy(deliveryMode = mode) }
  }

  fun setPaymentMethod(method: PaymentMethod) {
    _cartState.update { it.copy(selectedPaymentMethod = method) }
  }

  fun setRecipientEmail(email: String) {
    _cartState.update { it.copy(recipientEmail = email) }
  }

  fun clearCart() {
    _cartState.update { it.copy(items = emptyList(), appliedCoupon = null, couponDiscount = 0.0) }
  }

  fun setDonationSelected(selected: Boolean) {
    _cartState.update { it.copy(isDonationSelected = selected) }
  }

  fun setSelectedDeliveryAddress(address: String) {
    _cartState.update { it.copy(selectedDeliveryAddress = address) }
  }

  fun applyCoupon(code: String): Boolean {
    return if (code.trim().equals("FIRSTFREE", ignoreCase = true)) {
      _cartState.update { it.copy(appliedCoupon = "FIRSTFREE", couponDiscount = 15.0) }
      true
    } else false
  }

  fun removeCoupon() {
    _cartState.update { it.copy(appliedCoupon = null, couponDiscount = 0.0) }
  }

  fun getQuantity(productId: String): Int {
    return _cartState.value.items.find { it.product.id == productId }?.quantity ?: 0
  }
}
