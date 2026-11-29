package com.example.data.model

data class CartItem(
  val product: Product,
  val quantity: Int = 1
) {
  val totalWeightKg: Double get() = product.weightKg * quantity
  val totalPrice: Double get() = product.price * quantity
}
