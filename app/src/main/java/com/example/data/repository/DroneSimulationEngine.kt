package com.example.data.repository

import com.example.data.model.DroneStatus
import com.example.data.model.DroneTelemetry
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.roundToInt

data class DroneMapState(
  val telemetry: DroneTelemetry = DroneTelemetry(droneId = "DX-204"),
  val dronePosition: Offset = Offset(0.2f, 0.8f),
  val originHub: Offset = Offset(0.2f, 0.8f),
  val destinationPad: Offset = Offset(0.8f, 0.25f),
  val waypoints: List<Offset> = listOf(
    Offset(0.2f, 0.8f),
    Offset(0.35f, 0.65f),
    Offset(0.48f, 0.52f),
    Offset(0.65f, 0.38f),
    Offset(0.8f, 0.25f)
  ),
  val flightTrail: List<Offset> = emptyList(),
  val strobeActive: Boolean = false,
  val isFastForward: Boolean = false,
  val isSimPaused: Boolean = false,
  val viewMode: FlightViewMode = FlightViewMode.TACTICAL_MAP
)

enum class FlightViewMode(val label: String) {
  TACTICAL_MAP("Sky Map"),
  SATELLITE("Satellite"),
  DRONE_HUD("HUD Cam")
}

class DroneSimulationEngine(private val scope: CoroutineScope) {
  private val _state = MutableStateFlow(DroneMapState())
  val state: StateFlow<DroneMapState> = _state.asStateFlow()

  private var simulationJob: Job? = null
  private var simSpeedMultiplier = 1.0f

  fun startSimulation(droneId: String = "DX-204") {
    simulationJob?.cancel()
    _state.value = DroneMapState(
      telemetry = DroneTelemetry(droneId = droneId, status = DroneStatus.CONFIRMED),
      flightTrail = listOf(Offset(0.2f, 0.8f))
    )

    simulationJob = scope.launch {
      var progress = 0.0f
      var strobeCounter = 0

      while (progress < 1.0f) {
        if (!_state.value.isSimPaused) {
          val step = 0.0025f * simSpeedMultiplier
          progress = (progress + step).coerceAtMost(1.0f)

          val currentPos = evaluateBezierPath(progress)
          val nextPos = evaluateBezierPath((progress + 0.01f).coerceAtMost(1.0f))

          val dx = nextPos.x - currentPos.x
          val dy = nextPos.y - currentPos.y
          val headingRad = atan2(dy.toDouble(), dx.toDouble())
          val headingDeg = Math.toDegrees(headingRad).toFloat() + 90f

          val status = when {
            progress < 0.15f -> DroneStatus.CONFIRMED
            progress < 0.30f -> DroneStatus.AERO_PACKING
            progress < 0.45f -> DroneStatus.DISPATCHED
            progress < 0.90f -> DroneStatus.IN_TRANSIT
            else -> DroneStatus.DELIVERED
          }

          val altitude = when (status) {
            DroneStatus.CONFIRMED -> 0
            DroneStatus.AERO_PACKING -> 0
            DroneStatus.DISPATCHED -> ((progress - 0.30f) * 280).toInt().coerceIn(0, 42)
            DroneStatus.IN_TRANSIT -> 42 + ((progress * 50) % 3).toInt()
            DroneStatus.DELIVERED -> 0
          }

          val speedKmh = when (status) {
            DroneStatus.CONFIRMED, DroneStatus.AERO_PACKING -> 0
            DroneStatus.DISPATCHED -> 18
            DroneStatus.IN_TRANSIT -> 38 + ((progress * 40) % 3).toInt()
            DroneStatus.DELIVERED -> 0
          }

          val remainingDist = ((1.0f - progress) * 2.2).coerceAtLeast(0.0)
          val etaMinutes = when {
            progress > 0.95f -> "Arriving Now"
            progress > 0.70f -> "2 mins"
            progress > 0.40f -> "5 mins"
            else -> "8 mins"
          }

          strobeCounter++
          val strobe = (strobeCounter % 15) < 7

          val newTrail = (_state.value.flightTrail + currentPos).takeLast(40)

          _state.value = _state.value.copy(
            dronePosition = currentPos,
            flightTrail = newTrail,
            strobeActive = strobe,
            telemetry = _state.value.telemetry.copy(
              status = status,
              altitudeMeters = altitude,
              speedKmh = speedKmh,
              headingDegrees = headingDeg,
              distanceRemainingKm = (remainingDist * 10).roundToInt() / 10.0,
              etaMinutes = etaMinutes,
              progress = progress,
              batteryPercent = (95 - (progress * 12)).toInt()
            )
          )
        }
        delay(33) // 30-60 fps smooth loop
      }

      // Keep complete final flight telemetry permanently preserved once delivered
      val finalPos = evaluateBezierPath(1.0f)
      _state.value = _state.value.copy(
        dronePosition = finalPos,
        strobeActive = false,
        telemetry = _state.value.telemetry.copy(
          status = DroneStatus.DELIVERED,
          altitudeMeters = 0,
          speedKmh = 0,
          distanceRemainingKm = 0.0,
          etaMinutes = "Delivered",
          progress = 1.0f,
          batteryPercent = 83
        )
      )
    }
  }

  fun toggleFastForward() {
    simSpeedMultiplier = if (simSpeedMultiplier == 1.0f) 4.0f else 1.0f
    _state.value = _state.value.copy(isFastForward = simSpeedMultiplier > 1.0f)
  }

  fun togglePause() {
    _state.value = _state.value.copy(isSimPaused = !_state.value.isSimPaused)
  }

  fun setViewMode(mode: FlightViewMode) {
    _state.value = _state.value.copy(viewMode = mode)
  }

  fun resetFlight() {
    startSimulation(_state.value.telemetry.droneId)
  }

  private fun evaluateBezierPath(t: Float): Offset {
    val p0 = Offset(0.2f, 0.8f)
    val p1 = Offset(0.25f, 0.45f)
    val p2 = Offset(0.55f, 0.60f)
    val p3 = Offset(0.8f, 0.25f)

    val u = 1 - t
    val tt = t * t
    val uu = u * u
    val uuu = uu * u
    val ttt = tt * t

    val x = uuu * p0.x + 3 * uu * t * p1.x + 3 * u * tt * p2.x + ttt * p3.x
    val y = uuu * p0.y + 3 * uu * t * p1.y + 3 * u * tt * p2.y + ttt * p3.y

    return Offset(x, y)
  }

  fun stop() {
    simulationJob?.cancel()
  }
}
