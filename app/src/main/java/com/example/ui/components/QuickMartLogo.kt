package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.QuickMartBlue
import com.example.ui.theme.QuickMartLime

/**
 * Official QuickMart Logo Component matching the uploaded brand asset:
 * Circular "Q" monogram with "Quick" in crisp white / deep blue and "Mart" in electric lime green.
 */
@Composable
fun QuickMartLogoBadge(
  modifier: Modifier = Modifier,
  size: Dp = 44.dp,
  shape: RoundedCornerShape = RoundedCornerShape(12.dp)
) {
  Surface(
    shape = shape,
    shadowElevation = 3.dp,
    color = QuickMartBlue,
    modifier = modifier
      .size(size)
      .clip(shape)
  ) {
    Image(
      painter = painterResource(id = R.drawable.quickmart_logo),
      contentDescription = "QuickMart Official Logo",
      contentScale = ContentScale.Crop,
      modifier = Modifier.size(size)
    )
  }
}

@Composable
fun QuickMartHeaderLogo(
  modifier: Modifier = Modifier,
  onDeepBlueBackground: Boolean = false
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier
  ) {
    QuickMartLogoBadge(
      size = 38.dp,
      shape = RoundedCornerShape(10.dp)
    )
    Spacer(modifier = Modifier.width(10.dp))
    Column {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "Quick",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Black,
          color = if (onDeepBlueBackground) Color.White else QuickMartBlue,
          letterSpacing = (-0.5).sp
        )
        Text(
          text = "Mart",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Black,
          color = QuickMartLime,
          letterSpacing = (-0.5).sp
        )
      }
      Text(
        text = "Everything In seconds Via Air",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = if (onDeepBlueBackground) Color(0xFF93C5FD) else Color(0xFF6B7280),
        fontSize = 9.sp,
        letterSpacing = 0.2.sp
      )
    }
  }
}
