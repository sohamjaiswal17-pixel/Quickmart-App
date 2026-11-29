package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardBorder
import com.example.ui.theme.PureWhiteCard
import com.example.ui.theme.QuickMartBlue
import com.example.ui.theme.QuickMartOrange
import com.example.ui.theme.QuickMartOrangeSurface

@Composable
fun OutOfStockNotice(
  productName: String,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier
) {
  var isNotified by remember { mutableStateOf(false) }

  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 0.95f,
    targetValue = 1.05f,
    animationSpec = infiniteRepeatable(
      animation = tween(1200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "dronePulse"
  )

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(24.dp))
      .border(1.dp, CardBorder, RoundedCornerShape(24.dp))
      .testTag("out_of_stock_notice"),
    color = PureWhiteCard,
    shadowElevation = 8.dp
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Animated friendly drone restock beacon
      Box(
        modifier = Modifier
          .size(80.dp)
          .scale(pulseScale)
          .clip(CircleShape)
          .background(QuickMartOrangeSurface),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          painter = painterResource(id = R.drawable.ic_drone),
          contentDescription = "Restock Drone Inbound",
          tint = QuickMartOrange,
          modifier = Modifier.size(44.dp)
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFFFEF3C7))
          .padding(horizontal = 10.dp, vertical = 4.dp)
      ) {
        Text(
          text = "RESTOCK IN FLIGHT",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFFB45309),
          fontWeight = FontWeight.ExtraBold,
          fontSize = 11.sp
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = "Flying in Fresh Supply!",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF111827),
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = "\"$productName\" is momentarily sold out. A dedicated QuickMart replenishment drone is currently transiting from Regional Depot Charlie.",
        style = MaterialTheme.typography.bodyMedium,
        color = Color(0xFF6B7280),
        textAlign = TextAlign.Center,
        lineHeight = 20.sp
      )

      Spacer(modifier = Modifier.height(20.dp))

      Button(
        onClick = { isNotified = !isNotified },
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = if (isNotified) Color(0xFF10B981) else QuickMartOrange
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("notify_restock_button")
      ) {
        Icon(
          imageVector = if (isNotified) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
          contentDescription = null,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = if (isNotified) "Restock Alert Active (Push + Email)" else "Notify Me When Restocked",
          fontWeight = FontWeight.Bold
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedButton(
        onClick = onDismiss,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(44.dp)
      ) {
        Text("Browse Available Inventory", color = Color(0xFF374151))
      }
    }
  }
}
