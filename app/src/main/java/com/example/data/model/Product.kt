package com.example.data.model

data class Product(
  val id: String,
  val name: String,
  val category: String,
  val description: String,
  val weightKg: Double,
  val price: Double,
  val originalPrice: Double,
  val imageUrl: String,
  val inStock: Boolean = true,
  val rating: Double = 4.8,
  val reviewCount: Int = 124,
  val unitLabel: String = "1 unit",
  val origin: String = "Certified Quality Sourced • Mandi & Direct Hub",
  val freshness: String = "100% Inspected • Rapid Air-Packing <2 hrs",
  val usage: String = "Daily kitchen preparation, household essentials or emergency utility",
  val storageInfo: String = "Store in ambient cool conditions or as per packaging",
  val stockLeft: Int = 12,
  val brand: String = "QuickMart Fresh",
  val synonyms: List<String> = emptyList()
) {
  val formattedWeight: String
    get() = if (weightKg < 1.0) {
      "${(weightKg * 1000).toInt()}g"
    } else {
      String.format("%.2f kg", weightKg)
    }

  val formattedPrice: String
    get() = "₹${price.toInt()}"

  val formattedOriginalPrice: String
    get() = "₹${originalPrice.toInt()}"

  val discountPercent: Int
    get() = if (originalPrice > price) {
      (((originalPrice - price) / originalPrice) * 100).toInt()
    } else 0

  val isLowStock: Boolean
    get() = inStock && stockLeft in 1..5

  val stockBadgeText: String
    get() = when {
      !inStock -> "Out of Stock"
      stockLeft <= 5 -> "Only $stockLeft left in stock!"
      else -> "$stockLeft units in stock"
    }
}
