package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElectricOrange
import com.example.ui.theme.GlossyPurple
import com.example.ui.theme.PureWhite

/**
 * Sun & Moon theme toggle switch for switching between Light and Dark mode.
 */
@Composable
fun ThemeSwitch(
  isDarkMode: Boolean,
  onToggle: () -> Unit,
  modifier: Modifier = Modifier,
  showLabel: Boolean = false
) {
  val switchWidth = if (showLabel) 74.dp else 56.dp
  val switchHeight = 32.dp

  val backgroundBrush = if (isDarkMode) {
    Brush.horizontalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B)))
  } else {
    Brush.horizontalGradient(listOf(Color(0xFFFFB703), Color(0xFFFF8800)))
  }

  val thumbOffset by animateDpAsState(
    targetValue = if (isDarkMode) (if (showLabel) 44.dp else 26.dp) else 2.dp,
    animationSpec = tween(durationMillis = 250),
    label = "thumbOffset"
  )

  val thumbBg by animateColorAsState(
    targetValue = if (isDarkMode) Color(0xFF334155) else PureWhite,
    animationSpec = tween(250),
    label = "thumbBg"
  )

  Surface(
    modifier = modifier
      .width(switchWidth)
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onToggle)
      .testTag("theme_toggle_switch"),
    shape = RoundedCornerShape(20.dp),
    color = Color.Transparent,
    border = androidx.compose.foundation.BorderStroke(
      1.dp,
      if (isDarkMode) Color(0xFF475569) else Color(0xFFFFD166)
    )
  ) {
    Box(
      modifier = Modifier
        .background(backgroundBrush)
        .padding(3.dp),
      contentAlignment = Alignment.CenterStart
    ) {
      Row(
        modifier = Modifier.matchParentSize(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Sun on the left
        Box(
          modifier = Modifier
            .size(26.dp)
            .padding(start = 4.dp),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.LightMode,
            contentDescription = "Light Mode",
            tint = if (!isDarkMode) Color.Transparent else Color(0xFFFFE082).copy(alpha = 0.7f),
            modifier = Modifier.size(14.dp)
          )
        }

        // Moon on the right
        Box(
          modifier = Modifier
            .size(26.dp)
            .padding(end = 4.dp),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.DarkMode,
            contentDescription = "Dark Mode",
            tint = if (isDarkMode) Color.Transparent else Color.White.copy(alpha = 0.75f),
            modifier = Modifier.size(14.dp)
          )
        }
      }

      // Moving animated Thumb
      Box(
        modifier = Modifier
          .offset(x = thumbOffset)
          .size(26.dp)
          .clip(CircleShape)
          .background(thumbBg),
        contentAlignment = Alignment.Center
      ) {
        if (isDarkMode) {
          Icon(
            imageVector = Icons.Default.DarkMode,
            contentDescription = "Dark Mode Active",
            tint = Color(0xFF38BDF8),
            modifier = Modifier.size(16.dp)
          )
        } else {
          Icon(
            imageVector = Icons.Default.LightMode,
            contentDescription = "Light Mode Active",
            tint = Color(0xFFFF9100),
            modifier = Modifier.size(16.dp)
          )
        }
      }
    }
  }
}
