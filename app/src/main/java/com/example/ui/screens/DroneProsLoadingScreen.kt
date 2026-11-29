package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.QuickMartLogoBadge
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CreamyBackground
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.PureWhiteCard
import com.example.ui.theme.QuickMartBlue
import com.example.ui.theme.QuickMartLime
import com.example.ui.theme.QuickMartOrange
import com.example.ui.theme.QuickMartOrangeSurface

data class DroneProSlide(
  val number: Int,
  val title: String,
  val subtitle: String,
  val description: String,
  val badgeText: String,
  val primaryColor: Color,
  val secondaryColor: Color,
  val icon: ImageVector
)

val droneSlides = listOf(
  DroneProSlide(
    number = 1,
    title = "Faster Deliveries",
    subtitle = "⚡ 8-Minute Direct Doorstep Landing",
    description = "Sky corridors completely bypass city road congestion. Groceries, milk, and snacks fly point-to-point at 58 km/h directly to your designated drone pad.",
    badgeText = "SPEED ADVANTAGE",
    primaryColor = QuickMartOrange,
    secondaryColor = QuickMartOrangeSurface,
    icon = Icons.Default.Bolt
  ),
  DroneProSlide(
    number = 2,
    title = "Eco Friendly Deliveries",
    subtitle = "🌱 100% Zero-Emission Electric Flight",
    description = "Powered by high-capacity electric lithium cells. Replaces road delivery traffic with zero carbon emissions and ultra-quiet aerodynamic rotors.",
    badgeText = "CLEAN PLANET",
    primaryColor = Color(0xFF059669),
    secondaryColor = Color(0xFFECFDF5),
    icon = Icons.Default.Eco
  ),
  DroneProSlide(
    number = 3,
    title = "No Risk of Accidents",
    subtitle = "🛡️ Safe Airspace with Zero Road Collisions",
    description = "Automated LiDAR sensors and geofenced neighborhood flight altitudes keep ground pedestrians and vehicles 100% collision-free and safe.",
    badgeText = "MAXIMUM SAFETY",
    primaryColor = QuickMartBlue,
    secondaryColor = Color(0xFFEBF1FF),
    icon = Icons.Default.Security
  )
)

@Composable
fun DroneProsLoadingScreen(
  onFinish: () -> Unit,
  modifier: Modifier = Modifier
) {
  var currentSlideIndex by remember { mutableIntStateOf(0) }
  val currentSlide = droneSlides[currentSlideIndex]

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = CreamyBackground,
    topBar = {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          QuickMartLogoBadge(size = 36.dp, shape = RoundedCornerShape(10.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Row {
              Text("Quick", fontWeight = FontWeight.Black, color = QuickMartBlue, fontSize = 16.sp)
              Text("Mart", fontWeight = FontWeight.Black, color = QuickMartLime, fontSize = 16.sp)
            }
            Text("SKY CORRIDOR", fontWeight = FontWeight.Bold, color = PitchBlack, fontSize = 9.sp, letterSpacing = 0.5.sp)
          }
        }

        // Mandatory Skip Button
        TextButton(
          onClick = onFinish,
          modifier = Modifier.testTag("skip_slides_button")
        ) {
          Text(
            text = "Skip",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = QuickMartOrange
          )
        }
      }
    }
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .padding(horizontal = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      Spacer(modifier = Modifier.height(10.dp))

      // Animated Slide Content
      AnimatedContent(
        targetState = currentSlide,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "slide_transition",
        modifier = Modifier.weight(1f)
      ) { slide ->
        Column(
          modifier = Modifier.fillMaxSize(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          // Slide number badge
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = slide.secondaryColor,
            border = androidx.compose.foundation.BorderStroke(1.dp, slide.primaryColor.copy(alpha = 0.3f))
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = slide.icon,
                contentDescription = null,
                tint = slide.primaryColor,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "${slide.number} of 3 • ${slide.badgeText}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = slide.primaryColor,
                letterSpacing = 0.4.sp
              )
            }
          }

          Spacer(modifier = Modifier.height(28.dp))

          // Big Graphic Visual Card
          Surface(
            shape = RoundedCornerShape(32.dp),
            color = PureWhiteCard,
            shadowElevation = 8.dp,
            border = androidx.compose.foundation.BorderStroke(1.5.dp, CardBorder),
            modifier = Modifier.size(220.dp)
          ) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.radialGradient(
                    colors = listOf(slide.secondaryColor, Color.White),
                    radius = 350f
                  )
                ),
              contentAlignment = Alignment.Center
            ) {
              // Drone illustration + slide icon
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                  modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(slide.primaryColor.copy(alpha = 0.12f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    painter = painterResource(id = R.drawable.ic_drone),
                    contentDescription = "Drone Delivery",
                    tint = slide.primaryColor,
                    modifier = Modifier.size(64.dp)
                  )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = slide.icon,
                    contentDescription = null,
                    tint = slide.primaryColor,
                    modifier = Modifier.size(18.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "Advantage #${slide.number}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = slide.primaryColor
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(32.dp))

          // Title
          Text(
            text = "${slide.number}. ${slide.title}",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = PitchBlack,
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(8.dp))

          // Subtitle
          Text(
            text = slide.subtitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = slide.primaryColor,
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Description
          Text(
            text = slide.description,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF4B5563),
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
            modifier = Modifier.padding(horizontal = 12.dp)
          )
        }
      }

      // Bottom Section: Dots and Action Buttons
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        // Exactly 3 dots for the 3 slides
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          repeat(3) { index ->
            val isActive = index == currentSlideIndex
            Box(
              modifier = Modifier
                .height(8.dp)
                .width(if (isActive) 24.dp else 8.dp)
                .clip(CircleShape)
                .background(if (isActive) QuickMartOrange else Color(0xFFD1D5DB))
            )
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Navigation Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          if (currentSlideIndex > 0) {
            OutlinedButton(
              onClick = { currentSlideIndex -= 1 },
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier
                .weight(1f)
                .height(52.dp)
            ) {
              Text("Back", fontWeight = FontWeight.Bold, color = PitchBlack)
            }
          }

          Button(
            onClick = {
              if (currentSlideIndex < 2) {
                currentSlideIndex += 1
              } else {
                onFinish()
              }
            },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = QuickMartOrange),
            modifier = Modifier
              .weight(if (currentSlideIndex > 0) 1.5f else 1f)
              .height(52.dp)
              .testTag("next_slide_button")
          ) {
            Text(
              text = if (currentSlideIndex == 2) "Get Started" else "Next Advantage",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }
    }
  }
}
