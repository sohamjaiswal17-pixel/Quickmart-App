package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.QuickMartViewModel
import com.example.ui.components.LocationDeliveryCard
import com.example.ui.components.ThemeSwitch
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricOrange
import com.example.ui.theme.GlossyDarkHeaderGradient
import com.example.ui.theme.GlossyPitchBorder
import com.example.ui.theme.GlossyPitchBorderHighlight
import com.example.ui.theme.GlossyPitchCard
import com.example.ui.theme.GlossyPitchFieldBg
import com.example.ui.theme.GlossyPitchSurface
import com.example.ui.theme.GlossyPurple
import com.example.ui.theme.GlossyPurpleDark
import com.example.ui.theme.GlossyPurpleSurface
import com.example.ui.theme.PitchBlackOled
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.TextMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
  viewModel: QuickMartViewModel,
  onProceedToCatalog: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
  val scope = rememberCoroutineScope()

  var isGoogleSigningIn by remember { mutableStateOf(false) }
  var googleSignInSuccessMsg by remember { mutableStateOf<String?>(null) }

  var emailInput by remember { mutableStateOf("") }
  var phoneInput by remember { mutableStateOf("") }
  var manualAddress by remember { mutableStateOf("") }
  var selectedLocationType by remember { mutableStateOf("Home") }
  var houseOwnerName by remember { mutableStateOf("") }

  var isChoosingLocation by remember { mutableStateOf(false) }
  var isGpsDetected by remember { mutableStateOf(false) }
  var detectedLocationAddress by remember { mutableStateOf("Select delivery location or use GPS") }

  val headerGradient = if (isDarkMode) {
    GlossyDarkHeaderGradient
  } else {
    Brush.verticalGradient(
      colors = listOf(GlossyPurple, GlossyPurpleDark, Color(0xFF4A0066))
    )
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(headerGradient)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .verticalScroll(rememberScrollState())
    ) {
      // Top row with Sun/Moon theme switch
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 16.dp, start = 20.dp, end = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = PureWhite.copy(alpha = 0.18f)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              painter = painterResource(id = R.drawable.ic_drone),
              contentDescription = null,
              tint = PureWhite,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "SKY-CORRIDOR ACTIVE",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = PureWhite,
              fontSize = 10.sp,
              letterSpacing = 0.5.sp
            )
          }
        }

        // Sun & Moon mode switch
        ThemeSwitch(
          isDarkMode = isDarkMode,
          onToggle = { viewModel.toggleDarkMode() }
        )
      }

      // 1. Header Section with Logo & Brand
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 16.dp, bottom = 24.dp, start = 24.dp, end = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        // Tile icon with yellow lightning bolt
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = PureWhite,
          shadowElevation = 8.dp,
          modifier = Modifier.size(68.dp)
        ) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.linearGradient(
                  colors = listOf(Color(0xFFFFEE55), Color(0xFFFFB703))
                )
              ),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Bolt,
              contentDescription = "QuickMart Lightning",
              tint = DeepObsidian,
              modifier = Modifier.size(42.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = "QuickMart",
          style = MaterialTheme.typography.headlineLarge,
          fontWeight = FontWeight.Black,
          color = PureWhite,
          letterSpacing = (-0.5).sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = "Groceries delivered in 10 minutes via Autonomous Drones",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = PureWhite.copy(alpha = 0.92f),
          textAlign = TextAlign.Center,
          fontSize = 13.sp
        )
      }

      // 2. White Card with heavy rounded top corners
      Surface(
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 16.dp,
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f, fill = false)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 26.dp)
        ) {
          Text(
            text = "Sign in to QuickMart",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Connect with Google or set up your delivery coordinates.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
          )

          Spacer(modifier = Modifier.height(18.dp))

          // ==========================================
          // PROMINENT "CONTINUE WITH GOOGLE" BUTTON
          // ==========================================
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isDarkMode) GlossyPitchCard else PureWhite,
            border = androidx.compose.foundation.BorderStroke(
              1.5.dp,
              if (isDarkMode) GlossyPitchBorderHighlight else Color(0xFFDADCE0)
            ),
            shadowElevation = if (isDarkMode) 0.dp else 3.dp,
            modifier = Modifier
              .fillMaxWidth()
              .height(54.dp)
              .clip(RoundedCornerShape(16.dp))
              .clickable {
                viewModel.navigateTo(com.example.ui.Screen.GoogleOAuthConsent)
              }
              .testTag("google_sign_in_button")
          ) {
            Row(
              modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center
            ) {
              GoogleLogoIcon(modifier = Modifier.size(22.dp))
              Spacer(modifier = Modifier.width(12.dp))
              Text(
                text = "Continue with Google",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDarkMode) Color.White else Color(0xFF3C4043),
                fontSize = 15.sp
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // OR divider
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            HorizontalDivider(
              modifier = Modifier.weight(1f),
              color = if (isDarkMode) GlossyPitchBorder else CardBorder
            )
            Text(
              text = "  OR CONTINUE WITH LOCATION  ",
              style = MaterialTheme.typography.labelSmall,
              color = TextMuted,
              fontWeight = FontWeight.Bold,
              fontSize = 10.sp
            )
            HorizontalDivider(
              modifier = Modifier.weight(1f),
              color = if (isDarkMode) GlossyPitchBorder else CardBorder
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          // ========================================================
          // "CHOOSE CURRENT LOCATION FOR DELIVERY" (PERMISSION-PROTECTED GPS)
          // ========================================================
          LocationDeliveryCard(
            viewModel = viewModel,
            isDarkMode = isDarkMode,
            onLocationSelected = { address, pad ->
              manualAddress = address
              isGpsDetected = true
            }
          )

          Spacer(modifier = Modifier.height(18.dp))

          // Email Address Input
          OutlinedTextField(
            value = emailInput,
            onValueChange = { emailInput = it },
            label = { Text("Email Address (for order receipts)") },
            supportingText = {
              Text(
                text = "📩 Order receipts & delivery updates sent to your email",
                color = GlossyPurple,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
              )
            },
            leadingIcon = {
              Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = GlossyPurple)
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = GlossyPurple,
              unfocusedBorderColor = if (isDarkMode) GlossyPitchBorder else CardBorder,
              focusedTextColor = MaterialTheme.colorScheme.onSurface,
              unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
              focusedContainerColor = if (isDarkMode) GlossyPitchFieldBg else Color.Transparent,
              unfocusedContainerColor = if (isDarkMode) GlossyPitchFieldBg else Color.Transparent
            ),
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("login_email_input")
          )

          Spacer(modifier = Modifier.height(8.dp))

          // Mobile Number Input
          OutlinedTextField(
            value = phoneInput,
            onValueChange = { phoneInput = it.take(10) },
            label = { Text("Mobile Number") },
            prefix = { Text("+91 ", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
            leadingIcon = {
              Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = TextMuted)
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = GlossyPurple,
              unfocusedBorderColor = if (isDarkMode) GlossyPitchBorder else CardBorder,
              focusedTextColor = MaterialTheme.colorScheme.onSurface,
              unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
              focusedContainerColor = if (isDarkMode) GlossyPitchFieldBg else Color.Transparent,
              unfocusedContainerColor = if (isDarkMode) GlossyPitchFieldBg else Color.Transparent
            ),
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("login_phone_input")
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Street Address Input
          OutlinedTextField(
            value = manualAddress,
            onValueChange = { manualAddress = it },
            label = { Text("Delivery Address / Landing Pad") },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = GlossyPurple,
              unfocusedBorderColor = if (isDarkMode) GlossyPitchBorder else CardBorder,
              focusedTextColor = MaterialTheme.colorScheme.onSurface,
              unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
              focusedContainerColor = if (isDarkMode) GlossyPitchFieldBg else Color.Transparent,
              unfocusedContainerColor = if (isDarkMode) GlossyPitchFieldBg else Color.Transparent
            ),
            maxLines = 2,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("manual_address_input")
          )

          Spacer(modifier = Modifier.height(20.dp))

          // Start shopping Button
          Button(
            onClick = {
              val enteredEmail = emailInput.trim().ifBlank { "guest@quickmart.in" }
              val rawPhone = phoneInput.trim().ifBlank { "9876543210" }
              val formattedPhone = if (rawPhone.startsWith("+91")) rawPhone else "+91 $rawPhone"
              val enteredAddress = manualAddress.trim().ifBlank { "Indiranagar 100ft Road, Bengaluru" }
              val enteredName = if (houseOwnerName.isNotBlank()) houseOwnerName.trim() else "QuickMart Resident"

              viewModel.login(
                email = enteredEmail,
                name = enteredName,
                phone = formattedPhone,
                deliveryAddress = enteredAddress,
                dronePad = "Sky-Corridor Rooftop Pad #4",
                addressType = selectedLocationType,
                residentName = enteredName
              )
              onProceedToCatalog()
            },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GlossyPurple),
            modifier = Modifier
              .fillMaxWidth()
              .height(54.dp)
              .testTag("submit_login_button")
          ) {
            Text(
              text = "Start shopping →",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = PureWhite
            )
          }

          Spacer(modifier = Modifier.height(20.dp))

          // 3 Trust Badges
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            TrustBadge(icon = Icons.Default.Bolt, title = "10-min delivery", subtitle = "Sky Corridor")
            TrustBadge(icon = Icons.Default.Verified, title = "100% genuine", subtitle = "Daily Fresh")
            TrustBadge(icon = Icons.Default.Lock, title = "Secure payment", subtitle = "UPI & Cards")
          }

          // Leave extra space at the bottom for phone's navigation buttons
          Spacer(modifier = Modifier.height(24.dp))
          Spacer(modifier = Modifier.navigationBarsPadding())
        }
      }
    }
  }
}

/**
 * Pixel-perfect Google 'G' 4-color icon
 */
@Composable
private fun GoogleLogoIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val sizePx = size.minDimension
    val stroke = sizePx * 0.18f
    val radius = (sizePx - stroke) / 2f
    val center = Offset(size.width / 2f, size.height / 2f)

    // Blue arc (Right top & right bar)
    drawArc(
      color = Color(0xFF4285F4),
      startAngle = -45f,
      sweepAngle = 90f,
      useCenter = false,
      topLeft = Offset(center.x - radius, center.y - radius),
      size = Size(radius * 2, radius * 2),
      style = Stroke(width = stroke, cap = StrokeCap.Round)
    )

    // Green arc (Bottom)
    drawArc(
      color = Color(0xFF34A853),
      startAngle = 45f,
      sweepAngle = 90f,
      useCenter = false,
      topLeft = Offset(center.x - radius, center.y - radius),
      size = Size(radius * 2, radius * 2),
      style = Stroke(width = stroke, cap = StrokeCap.Round)
    )

    // Yellow arc (Bottom left)
    drawArc(
      color = Color(0xFFFBBC05),
      startAngle = 135f,
      sweepAngle = 90f,
      useCenter = false,
      topLeft = Offset(center.x - radius, center.y - radius),
      size = Size(radius * 2, radius * 2),
      style = Stroke(width = stroke, cap = StrokeCap.Round)
    )

    // Red arc (Top)
    drawArc(
      color = Color(0xFFEA4335),
      startAngle = 225f,
      sweepAngle = 90f,
      useCenter = false,
      topLeft = Offset(center.x - radius, center.y - radius),
      size = Size(radius * 2, radius * 2),
      style = Stroke(width = stroke, cap = StrokeCap.Round)
    )

    // Blue crossbar
    drawLine(
      color = Color(0xFF4285F4),
      start = Offset(center.x, center.y),
      end = Offset(center.x + radius, center.y),
      strokeWidth = stroke,
      cap = StrokeCap.Round
    )
  }
}

@Composable
private fun TrustBadge(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.padding(horizontal = 4.dp)
  ) {
    Box(
      modifier = Modifier
        .size(36.dp)
        .clip(CircleShape)
        .background(GlossyPurpleSurface),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = GlossyPurple,
        modifier = Modifier.size(18.dp)
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
      fontSize = 11.sp
    )
    Text(
      text = subtitle,
      style = MaterialTheme.typography.labelSmall,
      color = TextMuted,
      fontSize = 10.sp
    )
  }
}
