package com.example

import com.example.data.model.CartItem
import com.example.data.model.DeliveryMode
import com.example.data.model.Product
import com.example.data.repository.CartRepository
import com.example.data.repository.ProductCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun testProductCatalogHas300PlusItems() {
    assertTrue(
      "Catalog must have 300+ items as required by prompt",
      ProductCatalog.products.size >= 300
    )
  }

  @Test
  fun testProductPriceFormattedInInr() {
    val product = ProductCatalog.products.first()
    assertTrue(
      "Product price must start with Indian Rupee symbol (₹)",
      product.formattedPrice.startsWith("₹")
    )
    assertTrue(
      "Product original price must start with Indian Rupee symbol (₹)",
      product.formattedOriginalPrice.startsWith("₹")
    )
  }

  @Test
  fun testDynamicWeightSurchargeUnderTwoKg() {
    val repo = CartRepository()
    val lightItem = Product(
      id = "TEST-01",
      name = "Light Apple",
      category = "Fresh Produce",
      description = "Fresh apple",
      weightKg = 0.5,
      price = 120.0,
      originalPrice = 140.0,
      imageUrl = ""
    )

    repo.addToCart(lightItem)
    val state = repo.cartState.value

    assertEquals(0.5, state.totalWeightKg, 0.001)
    assertFalse(state.isHeavySurchargeApplied)
    assertEquals(0.0, state.weightSurcharge, 0.001)
    assertEquals(DeliveryMode.DRONE.baseFee, state.deliveryFee, 0.001)
    assertEquals(15.0, state.deliveryFee, 0.001)
  }

  @Test
  fun testDynamicWeightSurchargeOverTwoKgTriggersTwentyPercent() {
    val repo = CartRepository()
    val heavyItem = Product(
      id = "TEST-02",
      name = "Heavy Rice",
      category = "Instant Meals & Staples",
      description = "Heavy bag",
      weightKg = 2.5,
      price = 240.0,
      originalPrice = 280.0,
      imageUrl = ""
    )

    repo.addToCart(heavyItem)
    val state = repo.cartState.value

    assertEquals(2.5, state.totalWeightKg, 0.001)
    assertTrue("Total weight > 2.0kg must trigger dynamic surcharge", state.isHeavySurchargeApplied)
    val expectedSurcharge = DeliveryMode.DRONE.baseFee * 0.20
    assertEquals(expectedSurcharge, state.weightSurcharge, 0.001)
    assertEquals(DeliveryMode.DRONE.baseFee + expectedSurcharge, state.deliveryFee, 0.001)
  }

  @Test
  fun testDroneDeliveryIsDefaultModeAndAffordable() {
    val repo = CartRepository()
    assertEquals(DeliveryMode.DRONE, repo.cartState.value.deliveryMode)
    assertEquals(15.0, repo.cartState.value.deliveryMode.baseFee, 0.001)
    assertEquals("Sky-Corridor Drone", DeliveryMode.DRONE.title)
  }

  @Test
  fun testDonationAddsTenRupeesToTotal() {
    val repo = CartRepository()
    val item = Product(
      id = "TEST-03",
      name = "Milk Pouch",
      category = "Dairy",
      description = "Fresh milk",
      weightKg = 0.25,
      price = 30.0,
      originalPrice = 35.0,
      imageUrl = ""
    )
    repo.addToCart(item)
    val baseTotal = repo.cartState.value.total
    repo.setDonationSelected(true)
    assertEquals(baseTotal + 10.0, repo.cartState.value.total, 0.001)
  }

  @Test
  fun testProductCatalogWeightsAreReasonable() {
    val weights = ProductCatalog.products.map { it.weightKg }
    assertTrue("All single items must weigh under 1.0kg", weights.all { it < 1.0 })
    val avg = weights.average()
    assertTrue("Average weight must be reasonable (< 0.5kg)", avg < 0.5)
  }
}
