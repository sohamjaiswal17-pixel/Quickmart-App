package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.BottomNavTab
import com.example.ui.QuickMartViewModel
import com.example.ui.components.GoogleLogoIcon
import com.example.ui.components.LocationDeliveryCard
import com.example.ui.components.QuickMartLogoBadge
import com.example.ui.components.ThemeSwitch
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GlossyDarkHeaderGradient
import com.example.ui.theme.GlossyPitchBorder
import com.example.ui.theme.GlossyPitchBorderHighlight
import com.example.ui.theme.GlossyPitchSurface
import com.example.ui.theme.GlossyPurple
import com.example.ui.theme.GlossyPurpleDark
import com.example.ui.theme.GlossyPurpleSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface

@Composable
fun AccountScreen(
  viewModel: QuickMartViewModel,
  modifier: Modifier = Modifier
) {
  val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
  val pastOrders by viewModel.pastOrders.collectAsStateWithLifecycle()
  val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
  val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()

  var expandedMenuSection by remember { mutableStateOf<String?>(null) }

  Surface(
    modifier = modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.background
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
    ) {
      // 1. Purple (#c800ff) or Glossy Obsidian Top Profile Section
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .background(if (isDarkMode) GlossyDarkHeaderGradient else Brush.verticalGradient(listOf(GlossyPurple, GlossyPurpleDark, Color(0xFF4A0066)))),
        color = Color.Transparent,
        shadowElevation = if (isDarkMode) 0.dp else 6.dp
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 36.dp, bottom = 24.dp, start = 20.dp, end = 20.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              if (!userProfile.profilePicUrl.isNullOrBlank()) {
                AsyncImage(
                  model = userProfile.profilePicUrl,
                  contentDescription = "User Avatar",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .border(2.dp, PureWhite, CircleShape)
                )
              } else {
                Box(
                  modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(PureWhite),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "User Avatar",
                    tint = GlossyPurple,
                    modifier = Modifier.size(56.dp)
                  )
                }
              }
              Spacer(modifier = Modifier.width(14.dp))
              Column {
                Text(
                  text = userProfile.name.ifBlank { "Guest User" },
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Black,
                  color = PureWhite
                )
                if (userProfile.phone.isNotBlank()) {
                  Text(
                    text = userProfile.phone,
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.88f)
                  )
                }
                Text(
                  text = userProfile.email.ifBlank { "Sign in to sync your profile" },
                  style = MaterialTheme.typography.bodySmall,
                  color = PureWhite.copy(alpha = 0.95f),
                  fontWeight = FontWeight.Bold
                )
              }
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              ThemeSwitch(
                isDarkMode = isDarkMode,
                onToggle = viewModel::toggleDarkMode
              )
              QuickMartLogoBadge(
                size = 40.dp,
                shape = RoundedCornerShape(12.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Drone Landing Zone Pill inside Purple Header
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = PureWhite.copy(alpha = 0.18f),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                painter = painterResource(id = R.drawable.ic_drone),
                contentDescription = null,
                tint = PureWhite,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "Assigned Sky-Corridor Drone Pad",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = PureWhite.copy(alpha = 0.85f),
                  fontSize = 10.sp
                )
                Text(
                  text = userProfile.dronePad,
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.Black,
                  color = PureWhite,
                  fontSize = 12.sp
                )
              }
            }
          }
        }
      }

      // 2. Menu List (Orders, Saved Addresses, Payment Methods, Help)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        Text(
          text = "Account Menu",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Black,
          color = if (isDarkMode) Color.White else DeepObsidian
        )

        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          shadowElevation = if (isDarkMode) 0.dp else 2.dp,
          modifier = Modifier.fillMaxWidth()
        ) {
          Column {
            // Menu Item 1: Orders
            AccountMenuItem(
              icon = Icons.Default.ReceiptLong,
              title = "Orders",
              subtitle = "${pastOrders.size} total drone dispatches & flight history",
              badge = if (pastOrders.isNotEmpty()) "${pastOrders.size} Orders" else null,
              onClick = { viewModel.setBottomTab(BottomNavTab.ORDERS) }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(horizontal = 16.dp))

            // Menu Item 2: Saved Addresses
            AccountMenuItem(
              icon = Icons.Default.LocationOn,
              title = "Saved Addresses",
              subtitle = "${userProfile.savedAddresses.size} landing pads & delivery addresses",
              onClick = {
                expandedMenuSection = if (expandedMenuSection == "addresses") null else "addresses"
              }
            )

            AnimatedVisibility(visible = expandedMenuSection == "addresses") {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(if (isDarkMode) GlossyPitchSurface else SoftSurface)
                  .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                // "Choose current location for delivery" Option with Location Permission
                LocationDeliveryCard(
                  viewModel = viewModel,
                  isDarkMode = isDarkMode,
                  onLocationSelected = { address, pad ->
                    viewModel.useCurrentLocation(address = address, dronePad = pad)
                  }
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Saved Delivery Addresses:",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (userProfile.savedAddresses.isEmpty()) {
                  Text(
                    text = "No saved addresses yet. Tap above to detect your current location.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                } else {
                  userProfile.savedAddresses.forEach { addr ->
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = MaterialTheme.colorScheme.surface,
                      border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                      modifier = Modifier.fillMaxWidth()
                    ) {
                      Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = GlossyPurple, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = addr, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                      }
                    }
                  }
                }
              }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(horizontal = 16.dp))

            // Menu Item 3: Payment Methods
            AccountMenuItem(
              icon = Icons.Default.CreditCard,
              title = "Payment Methods",
              subtitle = "UPI (GPay, PhonePe, Paytm) & Cards configured",
              onClick = {
                expandedMenuSection = if (expandedMenuSection == "payment") null else "payment"
              }
            )

            AnimatedVisibility(visible = expandedMenuSection == "payment") {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(if (isDarkMode) GlossyPitchSurface else SoftSurface)
                  .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                listOf(
                  "UPI Instant (Google Pay, PhonePe, Paytm, BHIM)" to Icons.Default.QrCode,
                  "Credit / Debit Card (Visa, Mastercard, RuPay)" to Icons.Default.CreditCard
                ).forEach { (desc, icon) ->
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    Row(
                      modifier = Modifier.padding(12.dp),
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Icon(imageVector = icon, contentDescription = null, tint = GlossyPurple, modifier = Modifier.size(18.dp))
                      Spacer(modifier = Modifier.width(10.dp))
                      Text(text = desc, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    }
                  }
                }
              }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(horizontal = 16.dp))

            // Menu Item 4: Help
            AccountMenuItem(
              icon = Icons.Default.Headphones,
              title = "Help & Sky Support",
              subtitle = "24/7 autonomous flight assistance & FAQs",
              onClick = {
                expandedMenuSection = if (expandedMenuSection == "help") null else "help"
              }
            )

            AnimatedVisibility(visible = expandedMenuSection == "help") {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(if (isDarkMode) GlossyPitchSurface else SoftSurface)
                  .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Text(
                  text = "🛰️ QuickMart Autonomous Sky Corridors operate under DGCA Drone Rules 2021. For real-time flight assistance, contact QuickMart Support.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  lineHeight = 18.sp
                )
              }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(horizontal = 16.dp))

            // Menu Item 5: Theme & Appearance
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.toggleDarkMode() }
                .padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(GlossyPurpleSurface),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.Brightness4,
                  contentDescription = "Theme",
                  tint = GlossyPurple,
                  modifier = Modifier.size(20.dp)
                )
              }

              Spacer(modifier = Modifier.width(12.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Display Theme (Light / Dark)",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = if (isDarkMode) "Night Sky Dark Mode Active" else "Bright Sun Light Mode Active",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  fontSize = 11.sp
                )
              }

              ThemeSwitch(
                isDarkMode = isDarkMode,
                onToggle = viewModel::toggleDarkMode
              )
            }
          }
        }

        // Google Account Linked Status Card
        var googleFeedbackMsg by remember { mutableStateOf<String?>(null) }

        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          shadowElevation = if (isDarkMode) 0.dp else 2.dp,
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (isDarkMode) GlossyPitchSurface else PureWhite)
                    .border(1.dp, if (isDarkMode) GlossyPitchBorder else Color(0xFFDADCE0), CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  GoogleLogoIcon(modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = "Google Account",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                      modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFE8F0FE))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                      Text(
                        text = if (userProfile.isGoogleLinked) "LINKED" else "UNLINKED",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF1967D2),
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                      )
                    }
                  }
                  Text(
                    text = if (userProfile.email.isNotBlank()) userProfile.email else "No Google account linked",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF5F6368),
                    fontSize = 11.sp
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (isDarkMode) GlossyPitchSurface else PureWhite,
              border = androidx.compose.foundation.BorderStroke(
                1.5.dp,
                if (isDarkMode) GlossyPitchBorderHighlight else Color(0xFFDADCE0)
              ),
              shadowElevation = if (isDarkMode) 0.dp else 2.dp,
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                  viewModel.navigateTo(com.example.ui.Screen.GoogleOAuthConsent)
                }
                .testTag("google_sign_in_button")
            ) {
              Row(
                modifier = Modifier
                  .fillMaxSize()
                  .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
              ) {
                GoogleLogoIcon(modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = if (userProfile.isGoogleLinked) "Switch Account via Google OAuth" else "Sign in with Google OAuth",
                  fontWeight = FontWeight.Bold,
                  color = if (isDarkMode) Color.White else Color(0xFF3C4043),
                  fontSize = 14.sp
                )
              }
            }

            if (googleFeedbackMsg != null) {
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "✓ $googleFeedbackMsg",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF10B981),
                fontWeight = FontWeight.Bold
              )
            }
          }
        }

        // Sign Out / Session Action
        if (isLoggedIn) {
          OutlinedButton(
            onClick = { viewModel.logout() },
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF4444)),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("sign_out_button")
          ) {
            Text("Sign Out", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
          }
        }

        Text(
          text = "QuickMart • v1.0",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))
        Spacer(modifier = Modifier.navigationBarsPadding())
      }
    }
  }
}

@Composable
private fun AccountMenuItem(
  icon: ImageVector,
  title: String,
  subtitle: String,
  badge: String? = null,
  onClick: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(40.dp)
        .clip(CircleShape)
        .background(GlossyPurpleSurface),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = GlossyPurple,
        modifier = Modifier.size(20.dp)
      )
    }

    Spacer(modifier = Modifier.width(12.dp))

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 11.sp
      )
    }

    if (badge != null) {
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = GlossyPurpleSurface
      ) {
        Text(
          text = badge,
          style = MaterialTheme.typography.labelSmall,
          color = GlossyPurple,
          fontWeight = FontWeight.Black,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
      }
      Spacer(modifier = Modifier.width(6.dp))
    }

    Icon(
      imageVector = Icons.Default.ChevronRight,
      contentDescription = null,
      tint = Color(0xFF94A3B8),
      modifier = Modifier.size(20.dp)
    )
  }
}
