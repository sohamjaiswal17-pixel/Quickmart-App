package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ThemeSwitch
import com.example.R
import com.example.data.model.DroneStatus
import com.example.ui.QuickMartViewModel
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricOrange
import com.example.ui.theme.ElectricOrangeSurface
import com.example.ui.theme.GlossyPurple
import com.example.ui.theme.GlossyPurpleSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PureWhiteCard
import com.example.ui.theme.SkyCorridorCyan
import com.example.ui.theme.SoftSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DroneTrackingScreen(
  viewModel: QuickMartViewModel,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler { onBack() }

  val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
  val mapState by viewModel.droneEngine.state.collectAsStateWithLifecycle()
  val telemetry = mapState.telemetry

  // Rotor animation for 60fps drone propellers
  val infiniteTransition = rememberInfiniteTransition(label = "rotorAnim")
  val rotorRotation by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(140, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "rotorSpin"
  )

  val pulseAnim by infiniteTransition.animateFloat(
    initialValue = 10f,
    targetValue = 35f,
    animationSpec = infiniteRepeatable(
      animation = tween(1200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "pulseRing"
  )

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = if (isDarkMode) com.example.ui.theme.PitchBlackOled else Color(0xFF0F172A),
    topBar = {
      // 1. Purple Header ("Track Order")
      TopAppBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(if (mapState.strobeActive) Color(0xFF10B981) else Color(0xFF059669))
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "Track Order",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = PureWhite
              )
              Text(
                text = "Drone ${telemetry.droneId} • Autonomous Sky-Corridor",
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite.copy(alpha = 0.88f),
                fontSize = 11.sp
              )
            }
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("drone_back_button")) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = PureWhite
            )
          }
        },
        actions = {
          // Sun & Moon theme switch
          ThemeSwitch(
            isDarkMode = isDarkMode,
            onToggle = { viewModel.toggleDarkMode() }
          )
          Spacer(modifier = Modifier.width(6.dp))
          IconButton(onClick = { viewModel.droneEngine.resetFlight() }) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Reset Flight",
              tint = PureWhite
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = GlossyPurple,
          titleContentColor = PureWhite
        )
      )
    }
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .verticalScroll(rememberScrollState())
    ) {
      // 2. Live ETA Card ("8 mins")
      Surface(
        color = DeepObsidian,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = if (telemetry.status == DroneStatus.DELIVERED) "MISSION STATUS" else "ESTIMATED TIME OF ARRIVAL",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (telemetry.status == DroneStatus.DELIVERED) Color(0xFF10B981) else SkyCorridorCyan,
                letterSpacing = 0.5.sp,
                fontSize = 10.sp
              )
              Spacer(modifier = Modifier.height(2.dp))
              Row(verticalAlignment = Alignment.Bottom) {
                Text(
                  text = if (telemetry.status == DroneStatus.DELIVERED) "Delivered ✓" else telemetry.etaMinutes,
                  style = MaterialTheme.typography.headlineMedium,
                  fontWeight = FontWeight.Black,
                  color = if (telemetry.status == DroneStatus.DELIVERED) Color(0xFF10B981) else PureWhite
                )
                if (telemetry.status != DroneStatus.DELIVERED) {
                  val remainingSeconds = ((1.0f - telemetry.progress) * 480).toInt().coerceAtLeast(0)
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "(${String.format("%02d:%02d", remainingSeconds / 60, remainingSeconds % 60)})",
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = FontFamily.Monospace,
                    color = ElectricOrange,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                  )
                }
              }
            }

            Surface(
              shape = RoundedCornerShape(12.dp),
              color = GlossyPurple
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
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
                  text = telemetry.droneId,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Black,
                  color = PureWhite
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Linear progress bar
          LinearProgressIndicator(
            progress = { telemetry.progress },
            modifier = Modifier
              .fillMaxWidth()
              .height(5.dp)
              .clip(RoundedCornerShape(3.dp)),
            color = ElectricOrange,
            trackColor = Color(0xFF1E293B)
          )
        }
      }

      // 3. SVG Sky-Corridor Map with moving animated Drone
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(260.dp)
          .background(Color(0xFF0A0F1D))
          .testTag("drone_live_map_canvas")
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val canvasW = size.width
          val canvasH = size.height

          // Tactical grid
          val gridSpacing = 36.dp.toPx()
          var x = 0f
          while (x < canvasW) {
            drawLine(
              color = Color(0x1500E5FF),
              start = Offset(x, 0f),
              end = Offset(x, canvasH),
              strokeWidth = 1f
            )
            x += gridSpacing
          }
          var y = 0f
          while (y < canvasH) {
            drawLine(
              color = Color(0x1500E5FF),
              start = Offset(0f, y),
              end = Offset(canvasW, y),
              strokeWidth = 1f
            )
            y += gridSpacing
          }

          // Roads representation
          drawRoadNetworks(canvasW, canvasH)

          // Skyway corridor path with Electric Orange & Cyan highlights
          drawSkywayCorridor(canvasW, canvasH)

          // Origin Hub Alpha
          val hubPos = Offset(mapState.originHub.x * canvasW, mapState.originHub.y * canvasH)
          drawCircle(
            color = Color(0xFF1E293B),
            radius = 20.dp.toPx(),
            center = hubPos
          )
          drawCircle(
            color = GlossyPurple,
            radius = 10.dp.toPx(),
            center = hubPos,
            style = Stroke(width = 3.dp.toPx())
          )
          drawCircle(
            color = GlossyPurple,
            radius = 3.5f.dp.toPx(),
            center = hubPos
          )

          // Destination Landing Pad
          val destPos = Offset(mapState.destinationPad.x * canvasW, mapState.destinationPad.y * canvasH)
          drawCircle(
            color = Color(0xFF10B981).copy(alpha = 0.25f),
            radius = pulseAnim.dp.toPx(),
            center = destPos,
            style = Stroke(width = 2.dp.toPx())
          )
          drawCircle(
            color = Color(0xFF10B981),
            radius = 12.dp.toPx(),
            center = destPos,
            style = Stroke(width = 2.5f.dp.toPx())
          )
          drawCircle(
            color = Color(0xFF10B981),
            radius = 4.dp.toPx(),
            center = destPos
          )

          // Flight Trail
          if (mapState.flightTrail.size > 1) {
            val trailPath = Path()
            val first = mapState.flightTrail.first()
            trailPath.moveTo(first.x * canvasW, first.y * canvasH)
            for (pt in mapState.flightTrail) {
              trailPath.lineTo(pt.x * canvasW, pt.y * canvasH)
            }
            drawPath(
              path = trailPath,
              color = ElectricOrange.copy(alpha = 0.7f),
              style = Stroke(
                width = 3.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
              )
            )
          }

          // Animated Quadcopter Drone
          val dronePx = Offset(mapState.dronePosition.x * canvasW, mapState.dronePosition.y * canvasH)

          // Radar aura
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(SkyCorridorCyan.copy(alpha = 0.35f), Color.Transparent),
              center = dronePx,
              radius = 36.dp.toPx()
            ),
            radius = 36.dp.toPx(),
            center = dronePx
          )

          // Rotate drone by flight heading
          rotate(degrees = telemetry.headingDegrees, pivot = dronePx) {
            val armLength = 18.dp.toPx()
            drawLine(
              color = Color(0xFFCBD5E1),
              start = Offset(dronePx.x - armLength, dronePx.y - armLength),
              end = Offset(dronePx.x + armLength, dronePx.y + armLength),
              strokeWidth = 2.5f.dp.toPx()
            )
            drawLine(
              color = Color(0xFFCBD5E1),
              start = Offset(dronePx.x - armLength, dronePx.y + armLength),
              end = Offset(dronePx.x + armLength, dronePx.y - armLength),
              strokeWidth = 2.5f.dp.toPx()
            )

            // Central fuselage
            drawRoundRect(
              color = PureWhite,
              topLeft = Offset(dronePx.x - 6.dp.toPx(), dronePx.y - 10.dp.toPx()),
              size = androidx.compose.ui.geometry.Size(12.dp.toPx(), 20.dp.toPx()),
              cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
            )
            drawRoundRect(
              color = ElectricOrange,
              topLeft = Offset(dronePx.x - 4.dp.toPx(), dronePx.y - 3.dp.toPx()),
              size = androidx.compose.ui.geometry.Size(8.dp.toPx(), 12.dp.toPx()),
              cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx())
            )

            // 4 Spinning Rotors
            listOf(
              Offset(dronePx.x - armLength, dronePx.y - armLength),
              Offset(dronePx.x + armLength, dronePx.y - armLength),
              Offset(dronePx.x - armLength, dronePx.y + armLength),
              Offset(dronePx.x + armLength, dronePx.y + armLength)
            ).forEach { rotorCenter ->
              rotate(degrees = rotorRotation, pivot = rotorCenter) {
                drawLine(
                  color = SkyCorridorCyan,
                  start = Offset(rotorCenter.x - 6.dp.toPx(), rotorCenter.y),
                  end = Offset(rotorCenter.x + 6.dp.toPx(), rotorCenter.y),
                  strokeWidth = 1.5f.dp.toPx()
                )
              }
            }
          }
        }

        // Overlay pins
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xCC0F172A),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(GlossyPurple))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Hub Alpha", style = MaterialTheme.typography.labelSmall, color = PureWhite, fontSize = 10.sp)
            }
          }

          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xCC0F172A),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF10B981)))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Landing Pad #4", style = MaterialTheme.typography.labelSmall, color = PureWhite, fontSize = 10.sp)
            }
          }
        }

        // Play/Pause & Speed Simulation controls
        Row(
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(10.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (mapState.isFastForward) ElectricOrange else Color(0xCC1E293B),
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .clickable { viewModel.droneEngine.toggleFastForward() }
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(imageVector = Icons.Default.FastForward, contentDescription = null, tint = PureWhite, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(if (mapState.isFastForward) "4x" else "1x", style = MaterialTheme.typography.labelSmall, color = PureWhite, fontWeight = FontWeight.Bold)
            }
          }

          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xCC1E293B),
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .clickable { viewModel.droneEngine.togglePause() }
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(imageVector = if (mapState.isSimPaused) Icons.Default.PlayArrow else Icons.Default.Pause, contentDescription = null, tint = PureWhite, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(if (mapState.isSimPaused) "Resume" else "Pause", style = MaterialTheme.typography.labelSmall, color = PureWhite, fontWeight = FontWeight.Bold)
            }
          }
        }
      }

      // 4. Live Aero-Telemetry HUD (Drone DX-204, Altitude 42m, Airspeed 38 km/h, Battery, RTK)
      Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = if (isDarkMode) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
        ) {
          Text(
            text = "Live Aero-Telemetry HUD",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface
          )

          Spacer(modifier = Modifier.height(12.dp))

          // 4 Telemetry tiles: Altitude, Airspeed, Distance, Battery (permanently retained after delivery)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            TelemetryTile(
              label = "Altitude",
              value = if (telemetry.status == DroneStatus.DELIVERED) "0m (Landed)" else "${telemetry.altitudeMeters}m",
              icon = Icons.Default.VerticalAlignBottom,
              modifier = Modifier.weight(1f)
            )
            TelemetryTile(
              label = "Airspeed",
              value = if (telemetry.status == DroneStatus.DELIVERED) "0 km/h (Docked)" else "${telemetry.speedKmh} km/h",
              icon = Icons.Default.Speed,
              modifier = Modifier.weight(1f)
            )
            TelemetryTile(
              label = "Distance",
              value = if (telemetry.status == DroneStatus.DELIVERED) "2.2 km (Flown)" else "${telemetry.distanceRemainingKm} km",
              icon = Icons.Default.Navigation,
              modifier = Modifier.weight(1f)
            )
            TelemetryTile(
              label = "Battery",
              value = "${telemetry.batteryPercent}%",
              icon = Icons.Default.BatteryChargingFull,
              modifier = Modifier.weight(1f)
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Telemetry sub-bar
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
              .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(imageVector = Icons.Default.GpsFixed, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "${telemetry.gpsSats} GPS Sats • RTK Precision Lock",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
              )
            }
            Text(
              text = "Wind: ${telemetry.windSpeedKnots} kt (Calm)",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          Spacer(modifier = Modifier.height(20.dp))

          // 5. Vertical Timeline (Confirmed -> Aero-Packing -> Dispatched -> In Transit -> Delivered)
          Text(
            text = "Delivery Flight Progress",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface
          )

          Spacer(modifier = Modifier.height(12.dp))

          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(0.dp)
          ) {
            DroneStatus.entries.forEachIndexed { index, status ->
              val isCompleted = telemetry.status.stepIndex > status.stepIndex
              val isCurrent = telemetry.status.stepIndex == status.stepIndex
              val isLast = index == DroneStatus.entries.size - 1

              TimelineStepRow(
                stepIndex = index + 1,
                label = status.label,
                description = status.detailedStatus,
                isCompleted = isCompleted,
                isCurrent = isCurrent,
                isLast = isLast
              )
            }
          }

          // Mission Accomplished Flight Telemetry Record (Permanent Record)
          if (telemetry.status == DroneStatus.DELIVERED) {
            Spacer(modifier = Modifier.height(16.dp))

            Surface(
              shape = RoundedCornerShape(16.dp),
              color = Color(0xFF064E3B),
              border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(20.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "MISSION COMPLETED • TELEMETRY LOG ARCHIVED",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Black,
                    color = PureWhite
                  )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                  text = "Autonomous Drone ${telemetry.droneId} touched down on Landing Pad #4 with RTK centimeter precision. Flight telemetry has been logged and preserved.",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFA7F3D0),
                  fontSize = 12.sp,
                  lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text("Total Flight Distance: 2.2 km", style = MaterialTheme.typography.labelSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                  Text("Cruise Altitude: 42m", style = MaterialTheme.typography.labelSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                  onClick = { viewModel.droneEngine.resetFlight() },
                  colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.fillMaxWidth().height(42.dp)
                ) {
                  Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Replay Delivery Route", color = PureWhite, fontWeight = FontWeight.Bold)
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(24.dp))
          Spacer(modifier = Modifier.navigationBarsPadding())
        }
      }
    }
  }
}

@Composable
private fun TimelineStepRow(
  stepIndex: Int,
  label: String,
  description: String,
  isCompleted: Boolean,
  isCurrent: Boolean,
  isLast: Boolean
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.Top
  ) {
    // Circle indicator + connecting vertical line
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.width(32.dp)
    ) {
      Box(
        modifier = Modifier
          .size(26.dp)
          .clip(CircleShape)
          .background(
            when {
              isCompleted -> Color(0xFF10B981)
              isCurrent -> GlossyPurple
              else -> Color(0xFFE2E8F0)
            }
          ),
        contentAlignment = Alignment.Center
      ) {
        if (isCompleted) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = PureWhite,
            modifier = Modifier.size(14.dp)
          )
        } else {
          Text(
            text = "$stepIndex",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Black,
            color = if (isCurrent) PureWhite else Color(0xFF64748B),
            fontSize = 11.sp
          )
        }
      }

      if (!isLast) {
        Box(
          modifier = Modifier
            .width(2.dp)
            .height(36.dp)
            .background(if (isCompleted) Color(0xFF10B981) else Color(0xFFE2E8F0))
        )
      }
    }

    Spacer(modifier = Modifier.width(12.dp))

    // Step text
    Column(modifier = Modifier.padding(bottom = if (isLast) 0.dp else 14.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = label,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold,
          color = when {
            isCompleted -> Color(0xFF10B981)
            isCurrent -> GlossyPurple
            else -> Color(0xFF64748B)
          }
        )
        if (isCurrent) {
          Spacer(modifier = Modifier.width(8.dp))
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = GlossyPurpleSurface
          ) {
            Text(
              text = "IN PROGRESS",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Black,
              color = GlossyPurple,
              fontSize = 9.sp,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(2.dp))

      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = if (isCurrent) DeepObsidian else Color(0xFF64748B),
        fontSize = 12.sp,
        lineHeight = 16.sp
      )
    }
  }
}

@Composable
private fun TelemetryTile(
  label: String,
  value: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier
  ) {
    Column(
      modifier = Modifier.padding(8.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = GlossyPurple,
        modifier = Modifier.size(18.dp)
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Black,
        color = MaterialTheme.colorScheme.onSurface,
        fontSize = 13.sp
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 10.sp
      )
    }
  }
}

private fun DrawScope.drawRoadNetworks(w: Float, h: Float) {
  val roadColor = Color(0x181E293B)
  drawLine(roadColor, Offset(0f, h * 0.4f), Offset(w, h * 0.45f), strokeWidth = 12f)
  drawLine(roadColor, Offset(w * 0.35f, 0f), Offset(w * 0.38f, h), strokeWidth = 10f)
  drawLine(roadColor, Offset(0f, h * 0.85f), Offset(w, h * 0.78f), strokeWidth = 14f)
  drawLine(roadColor, Offset(w * 0.72f, 0f), Offset(w * 0.70f, h), strokeWidth = 8f)
}

private fun DrawScope.drawSkywayCorridor(w: Float, h: Float) {
  val corridorColor = Color(0x3300E5FF)
  val path = Path().apply {
    moveTo(0.2f * w, 0.8f * h)
    cubicTo(
      0.25f * w, 0.45f * h,
      0.55f * w, 0.60f * h,
      0.8f * w, 0.25f * h
    )
  }
  drawPath(
    path = path,
    color = corridorColor,
    style = Stroke(
      width = 20.dp.toPx(),
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 16f), 0f)
    )
  )
}
