package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CartItem
import com.example.data.model.PaymentMethod
import com.example.ui.QuickMartViewModel
import com.example.ui.components.DeliveryModeSelector
import com.example.ui.components.DynamicWeightBanner
import com.example.ui.components.LocationDeliveryCard
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CreamyBackground
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricOrange
import com.example.ui.theme.ElectricOrangeSurface
import com.example.ui.theme.GlossyPitchBorder
import com.example.ui.theme.GlossyPitchCard
import com.example.ui.theme.GlossyPitchFieldBg
import com.example.ui.theme.GlossyPitchSurface
import com.example.ui.theme.GlossyPurple
import com.example.ui.theme.GlossyPurpleSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PureWhiteCard
import com.example.ui.theme.SoftSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
  viewModel: QuickMartViewModel,
  onBack: () -> Unit,
  onProceedToPayment: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler { onBack() }

  val cartState by viewModel.cartState.collectAsStateWithLifecycle()
  val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
  val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

  var isAddressDropdownExpanded by remember { mutableStateOf(false) }
  var couponInputText by remember { mutableStateOf("FIRSTFREE") }
  var couponMessage by remember { mutableStateOf<String?>(null) }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              painter = painterResource(id = R.drawable.ic_drone),
              contentDescription = null,
              tint = PureWhite,
              modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "Shopping Cart (${cartState.itemCount})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = PureWhite
              )
              Text(
                text = "Payload: ${String.format("%.2f kg", cartState.totalWeightKg)} • Sky-Corridor DX-204",
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite.copy(alpha = 0.88f),
                fontSize = 11.sp
              )
            }
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("cart_back_button")) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = PureWhite
            )
          }
        },
        actions = {
          if (cartState.items.isNotEmpty()) {
            IconButton(
              onClick = { viewModel.clearCart() },
              modifier = Modifier.testTag("clear_cart_button")
            ) {
              Icon(
                imageVector = Icons.Default.DeleteOutline,
                contentDescription = "Clear Cart",
                tint = PureWhite
              )
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = GlossyPurple,
          titleContentColor = PureWhite
        )
      )
    },
    bottomBar = {
      // Bottom Sticky Checkout Bar
      if (cartState.items.isNotEmpty()) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          color = MaterialTheme.colorScheme.surface,
          shadowElevation = if (isDarkMode) 0.dp else 16.dp,
          border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .navigationBarsPadding()
              .padding(horizontal = 16.dp, vertical = 14.dp)
          ) {
            // Live price & weight summary
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = "₹${String.format("%.2f", cartState.total)}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    color = DeepObsidian
                  )
                  if (cartState.couponDiscount > 0) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "(Coupon Saved ₹${cartState.couponDiscount.toInt()})",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFF10B981),
                      fontWeight = FontWeight.Bold
                    )
                  }
                }
                Text(
                  text = "Payload: ${String.format("%.2f kg", cartState.totalWeightKg)} • ETA: 8-10 mins",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFF64748B),
                  fontSize = 11.sp
                )
              }

              // Glossy Purple Checkout CTA
              Button(
                onClick = onProceedToPayment,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GlossyPurple),
                modifier = Modifier
                  .height(50.dp)
                  .testTag("checkout_button")
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    painter = painterResource(id = R.drawable.ic_drone),
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(18.dp)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "Checkout →",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                  )
                }
              }
            }
          }
        }
      }
    }
  ) { paddingValues ->
    if (cartState.items.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues),
        contentAlignment = Alignment.Center
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(24.dp)
        ) {
          Box(
            modifier = Modifier
              .size(88.dp)
              .clip(CircleShape)
              .background(GlossyPurpleSurface),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.ShoppingBag,
              contentDescription = null,
              tint = GlossyPurple,
              modifier = Modifier.size(44.dp)
            )
          }
          Spacer(modifier = Modifier.height(18.dp))
          Text(
            text = "Your Cart is Empty",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Black,
            color = DeepObsidian
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Add fresh Indian sabzi, Amul dairy, namkeen, or snacks for instant 8-minute Sky-Corridor drone dispatch.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF64748B),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
          )
          Spacer(modifier = Modifier.height(22.dp))
          Button(
            onClick = onBack,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GlossyPurple),
            modifier = Modifier.height(48.dp)
          ) {
            Text("Browse 300+ Indian Groceries", color = PureWhite, fontWeight = FontWeight.Bold)
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues)
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }

        // 1. Dynamic Weight-Based Surcharge Banner (>2kg = +20% fee warning badge)
        item {
          DynamicWeightBanner(
            totalWeightKg = cartState.totalWeightKg,
            isSurchargeApplied = cartState.isHeavySurchargeApplied,
            weightSurchargeAmount = cartState.weightSurcharge
          )
        }

        // 2. Coupon Bar ("FIRSTFREE")
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhiteCard,
            border = androidx.compose.foundation.BorderStroke(
              width = if (cartState.appliedCoupon != null) 1.5.dp else 1.dp,
              color = if (cartState.appliedCoupon != null) Color(0xFF10B981) else ElectricOrange.copy(alpha = 0.5f)
            ),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth().testTag("coupon_bar_container")
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Default.LocalOffer,
                    contentDescription = null,
                    tint = if (cartState.appliedCoupon != null) Color(0xFF10B981) else ElectricOrange,
                    modifier = Modifier.size(20.dp)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = if (cartState.appliedCoupon != null) "Coupon Applied: ${cartState.appliedCoupon}" else "Have a Coupon Code?",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = DeepObsidian
                  )
                }

                if (cartState.appliedCoupon != null) {
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFECFDF5)
                  ) {
                    Text(
                      text = "-₹${cartState.couponDiscount.toInt()} OFF",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFF059669),
                      fontWeight = FontWeight.Black,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(8.dp))

              if (cartState.appliedCoupon != null) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "🎉 FIRSTFREE applied! 100% OFF Sky-Corridor Drone Delivery Fee",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF059669),
                    fontWeight = FontWeight.SemiBold
                  )
                  TextButton(onClick = { viewModel.removeCoupon() }) {
                    Text("Remove", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                  }
                }
              } else {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  OutlinedTextField(
                    value = couponInputText,
                    onValueChange = { couponInputText = it.uppercase() },
                    placeholder = { Text("Enter coupon (e.g. FIRSTFREE)", fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                      focusedBorderColor = ElectricOrange,
                      unfocusedBorderColor = CardBorder
                    ),
                    modifier = Modifier.weight(1f).height(48.dp)
                  )
                  Button(
                    onClick = {
                      val success = viewModel.applyCoupon(couponInputText)
                      couponMessage = if (success) "Applied FIRSTFREE!" else "Invalid coupon"
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricOrange),
                    modifier = Modifier.height(48.dp)
                  ) {
                    Text("Apply", color = PureWhite, fontWeight = FontWeight.Bold)
                  }
                }

                // Quick 1-Tap Coupon Pill
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                  modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                      couponInputText = "FIRSTFREE"
                      viewModel.applyCoupon("FIRSTFREE")
                    }
                    .padding(vertical = 2.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "💡 Tap to use FIRSTFREE for free drone delivery",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricOrange,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                  )
                }
              }
            }
          }
        }

        // 3. Item Management Breakdown
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Item Breakdown (${cartState.itemCount})",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Black,
              color = DeepObsidian
            )
            Text(
              text = "Total Payload: ${String.format("%.2f kg", cartState.totalWeightKg)}",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFF64748B),
              fontWeight = FontWeight.Medium
            )
          }
        }

        // Cart Items
        items(cartState.items, key = { it.product.id }) { item ->
          CartItemRow(
            cartItem = item,
            onIncrement = { viewModel.addToCart(item.product) },
            onDecrement = { viewModel.decrementQuantity(item.product.id) },
            onRemove = { viewModel.removeFromCart(item.product.id) }
          )
        }

        // 4. Autonomous Drone Transit Status (Strictly Drone Only)
        item {
          DeliveryModeSelector(
            selectedMode = cartState.deliveryMode,
            onSelectMode = viewModel::setDeliveryMode
          )
        }

        // 5. Choose Current Location for Delivery (Permission-Protected GPS)
        item {
          LocationDeliveryCard(
            viewModel = viewModel,
            isDarkMode = isDarkMode,
            onLocationSelected = { address, pad ->
              viewModel.useCurrentLocation(address = address, dronePad = pad)
            }
          )
        }

        // 6. Saved Address Dropdown Selector
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhiteCard,
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.LocationOn,
                  contentDescription = null,
                  tint = GlossyPurple,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Delivery Destination & Landing Pad",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = DeepObsidian
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Select from your saved residence coordinates or rooftop pads.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64748B)
              )
              Spacer(modifier = Modifier.height(10.dp))

              Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = SoftSurface,
                  border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isAddressDropdownExpanded = true }
                    .testTag("saved_address_dropdown_trigger")
                ) {
                  Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = cartState.selectedDeliveryAddress,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepObsidian,
                        maxLines = 1
                      )
                      Text(
                        text = "Landing Zone: ${userProfile.dronePad}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GlossyPurple,
                        fontSize = 11.sp
                      )
                    }
                    Icon(
                      imageVector = Icons.Default.ArrowDropDown,
                      contentDescription = "Expand addresses",
                      tint = DeepObsidian
                    )
                  }
                }

                DropdownMenu(
                  expanded = isAddressDropdownExpanded,
                  onDismissRequest = { isAddressDropdownExpanded = false },
                  modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                  if (userProfile.savedAddresses.isEmpty()) {
                    DropdownMenuItem(
                      text = {
                        Text(
                          text = "No saved addresses yet — use GPS above",
                          color = Color(0xFF64748B)
                        )
                      },
                      onClick = { isAddressDropdownExpanded = false }
                    )
                  } else {
                    userProfile.savedAddresses.forEach { addr ->
                      val isSelected = addr == cartState.selectedDeliveryAddress || addr.startsWith(cartState.selectedDeliveryAddress)
                      DropdownMenuItem(
                        text = {
                          Text(
                            text = addr,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) GlossyPurple else DeepObsidian
                          )
                        },
                        onClick = {
                          viewModel.selectSavedAddress(addr)
                          isAddressDropdownExpanded = false
                        }
                      )
                    }
                  }
                }
              }
            }
          }
        }

        // 6. Email Notification for Receipt
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhiteCard,
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.Email,
                  contentDescription = null,
                  tint = GlossyPurple,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Order Receipt Email",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = DeepObsidian
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Official receipt & delivery summary will be emailed to you on checkout.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64748B)
              )
              Spacer(modifier = Modifier.height(10.dp))
              OutlinedTextField(
                value = cartState.recipientEmail,
                onValueChange = viewModel::setRecipientEmail,
                label = { Text("Receipt Email Address", color = Color(0xFF64748B)) },
                placeholder = { Text("you@example.com") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = GlossyPurple,
                  unfocusedBorderColor = CardBorder,
                  focusedTextColor = DeepObsidian,
                  unfocusedTextColor = DeepObsidian
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("receipt_email_input")
              )
            }
          }
        }

        // 7. Allowed Payment Methods (UPI, Card)
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Payment Method",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = DeepObsidian
            )

            PaymentMethodTile(
              method = PaymentMethod.UPI,
              isSelected = cartState.selectedPaymentMethod == PaymentMethod.UPI,
              icon = Icons.Default.QrCode,
              onSelect = { viewModel.setPaymentMethod(PaymentMethod.UPI) }
            )

            PaymentMethodTile(
              method = PaymentMethod.CARD,
              isSelected = cartState.selectedPaymentMethod == PaymentMethod.CARD,
              icon = Icons.Default.CreditCard,
              onSelect = { viewModel.setPaymentMethod(PaymentMethod.CARD) }
            )
          }
        }

        // 8. Donation Checkbox for Underprivileged Boys
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFFFF7ED),
            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricOrange.copy(alpha = 0.5f)),
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .clickable { viewModel.toggleDonation(!cartState.isDonationSelected) }
              .testTag("donation_card")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Checkbox(
                checked = cartState.isDonationSelected,
                onCheckedChange = { viewModel.toggleDonation(it) },
                colors = CheckboxDefaults.colors(
                  checkedColor = ElectricOrange,
                  uncheckedColor = ElectricOrange
                ),
                modifier = Modifier.testTag("donation_checkbox")
              )
              Spacer(modifier = Modifier.width(8.dp))
              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Default.VolunteerActivism,
                    contentDescription = null,
                    tint = ElectricOrange,
                    modifier = Modifier.size(16.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "Donate ₹10 to Underprivileged Boys",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = DeepObsidian
                  )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = "Support nutrition, books, and shelter for underprivileged boys & young children in need.",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFF7C2D12),
                  fontSize = 11.sp
                )
              }
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "+₹10",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = ElectricOrange
              )
            }
          }
        }

        // 9. Total Price & Surcharge Breakdown
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhiteCard,
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "Payload & Price Calculation",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DeepObsidian
              )
              Spacer(modifier = Modifier.height(12.dp))

              BillRow("Items Subtotal", "₹${String.format("%.2f", cartState.subtotal)}")
              BillRow("Total Payload Weight", String.format("%.2f kg", cartState.totalWeightKg))

              if (cartState.totalSavings > 0) {
                BillRow(
                  label = "Catalog Discount Savings",
                  value = "-₹${String.format("%.2f", cartState.totalSavings)}",
                  isHighlighted = false,
                  customColor = Color(0xFF059669)
                )
              }

              BillRow(
                label = "Sky-Corridor Drone Delivery Fee",
                value = "₹${cartState.deliveryMode.baseFee.toInt()}"
              )

              if (cartState.appliedCoupon != null) {
                BillRow(
                  label = "Coupon Discount (${cartState.appliedCoupon})",
                  value = "-₹${String.format("%.2f", cartState.couponDiscount)}",
                  isHighlighted = false,
                  customColor = Color(0xFF059669)
                )
              }

              // Dynamic Weight Surcharge line
              if (cartState.isHeavySurchargeApplied) {
                BillRow(
                  label = "Dynamic Weight Surcharge (>2.0kg)",
                  value = "+₹${String.format("%.2f", cartState.weightSurcharge)} (+20%)",
                  isHighlighted = true,
                  customColor = ElectricOrange
                )
              } else {
                BillRow(
                  label = "Dynamic Weight Surcharge",
                  value = "₹0.00 (within 2kg free capacity)",
                  isHighlighted = false,
                  customColor = Color(0xFF059669)
                )
              }

              if (cartState.isDonationSelected) {
                BillRow(
                  label = "Donation (Underprivileged Boys)",
                  value = "+₹10.00",
                  isHighlighted = true,
                  customColor = ElectricOrange
                )
              }

              HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = CardBorder
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Grand Total",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Black,
                  color = DeepObsidian
                )
                Text(
                  text = "₹${String.format("%.2f", cartState.total)}",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Black,
                  color = DeepObsidian
                )
              }
            }
          }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
      }
    }
  }
}

@Composable
private fun CartItemRow(
  cartItem: CartItem,
  onIncrement: () -> Unit,
  onDecrement: () -> Unit,
  onRemove: () -> Unit
) {
  val surfaceColor = MaterialTheme.colorScheme.surface
  val isDarkSurface = surfaceColor != PureWhiteCard

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = surfaceColor,
    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shadowElevation = if (isDarkSurface) 0.dp else 1.dp,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("cart_item_${cartItem.product.id}")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(68.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(if (isDarkSurface) Color(0xFF07070B) else SoftSurface)
      ) {
        AsyncImage(
          model = cartItem.product.imageUrl,
          contentDescription = cartItem.product.name,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = cartItem.product.name,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1
        )
        Text(
          text = "${cartItem.product.formattedWeight} each • ${cartItem.product.category}",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFF64748B)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "₹${(cartItem.product.price * cartItem.quantity).toInt()}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Black,
            color = DeepObsidian
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "(${cartItem.product.formattedPrice} × ${cartItem.quantity})",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF94A3B8)
          )
        }
      }

      // Glossy Purple [- count +] Stepper
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .clip(RoundedCornerShape(10.dp))
          .background(GlossyPurple)
          .padding(horizontal = 4.dp, vertical = 2.dp)
      ) {
        IconButton(
          onClick = onDecrement,
          modifier = Modifier.size(26.dp).testTag("cart_decrement_${cartItem.product.id}")
        ) {
          Icon(
            imageVector = Icons.Default.Remove,
            contentDescription = "Decrease",
            tint = PureWhite,
            modifier = Modifier.size(14.dp)
          )
        }
        Text(
          text = "${cartItem.quantity}",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Black,
          color = PureWhite,
          modifier = Modifier.padding(horizontal = 6.dp)
        )
        IconButton(
          onClick = onIncrement,
          modifier = Modifier.size(26.dp).testTag("cart_increment_${cartItem.product.id}")
        ) {
          Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Increase",
            tint = PureWhite,
            modifier = Modifier.size(14.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun PaymentMethodTile(
  method: PaymentMethod,
  isSelected: Boolean,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  onSelect: () -> Unit
) {
  val surfaceColor = MaterialTheme.colorScheme.surface
  val isDarkSurface = surfaceColor != PureWhiteCard

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = if (isSelected) (if (isDarkSurface) GlossyPitchSurface else GlossyPurpleSurface) else surfaceColor,
    border = androidx.compose.foundation.BorderStroke(
      width = if (isSelected) 1.5.dp else 1.dp,
      color = if (isSelected) GlossyPurple else MaterialTheme.colorScheme.outline
    ),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onSelect)
      .testTag("payment_method_${method.name.lowercase()}")
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(CircleShape)
          .background(if (isSelected) GlossyPurple else (if (isDarkSurface) GlossyPitchFieldBg else SoftSurface)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (isSelected) PureWhite else (if (isDarkSurface) Color.White else DeepObsidian),
          modifier = Modifier.size(20.dp)
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = method.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = method.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontSize = 11.sp
        )
      }
      if (isSelected) {
        Icon(
          imageVector = Icons.Default.CheckCircle,
          contentDescription = "Selected",
          tint = GlossyPurple,
          modifier = Modifier.size(22.dp)
        )
      }
    }
  }
}

@Composable
private fun BillRow(
  label: String,
  value: String,
  isHighlighted: Boolean = false,
  customColor: Color = DeepObsidian
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 3.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = if (isHighlighted) customColor else Color(0xFF64748B),
      fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      color = customColor,
      fontWeight = if (isHighlighted) FontWeight.Black else FontWeight.Bold
    )
  }
}
