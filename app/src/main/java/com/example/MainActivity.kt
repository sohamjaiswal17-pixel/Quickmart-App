package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.repository.PaymentResult
import com.example.ui.QuickMartViewModel
import com.example.ui.Screen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.DroneProsLoadingScreen
import com.example.ui.screens.DroneTrackingScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MainHostScreen
import com.example.ui.screens.OrderSuccessScreen
import com.example.ui.screens.PaymentFailedScreen
import com.example.ui.screens.PaymentProcessingScreen
import com.example.ui.screens.ProductDetailDialog
import com.example.ui.theme.CreamyBackground
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  private val viewModel: QuickMartViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    handleOAuthIntent(intent)
    setContent {
      val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
      MyApplicationTheme(darkTheme = isDarkMode) {
        QuickMartApp(viewModel = viewModel)
      }
    }
  }

  override fun onNewIntent(intent: android.content.Intent) {
    super.onNewIntent(intent)
    handleOAuthIntent(intent)
  }

  private fun handleOAuthIntent(intent: android.content.Intent?) {
    val data = intent?.data ?: return
    val email = data.getQueryParameter("email")
    if (!email.isNullOrBlank()) {
      viewModel.loginWithGoogle(email = email, name = email.substringBefore('@'))
    }
  }
}

@Composable
fun QuickMartApp(viewModel: QuickMartViewModel) {
  val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
  val selectedProduct by viewModel.selectedProduct.collectAsStateWithLifecycle()
  val cartState by viewModel.cartState.collectAsStateWithLifecycle()
  val activeOrder by viewModel.activeOrder.collectAsStateWithLifecycle()
  val paymentState by viewModel.paymentState.collectAsStateWithLifecycle()

  Surface(
    modifier = Modifier.fillMaxSize(),
    color = androidx.compose.material3.MaterialTheme.colorScheme.background
  ) {
    Crossfade(targetState = currentScreen, label = "screenTransition") { screen ->
      when (screen) {
        is Screen.Onboarding -> {
          DroneProsLoadingScreen(
            onFinish = { viewModel.navigateTo(Screen.Login) }
          )
        }
        is Screen.Login -> {
          LoginScreen(
            viewModel = viewModel,
            onProceedToCatalog = { viewModel.navigateTo(Screen.MainHost) }
          )
        }
        is Screen.GoogleOAuthConsent -> {
          com.example.ui.screens.GoogleOAuthConsentScreen(
            viewModel = viewModel,
            onConsentGranted = { email, name, avatarUrl ->
              viewModel.loginWithGoogle(email = email, name = name, photoUrl = avatarUrl)
              viewModel.navigateTo(Screen.MainHost)
            },
            onCancel = {
              viewModel.navigateTo(Screen.Login)
            }
          )
        }
        is Screen.MainHost -> {
          MainHostScreen(
            viewModel = viewModel,
            onOpenCart = { viewModel.navigateTo(Screen.Cart) },
            onOpenLogin = { viewModel.navigateTo(Screen.Login) },
            onOpenFullDroneTracking = { viewModel.navigateTo(Screen.DroneTrackingFull) }
          )
        }
        is Screen.Cart -> {
          CartScreen(
            viewModel = viewModel,
            onBack = { viewModel.navigateTo(Screen.MainHost) },
            onProceedToPayment = { viewModel.executePayment() }
          )
        }
        is Screen.Payment -> {
          PaymentProcessingScreen(
            amount = cartState.total,
            methodName = cartState.selectedPaymentMethod.title
          )
        }
        is Screen.PaymentFailed -> {
          PaymentFailedScreen(
            reason = screen.reason,
            errorCode = screen.code,
            suggestedAction = screen.action,
            onRetry = { viewModel.retryPayment() },
            onChangePaymentMethod = { viewModel.navigateTo(Screen.Cart) },
            onReturnToCart = { viewModel.navigateTo(Screen.Cart) }
          )
        }
        is Screen.OrderSuccess -> {
          val order = activeOrder
          val emailMsg = (paymentState as? PaymentResult.Success)?.emailMessage ?: "Order receipt confirmed"
          if (order != null) {
            OrderSuccessScreen(
              order = order,
              emailMessage = emailMsg,
              onTrackDrone = { viewModel.navigateTo(Screen.DroneTrackingFull) },
              onReturnHome = { viewModel.navigateTo(Screen.MainHost) }
            )
          } else {
            MainHostScreen(
              viewModel = viewModel,
              onOpenCart = { viewModel.navigateTo(Screen.Cart) },
              onOpenLogin = { viewModel.navigateTo(Screen.Login) },
              onOpenFullDroneTracking = { viewModel.navigateTo(Screen.DroneTrackingFull) }
            )
          }
        }
        is Screen.DroneTrackingFull -> {
          DroneTrackingScreen(
            viewModel = viewModel,
            onBack = { viewModel.navigateTo(Screen.MainHost) }
          )
        }
      }
    }

    // Product Detail or Out of Stock Modal
    selectedProduct?.let { product ->
      val inCart = cartState.items.find { it.product.id == product.id }?.quantity ?: 0
      val isWishlisted = viewModel.isInWishlist(product.id)
      ProductDetailDialog(
        product = product,
        cartQuantity = inCart,
        isWishlisted = isWishlisted,
        onAddToCart = { viewModel.addToCart(product) },
        onDecrement = { viewModel.decrementQuantity(product.id) },
        onToggleWishlist = { viewModel.toggleWishlist(product.id) },
        onDismiss = { viewModel.dismissProductDetail() }
      )
    }
  }
}
