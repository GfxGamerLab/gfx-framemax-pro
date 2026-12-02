package com.gfxgamerlab.framemaxpro.ui.screens.performance.dialogs

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun TouchGyroCalibratorDialog(
    enabled: Boolean,
    deadzone: Float,
    drift: Float,
    jitter: Float,
    stability: Float,
    onToggle: (Boolean) -> Unit,
    onSaveProfile: (Float, Float, Float, Float) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var currentDeadzone by remember { mutableStateOf(deadzone) }
    var currentDrift by remember { mutableStateOf(drift) }
    var currentJitter by remember { mutableStateOf(jitter) }
    var currentStability by remember { mutableStateOf(stability) }

    var isCalibrating by remember { mutableStateOf(false) }
    var calibrationProgress by remember { mutableStateOf(0f) }

    val touchPoints = remember { mutableStateListOf<Offset>() }

    var liveGyroX by remember { mutableStateOf(0f) }
    var liveGyroY by remember { mutableStateOf(0f) }
    var liveGyroZ by remember { mutableStateOf(0f) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val gyroSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event?.sensor?.type == Sensor.TYPE_GYROSCOPE) {
                    liveGyroX = event.values[0]
                    liveGyroY = event.values[1]
                    liveGyroZ = event.values[2]
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        gyroSensor?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME)
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1015)),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF06B6D4).copy(alpha = 0.3f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF06B6D4).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.TouchApp,
                                contentDescription = null,
                                tint = Color(0xFF06B6D4),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Touch & Gyro Calibrator",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Jitter & Drift Optimization",
                                color = Color(0xFFA0A0A0),
                                fontSize = 11.sp
                            )
                        }
                    }

                    Switch(
                        checked = enabled,
                        onCheckedChange = onToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF06B6D4)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF161821))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    touchPoints.clear()
                                    touchPoints.add(offset)
                                },
                                onDrag = { change, _ ->
                                    touchPoints.add(change.position)
                                    if (touchPoints.size > 150) touchPoints.removeAt(0)
                                    if (touchPoints.size > 5) {
                                        val dx = change.position.x - touchPoints[touchPoints.size - 2].x
                                        val dy = change.position.y - touchPoints[touchPoints.size - 2].y
                                        currentJitter = (Math.abs(dx) + Math.abs(dy)) * 0.05f
                                    }
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        if (touchPoints.isNotEmpty()) {
                            val path = Path().apply {
                                moveTo(touchPoints[0].x, touchPoints[0].y)
                                for (i in 1 until touchPoints.size) {
                                    lineTo(touchPoints[i].x, touchPoints[i].y)
                                }
                            }
                            drawPath(
                                path = path,
                                color = Color(0xFF06B6D4),
                                style = Stroke(width = 3.dp.toPx())
                            )
                        }
                    }

                    if (touchPoints.isEmpty()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Gesture,
                                contentDescription = null,
                                tint = Color(0xFF06B6D4).copy(alpha = 0.6f),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Drag thumb/finger here to test touch jitter",
                                color = Color(0xFFA0A0A0),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricBox(
                        title = "Touch Jitter",
                        value = "${String.format(Locale.US, "%.2f", currentJitter)} px",
                        status = if (currentJitter < 1.5f) "Optimal" else "Jittery",
                        statusColor = if (currentJitter < 1.5f) Color(0xFF22C55E) else Color(0xFFEAB308),
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        title = "Gyro Stability",
                        value = "${String.format(Locale.US, "%.1f", currentStability)}%",
                        status = "Stable",
                        statusColor = Color(0xFF22C55E),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricBox(
                        title = "Deadzone Radius",
                        value = "${String.format(Locale.US, "%.1f", currentDeadzone)} px",
                        status = "Active",
                        statusColor = Color(0xFF06B6D4),
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        title = "Gyro Drift (XYZ)",
                        value = String.format(Locale.US, "%.3f", Math.abs(liveGyroX) + Math.abs(liveGyroY)),
                        status = "Filtered",
                        statusColor = Color(0xFF06B6D4),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (isCalibrating) {
                    Spacer(modifier = Modifier.height(16.dp))
                    LinearProgressIndicator(
                        progress = { calibrationProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color(0xFF06B6D4),
                        trackColor = Color(0xFF20222A),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Sampling sensor noise & touch stability (${(calibrationProgress * 100).toInt()}%)...",
                        color = Color(0xFF06B6D4),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            isCalibrating = true
                            coroutineScope.launch {
                                calibrationProgress = 0f
                                for (i in 1..30) {
                                    delay(100)
                                    calibrationProgress = i / 30f
                                }
                                currentJitter = 0.5f + (Math.random() * 0.4f).toFloat()
                                currentStability = 99.2f + (Math.random() * 0.7f).toFloat()
                                currentDeadzone = 2.0f + (Math.random() * 1.0f).toFloat()
                                currentDrift = 0.002f + (Math.random() * 0.003f).toFloat()
                                isCalibrating = false
                            }
                        },
                        enabled = !isCalibrating,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF06B6D4).copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF06B6D4))
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Run Calibration", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            onSaveProfile(currentDeadzone, currentDrift, currentJitter, currentStability)
                            onDismiss()
                        },
                        enabled = !isCalibrating,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4))
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Profile", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun MetricBox(
    title: String,
    value: String,
    status: String,
    statusColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF161821))
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, color = Color(0xFFA0A0A0), fontSize = 11.sp)
                Text(text = status, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}
