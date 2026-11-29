package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.QuickMartViewModel
import com.example.ui.theme.ElectricOrange
import com.example.ui.theme.GlossyPitchBorder
import com.example.ui.theme.GlossyPitchSurface
import com.example.ui.theme.GlossyPurple
import com.example.ui.theme.GlossyPurpleSurface
import com.example.ui.theme.PureWhite

@Composable
fun LocationDeliveryCard(
  viewModel: QuickMartViewModel,
  isDarkMode: Boolean,
  modifier: Modifier = Modifier,
  onLocationSelected: (address: String, dronePad: String) -> Unit = { _, _ -> }
) {
  val context = LocalContext.current

  var hasPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    )
  }

  var isDetecting by remember { mutableStateOf(false) }
  var isLocked by remember { mutableStateOf(false) }
  var statusMessage by remember { mutableStateOf<String?>(null) }
  var permissionDeniedError by remember { mutableStateOf(false) }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions()
  ) { permissions ->
    val fine = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
    val coarse = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
    if (fine || coarse) {
      hasPermission = true
      permissionDeniedError = false
      isDetecting = true
      viewModel.fetchDeviceLocation(context) { success, address, pad ->
        isDetecting = false
        if (success) {
          isLocked = true
          statusMessage = address
          onLocationSelected(address, pad)
        }
      }
    } else {
      hasPermission = false
      permissionDeniedError = true
      statusMessage = "Location permission is required to detect your rooftop drone delivery pad."
    }
  }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (isDarkMode) GlossyPitchSurface else GlossyPurpleSurface,
    border = androidx.compose.foundation.BorderStroke(
      1.5.dp,
      if (isLocked) Color(0xFF10B981) else if (isDarkMode) GlossyPurple else GlossyPurple.copy(alpha = 0.6f)
    ),
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable {
        if (!hasPermission) {
          permissionLauncher.launch(
            arrayOf(
              Manifest.permission.ACCESS_FINE_LOCATION,
              Manifest.permission.ACCESS_COARSE_LOCATION
            )
          )
        } else {
          isDetecting = true
          permissionDeniedError = false
          viewModel.fetchDeviceLocation(context) { success, address, pad ->
            isDetecting = false
            if (success) {
              isLocked = true
              statusMessage = address
              onLocationSelected(address, pad)
            }
          }
        }
      }
      .testTag("choose_current_location_delivery_button")
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(if (isLocked) Color(0xFF10B981) else GlossyPurple),
          contentAlignment = Alignment.Center
        ) {
          if (isDetecting) {
            CircularProgressIndicator(
              modifier = Modifier.size(22.dp),
              strokeWidth = 2.5.dp,
              color = PureWhite
            )
          } else {
            Icon(
              imageVector = if (isLocked) Icons.Default.CheckCircle else Icons.Default.MyLocation,
              contentDescription = "Current Location",
              tint = PureWhite,
              modifier = Modifier.size(22.dp)
            )
          }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "Choose current location for delivery",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Black,
              color = if (isDarkMode) Color.White else Color(0xFF0F172A),
              fontSize = 13.sp
            )
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = when {
                isLocked -> Color(0xFF10B981)
                hasPermission -> Color(0xFF3B82F6)
                else -> ElectricOrange
              }
            ) {
              Text(
                text = when {
                  isLocked -> "GPS LOCKED"
                  hasPermission -> "PERMISSION GRANTED"
                  else -> "REQUIRES PERMISSION"
                },
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite,
                fontWeight = FontWeight.Black,
                fontSize = 8.5.sp,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(3.dp))

          Text(
            text = if (isLocked && statusMessage != null) {
              "✓ $statusMessage"
            } else if (isDetecting) {
              "Locking high-precision RTK GPS coordinates from device..."
            } else {
              "Requests device location permission and links your live GPS coordinates to the nearest rooftop landing pad."
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (isLocked) Color(0xFF10B981) else if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B),
            fontSize = 11.sp,
            lineHeight = 15.sp
          )
        }
      }

      AnimatedVisibility(visible = permissionDeniedError) {
        Column(modifier = Modifier.padding(top = 10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Warning,
              contentDescription = null,
              tint = Color(0xFFEF4444),
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Location Permission Denied. Tap again to grant access in order to use live GPS delivery.",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFFEF4444),
              fontWeight = FontWeight.Bold,
              fontSize = 10.5.sp
            )
          }
        }
      }
    }
  }
}
