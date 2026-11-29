package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.QuickMartOrange
import com.example.ui.theme.QuickMartOrangeSurface
import com.example.ui.theme.WarningAmber

@Composable
fun DynamicWeightBanner(
  totalWeightKg: Double,
  isSurchargeApplied: Boolean,
  weightSurchargeAmount: Double,
  modifier: Modifier = Modifier
) {
  var showTooltip by remember { mutableStateOf(false) }
  val progress = (totalWeightKg / 2.0).toFloat().coerceIn(0f, 1.5f)

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .border(
        width = 1.dp,
        color = if (isSurchargeApplied) QuickMartOrange else Color(0xFFE5E7EB),
        shape = RoundedCornerShape(16.dp)
      )
      .testTag("dynamic_weight_banner"),
    color = if (isSurchargeApplied) QuickMartOrangeSurface else Color(0xFFF9FAFB)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(if (isSurchargeApplied) QuickMartOrange else Color(0xFFE5E7EB)),
            contentAlignment = Alignment.Center
          ) {
            if (isSurchargeApplied) {
              Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Heavy Surcharge",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
              )
            } else {
              Icon(
                painter = painterResource(id = R.drawable.ic_drone),
                contentDescription = "Drone Payload Weight",
                tint = Color(0xFF4B5563),
                modifier = Modifier.size(20.dp)
              )
            }
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = if (isSurchargeApplied) "Heavy-Lift Payload (>2.0kg)" else "Drone Payload Weight",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = if (isSurchargeApplied) QuickMartOrange else Color(0xFF1F2937)
            )
            Text(
              text = String.format("%.2f kg of 2.00 kg base threshold", totalWeightKg),
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFF6B7280)
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { showTooltip = !showTooltip }
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Text(
            text = if (isSurchargeApplied) "+20% Surcharge" else "Standard Rate",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (isSurchargeApplied) QuickMartOrange else Color(0xFF059669)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = Icons.Default.Info,
            contentDescription = "Surcharge info",
            modifier = Modifier.size(16.dp),
            tint = if (isSurchargeApplied) QuickMartOrange else Color(0xFF6B7280)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Animated progress gauge
      LinearProgressIndicator(
        progress = { (progress / 1.5f).coerceIn(0f, 1f) },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(3.dp)),
        color = if (isSurchargeApplied) QuickMartOrange else Color(0xFF10B981),
        trackColor = Color(0xFFE5E7EB)
      )

      AnimatedVisibility(
        visible = showTooltip || isSurchargeApplied,
        enter = fadeIn(),
        exit = fadeOut()
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .padding(12.dp)
        ) {
          Text(
            text = if (isSurchargeApplied) {
              "⚖️ Heavy-Item Surcharge Active: Your cart payload is ${String.format("%.2f", totalWeightKg)} kg (>2.0kg limit). QuickMart automatically applies a +20% (+₹${String.format("%.2f", weightSurchargeAmount)}) drone battery stabilization fee for aerial safety."
            } else {
              "💡 Payload Tip: Autonomous drones carry up to 2.00 kg at our base flat rate. Adding items past 2.00 kg incurs an automatic 20% heavy-lift surcharge."
            },
            style = MaterialTheme.typography.bodySmall,
            lineHeight = 18.sp,
            color = Color(0xFF374151)
          )
        }
      }
    }
  }
}
