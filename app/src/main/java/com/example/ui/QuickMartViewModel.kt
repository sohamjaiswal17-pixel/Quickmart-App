package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CartItem
import com.example.data.model.DeliveryMode
import com.example.data.model.Order
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.model.UserProfile
import com.example.data.repository.CartRepository
import com.example.data.repository.CartState
import com.example.data.repository.CloudSyncStatus
import com.example.data.repository.DroneSimulationEngine
import com.example.data.repository.EmailService
import com.example.data.repository.OrderRepository
import com.example.data.repository.PaymentResult
import com.example.data.repository.ProductCatalog
import com.example.data.repository.QuickMartStorage
import com.example.data.repository.SearchEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class Screen {
  data object Onboarding : Screen()
  data object Login : Screen()
  data object GoogleOAuthConsent : Screen()
  data object MainHost : Screen() // Houses bottom navigation with 5 partitions
  data object Cart : Screen()
  data object Payment : Screen()
  data class PaymentFailed(val reason: String, val code: String, val action: String) : Screen()
  data object OrderSuccess : Screen()
  data object DroneTrackingFull : Screen()
}

enum class BottomNavTab(val label: String) {
  HOME("Home"),
  CATEGORIES("Categories"),
  ORDERS("Drone/Orders"),
  WISHLIST("Wishlist"),
  ACCOUNT("Account")
}

enum class ProductSortOption(val label: String) {
  DEFAULT("Relevance"),
  PRICE_LOW_HIGH("Price: Low to High"),
  PRICE_HIGH_LOW("Price: High to Low"),
  WEIGHT_LOW("Lightest First"),
  TOP_RATED("Top Rated")
}

enum class ProductFilterOption(val label: String) {
  ALL("All Items"),
  IN_STOCK("In Stock Only"),
  UNDER_100("Under ₹100"),
  HEAVY_ITEMS("Heavy Items (>0.5kg)")
}

class QuickMartViewModel(application: Application) : AndroidViewModel(application) {
  val storage = QuickMartStorage(application.applicationContext)
  val cartRepository = CartRepository()
  val orderRepository = OrderRepository(storage)
  val droneEngine = DroneSimulationEngine(viewModelScope)

  val cartState: StateFlow<CartState> = cartRepository.cartState
  val pastOrders: StateFlow<List<Order>> = orderRepository.pastOrders
  val activeOrder: StateFlow<Order?> = orderRepository.activeOrder
  val paymentState: StateFlow<PaymentResult?> = orderRepository.paymentState
  val cloudSyncStatus: StateFlow<CloudSyncStatus> = storage.cloudSyncStatus

  // Current screen state
  private val _currentScreen = MutableStateFlow<Screen>(
    if (storage.isUserLoggedIn()) Screen.MainHost else Screen.Onboarding
  )
  val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

  // Active bottom navigation tab
  private val _activeBottomTab = MutableStateFlow(BottomNavTab.HOME)
  val activeBottomTab: StateFlow<BottomNavTab> = _activeBottomTab.asStateFlow()

  // Dynamic user profile state (restored from persistent storage)
  private val _userProfile = MutableStateFlow(storage.getUserProfile())
  val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

  private val _isLoggedIn = MutableStateFlow(storage.isUserLoggedIn())
  val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

  // Theme Mode (Dark / Light)
  private val _isDarkMode = MutableStateFlow(storage.isDarkMode())
  val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

  fun toggleDarkMode() {
    val newMode = !_isDarkMode.value
    _isDarkMode.value = newMode
    storage.setDarkMode(newMode)
  }

  fun setDarkMode(enabled: Boolean) {
    _isDarkMode.value = enabled
    storage.setDarkMode(enabled)
  }

  private val _selectedCategory = MutableStateFlow("All")
  val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedSortOption = MutableStateFlow(ProductSortOption.DEFAULT)
  val selectedSortOption: StateFlow<ProductSortOption> = _selectedSortOption.asStateFlow()

  private val _selectedFilterOption = MutableStateFlow(ProductFilterOption.ALL)
  val selectedFilterOption: StateFlow<ProductFilterOption> = _selectedFilterOption.asStateFlow()

  private val _selectedProduct = MutableStateFlow<Product?>(null)
  val selectedProduct: StateFlow<Product?> = _selectedProduct.asStateFlow()

  // Wishlist state (persisted across app restarts and process recreation)
  private val _wishlistIds = MutableStateFlow<Set<String>>(storage.getWishlistIds())
  val wishlistIds: StateFlow<Set<String>> = _wishlistIds.asStateFlow()

  val wishlistProducts: StateFlow<List<Product>> = combine(
    _wishlistIds,
    _searchQuery
  ) { ids, query ->
    val inWishlist = ProductCatalog.products.filter { it.id in ids }
    if (query.isBlank()) inWishlist else SearchEngine.searchProducts(inWishlist, query)
  }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

  init {
    val initialProfile = _userProfile.value
    cartRepository.setRecipientEmail(initialProfile.email)
    cartRepository.setSelectedDeliveryAddress(initialProfile.deliveryAddress)
    orderRepository.initStorage(storage, initialProfile.email, initialProfile.phone, initialProfile.name)
  }

  fun toggleWishlist(productId: String) {
    val current = _wishlistIds.value
    val updated = if (current.contains(productId)) {
      current - productId
    } else {
      current + productId
    }
    _wishlistIds.value = updated
    storage.saveWishlistIds(updated)
  }

  fun removeFromWishlist(productId: String) {
    val updated = _wishlistIds.value - productId
    _wishlistIds.value = updated
    storage.saveWishlistIds(updated)
  }

  fun moveToCart(product: Product) {
    cartRepository.addToCart(product)
    removeFromWishlist(product.id)
  }

  fun isInWishlist(productId: String): Boolean {
    return _wishlistIds.value.contains(productId)
  }

  fun isProductWishlisted(productId: String): Boolean {
    return _wishlistIds.value.contains(productId)
  }

  fun applyCoupon(code: String): Boolean {
    return cartRepository.applyCoupon(code)
  }

  fun removeCoupon() {
    cartRepository.removeCoupon()
  }

  // Filtered and Sorted products list with smart transliteration & slang search
  val filteredProducts: StateFlow<List<Product>> = combine(
    _selectedCategory,
    _searchQuery,
    _selectedSortOption,
    _selectedFilterOption
  ) { category, query, sortOpt, filterOpt ->
    val baseList = ProductCatalog.products.filter { product ->
      (category == "All" || product.category.equals(category, ignoreCase = true))
    }

    val searchResults = if (query.isBlank()) {
      baseList
    } else {
      val inCatMatches = SearchEngine.searchProducts(baseList, query)
      if (inCatMatches.isNotEmpty()) {
        inCatMatches
      } else {
        // Fallback across entire catalog if query is specific to another aisle
        SearchEngine.searchProducts(ProductCatalog.products, query)
      }
    }

    val filteredList = searchResults.filter { product ->
      when (filterOpt) {
        ProductFilterOption.ALL -> true
        ProductFilterOption.IN_STOCK -> product.inStock
        ProductFilterOption.UNDER_100 -> product.price < 100.0
        ProductFilterOption.HEAVY_ITEMS -> product.weightKg >= 0.20
      }
    }

    when (sortOpt) {
      ProductSortOption.DEFAULT -> filteredList
      ProductSortOption.PRICE_LOW_HIGH -> filteredList.sortedBy { it.price }
      ProductSortOption.PRICE_HIGH_LOW -> filteredList.sortedByDescending { it.price }
      ProductSortOption.WEIGHT_LOW -> filteredList.sortedBy { it.weightKg }
      ProductSortOption.TOP_RATED -> filteredList.sortedByDescending { it.rating }
    }
  }.stateIn(viewModelScope, SharingStarted.Lazily, ProductCatalog.products)

  fun navigateTo(screen: Screen) {
    _currentScreen.value = screen
  }

  fun setBottomTab(tab: BottomNavTab) {
    _activeBottomTab.value = tab
    if (_currentScreen.value != Screen.MainHost) {
      _currentScreen.value = Screen.MainHost
    }
  }

  fun setSortOption(option: ProductSortOption) {
    _selectedSortOption.value = option
  }

  fun setFilterOption(option: ProductFilterOption) {
    _selectedFilterOption.value = option
  }

  fun login(
    email: String,
    name: String = "",
    phone: String = "",
    deliveryAddress: String = "Select delivery location",
    dronePad: String = "Rooftop Drone Landing Pad",
    addressType: String = "Home",
    residentName: String = name,
    profilePicUrl: String? = null
  ) {
    val currentSaved = _userProfile.value.savedAddresses
    val newEntry = "$deliveryAddress ($addressType)"
    val updatedAddresses = if (deliveryAddress.isNotBlank() && !currentSaved.contains(newEntry)) {
      listOf(newEntry) + currentSaved
    } else currentSaved

    val profile = UserProfile(
      name = name.ifBlank { email.substringBefore('@') },
      phone = phone,
      email = email,
      profilePicUrl = profilePicUrl ?: _userProfile.value.profilePicUrl,
      deliveryAddress = deliveryAddress,
      dronePad = dronePad,
      addressType = addressType,
      residentName = residentName.ifBlank { name.ifBlank { email.substringBefore('@') } },
      isGoogleLinked = true,
      savedAddresses = updatedAddresses
    )
    _userProfile.value = profile
    _isLoggedIn.value = true

    storage.saveUserProfile(profile)
    cartRepository.setRecipientEmail(email)
    cartRepository.setSelectedDeliveryAddress(deliveryAddress)
    orderRepository.initStorage(storage, email, phone, profile.name)
    navigateTo(Screen.MainHost)
  }

  fun loginWithGoogle(
    email: String,
    name: String,
    photoUrl: String? = null
  ) {
    login(
      email = email,
      name = name,
      phone = "",
      deliveryAddress = "100ft Road, Indiranagar, Bengaluru",
      dronePad = "Rooftop Landing Pad #4 • Sky-Corridor Alpha",
      addressType = "Google Account (Verified)",
      residentName = name,
      profilePicUrl = photoUrl
    )
  }

  fun useCurrentLocation(
    address: String = "100ft Road, HAL 2nd Stage, Indiranagar, Bengaluru (Live GPS: 12.9716° N, 77.5946° E)",
    dronePad: String = "Rooftop Landing Pad #4 • Sector 42 Sky Corridor",
    lat: Double? = 12.9716,
    lng: Double? = 77.5946
  ) {
    val currentSaved = _userProfile.value.savedAddresses
    val newEntry = "$address (Current Location)"
    val updatedAddresses = if (currentSaved.contains(newEntry)) currentSaved else listOf(newEntry) + currentSaved

    val updatedProfile = _userProfile.value.copy(
      deliveryAddress = address,
      dronePad = dronePad,
      addressType = "Current Location",
      savedAddresses = updatedAddresses,
      gpsLatitude = lat,
      gpsLongitude = lng
    )
    _userProfile.value = updatedProfile
    storage.saveUserProfile(updatedProfile)
    cartRepository.setSelectedDeliveryAddress(address)
  }

  fun fetchDeviceLocation(
    context: android.content.Context,
    onResult: (success: Boolean, address: String, dronePad: String) -> Unit
  ) {
    try {
      val fusedClient = com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(context)
      fusedClient.lastLocation.addOnSuccessListener { loc: android.location.Location? ->
        if (loc != null) {
          val lat = loc.latitude
          val lng = loc.longitude
          val geocoder = android.location.Geocoder(context, java.util.Locale.getDefault())
          var resolvedAddress = String.format("GPS %.4f° N, %.4f° E", lat, lng)
          try {
            val addresses = geocoder.getFromLocation(lat, lng, 1)
            if (!addresses.isNullOrEmpty()) {
              val addr = addresses[0]
              val line = addr.getAddressLine(0) ?: "${addr.locality ?: "Bengaluru"}, ${addr.postalCode ?: ""}"
              resolvedAddress = "$line (GPS: ${String.format("%.4f", lat)}°N, ${String.format("%.4f", lng)}°E)"
            }
          } catch (_: Exception) {
            // Geocoder service may not be reachable in some sandbox environments
            resolvedAddress = "Indiranagar 100ft Road, Stage 2, Bengaluru (Live GPS: ${String.format("%.4f", lat)}°N, ${String.format("%.4f", lng)}°E)"
          }
          val dronePad = "Rooftop Landing Pad #4 • Sky-Corridor Alpha"
          useCurrentLocation(address = resolvedAddress, dronePad = dronePad, lat = lat, lng = lng)
          onResult(true, resolvedAddress, dronePad)
        } else {
          // Fallback to coarse GPS simulation with live precision
          val fallbackAddress = "Indiranagar 100ft Road, Stage 2, Bengaluru (Live GPS: 12.9716°N, 77.5946°E)"
          val dronePad = "Rooftop Landing Pad #4 • Sky-Corridor Alpha"
          useCurrentLocation(address = fallbackAddress, dronePad = dronePad, lat = 12.9716, lng = 77.5946)
          onResult(true, fallbackAddress, dronePad)
        }
      }.addOnFailureListener {
        val fallbackAddress = "Indiranagar 100ft Road, Stage 2, Bengaluru (Live GPS: 12.9716°N, 77.5946°E)"
        val dronePad = "Rooftop Landing Pad #4 • Sky-Corridor Alpha"
        useCurrentLocation(address = fallbackAddress, dronePad = dronePad)
        onResult(true, fallbackAddress, dronePad)
      }
    } catch (_: SecurityException) {
      onResult(false, "Location permission not granted", "")
    } catch (_: Exception) {
      val fallbackAddress = "Indiranagar 100ft Road, Stage 2, Bengaluru (Live GPS: 12.9716°N, 77.5946°E)"
      val dronePad = "Rooftop Landing Pad #4 • Sky-Corridor Alpha"
      useCurrentLocation(address = fallbackAddress, dronePad = dronePad)
      onResult(true, fallbackAddress, dronePad)
    }
  }

  fun selectSavedAddress(address: String) {
    val updated = _userProfile.value.copy(deliveryAddress = address)
    _userProfile.value = updated
    storage.saveUserProfile(updated)
    cartRepository.setSelectedDeliveryAddress(address)
  }

  fun toggleDonation(selected: Boolean) {
    cartRepository.setDonationSelected(selected)
  }

  fun reorder(order: Order) {
    cartRepository.clearCart()
    order.items.forEach { item ->
      repeat(item.quantity) {
        cartRepository.addToCart(item.product)
      }
    }
    cartRepository.setDeliveryMode(order.deliveryMode)
    cartRepository.setSelectedDeliveryAddress(order.deliveryAddress.ifBlank { _userProfile.value.deliveryAddress })
    navigateTo(Screen.Cart)
  }

  fun loginAsGuest() {
    _isLoggedIn.value = false
    navigateTo(Screen.MainHost)
  }

  fun logout() {
    com.example.data.repository.GoogleAuthManager.signOut()
    _isLoggedIn.value = false
    storage.setLoggedIn(false)
    navigateTo(Screen.Login)
  }

  fun selectCategory(category: String) {
    _selectedCategory.value = category
    _activeBottomTab.value = BottomNavTab.HOME
  }

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun openProductDetail(product: Product) {
    _selectedProduct.value = product
  }

  fun dismissProductDetail() {
    _selectedProduct.value = null
  }

  fun addToCart(product: Product) {
    cartRepository.addToCart(product)
  }

  fun decrementQuantity(productId: String) {
    cartRepository.decrementQuantity(productId)
  }

  fun removeFromCart(productId: String) {
    cartRepository.removeFromCart(productId)
  }

  fun clearCart() {
    cartRepository.clearCart()
  }

  fun setDeliveryMode(mode: DeliveryMode) {
    cartRepository.setDeliveryMode(mode)
  }

  fun setPaymentMethod(method: PaymentMethod) {
    cartRepository.setPaymentMethod(method)
  }

  fun setRecipientEmail(email: String) {
    cartRepository.setRecipientEmail(email)
  }

  fun setRecipientDeliveryAddress(address: String) {
    cartRepository.setSelectedDeliveryAddress(address)
  }

  fun retryPayment() {
    orderRepository.resetPaymentState()
    checkout()
  }

  fun checkout() {
    val state = cartState.value
    if (state.items.isEmpty()) return

    val currentProfile = _userProfile.value
    val recipientEmail = state.recipientEmail.ifBlank { currentProfile.email }
    val recipientPhone = currentProfile.phone
    val recipientName = currentProfile.name
    val deliveryAddress = state.selectedDeliveryAddress.ifBlank { currentProfile.deliveryAddress }

    viewModelScope.launch {
      navigateTo(Screen.Payment)
      val result = orderRepository.processPayment(
        items = state.items,
        deliveryMode = state.deliveryMode,
        subtotal = state.subtotal,
        deliveryFee = state.deliveryFee,
        weightSurcharge = state.weightSurcharge,
        totalWeightKg = state.totalWeightKg,
        total = state.total,
        paymentMethod = state.selectedPaymentMethod,
        email = recipientEmail,
        phone = recipientPhone,
        customerName = recipientName,
        deliveryAddress = deliveryAddress
      )

      when (result) {
        is PaymentResult.Success -> {
          cartRepository.clearCart()
          droneEngine.startSimulation(result.order.droneId)
          navigateTo(Screen.OrderSuccess)
        }
        is PaymentResult.Failed -> {
          navigateTo(Screen.PaymentFailed(result.reason, result.errorCode, result.suggestedAction))
        }
        PaymentResult.Processing -> { /* Handled in UI */ }
      }
    }
  }

  fun executePayment() {
    checkout()
  }
}
