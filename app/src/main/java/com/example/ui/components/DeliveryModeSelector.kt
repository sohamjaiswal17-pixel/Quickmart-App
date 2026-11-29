package com.example.ui.components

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DeliveryMode
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricOrange
import com.example.ui.theme.GlossyPurple
import com.example.ui.theme.GlossyPurpleSurface
import com.example.ui.theme.PureWhiteCard

@Composable
fun DeliveryModeSelector(
  selectedMode: DeliveryMode = DeliveryMode.DRONE,
  onSelectMode: (DeliveryMode) -> Unit = {},
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Text(
      text = "Transit Method (Strictly Drone Delivery)",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = DeepObsidian
    )

    // Autonomous Sky-Corridor Drone Transit Card
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = PureWhiteCard,
      border = androidx.compose.foundation.BorderStroke(2.dp, GlossyPurple),
      shadowElevation = 2.dp,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("delivery_mode_drone")
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(GlossyPurpleSurface),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            painter = painterResource(id = R.drawable.ic_drone),
            contentDescription = "Sky-Corridor Drone DX-204",
            tint = GlossyPurple,
            modifier = Modifier.size(28.dp)
          )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "Sky-Corridor Drone (DX-204)",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Black,
              color = DeepObsidian
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(ElectricOrange)
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                text = "8 MINS",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 9.sp
              )
            }
          }

          Spacer(modifier = Modifier.height(2.dp))

          Text(
            text = "Altitude 42m • Airspeed 38 km/h • 100% Eco Electric",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF64748B),
            fontSize = 11.sp
          )

          Spacer(modifier = Modifier.height(4.dp))

          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "Flat Aerial Fee: ₹15",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = GlossyPurple
            )
            Text(
              text = " (Cheaper than road couriers)",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF10B981),
              fontWeight = FontWeight.SemiBold
            )
          }
        }

        Icon(
          imageVector = Icons.Default.CheckCircle,
          contentDescription = "Selected",
          tint = GlossyPurple,
          modifier = Modifier.size(24.dp)
        )
      }
    }
  }
}
