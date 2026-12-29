package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.SafetyAlertEntity
import com.example.ui.Cap10UiState
import com.example.ui.components.StatusPill
import com.example.ui.theme.Cap10Theme
import com.example.ui.theme.Crimson500
import com.example.ui.theme.Crimson600
import com.example.ui.theme.Obsidian900

@Composable
fun SafetyScreen(
    state: Cap10UiState,
    onTriggerSos: (type: String, title: String, message: String) -> Unit,
    onResolveAlert: (Int) -> Unit,
    onToggleLiveLocation: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ext = Cap10Theme.colors
    val profile = state.profile
    val hasActiveAlert = state.activeAlerts.isNotEmpty()

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        onToggleLiveLocation(granted)
    }

    fun vibrateSos() {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(VibratorManager::class.java)
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Vibrator::class.java)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(250, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }

    fun shareLiveLocation() {
        val shareText = "CAP10 Driver Live Safety Tracking: ${profile?.name ?: "Partner"} " +
            "(${profile?.vehicleNumber ?: ""}) is sharing live location from ${state.activeLocationStatus}. " +
            "Emergency Contact: ${profile?.emergencyContactPhone ?: "112"}."
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(intent, "Share Live GPS Location"))
    }

    fun dialNumber(number: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        runCatching { context.startActivity(intent) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // One-Tap SOS Radar Card
        item(key = "sos_radar_card") {
            val pulse = rememberInfiniteTransition(label = "radar")
            val wave1 by pulse.animateFloat(
                initialValue = 0.55f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Restart),
                label = "wave1"
            )
            val buttonScale by pulse.animateFloat(
                initialValue = 1f,
                targetValue = if (hasActiveAlert) 1.05f else 1.015f,
                animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
                label = "btnScale"
            )

            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Obsidian900,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StatusPill(
                        label = if (hasActiveAlert) "ALERT ACTIVE • 12 DRIVERS NOTIFIED" else "24×7 GUARDIAN SHIELD",
                        textColor = if (hasActiveAlert) Color.White else Color(0xFFFCA5A5),
                        backgroundColor = if (hasActiveAlert) Crimson600 else Color(0xFF450A0A),
                        icon = Icons.Filled.Shield
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier.size(186.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension / 2f
                            drawCircle(
                                color = Crimson500.copy(alpha = (1f - wave1) * 0.45f),
                                radius = r * wave1,
                                style = Stroke(width = 6f)
                            )
                            drawCircle(
                                color = Crimson500.copy(alpha = 0.22f),
                                radius = r * 0.78f,
                                style = Stroke(width = 3f)
                            )
                            drawCircle(
                                color = Crimson500.copy(alpha = 0.14f),
                                radius = r * 0.62f
                            )
                        }

                        Surface(
                            onClick = {
                                vibrateSos()
                                onTriggerSos(
                                    "SOS",
                                    "One-Tap SOS Broadcasted",
                                    "Live GPS sent to CAP10 Control Room, 112 & 12 nearby partners."
                                )
                            },
                            shape = CircleShape,
                            color = Crimson600,
                            shadowElevation = 10.dp,
                            modifier = Modifier
                                .size(124.dp)
                                .scale(buttonScale)
                                .testTag("big_sos_button")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = "SOS",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 2.sp
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "TAP FOR HELP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFEE2E2)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Instant alert reaches nearby CAP10 drivers within 3 km, your emergency contact, and the 24×7 safety desk.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Active Alerts Banner
        items(state.activeAlerts, key = { "active_alert_${it.id}" }) { alert ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ext.sosContainer,
                border = BorderStroke(1.5.dp, ext.sos),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = alert.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = ext.onSosContainer
                        )
                        StatusPill(
                            label = "LIVE",
                            textColor = Color.White,
                            backgroundColor = ext.sos
                        )
                    }
                    Text(
                        text = "${alert.message}\nLocation: ${alert.locationLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.onSosContainer
                    )
                    Button(
                        onClick = { onResolveAlert(alert.id) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ext.online,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("resolve_alert_${alert.id}")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("I'm Safe — Mark Resolved", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Quick Incident Broadcast to Nearby Drivers
        item(key = "nearby_alerts_section") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Alert Nearby Drivers (3 km Radius)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IncidentTile(
                        title = "Driver Health",
                        subtitle = "Medical help",
                        icon = Icons.Filled.MedicalServices,
                        accent = ext.medical,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("alert_driver_health"),
                        onClick = {
                            vibrateSos()
                            onTriggerSos(
                                "DRIVER_HEALTH",
                                "Driver Health Emergency",
                                "Feeling unwell — requesting ambulance & nearest CAP10 partner immediately."
                            )
                        }
                    )
                    IncidentTile(
                        title = "Misbehavior",
                        subtitle = "Passenger issue",
                        icon = Icons.Filled.ReportProblem,
                        accent = ext.sos,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("alert_passenger_issue"),
                        onClick = {
                            vibrateSos()
                            onTriggerSos(
                                "PASSENGER_MISBEHAVIOR",
                                "Passenger Misbehavior Alert",
                                "Driver requested immediate backup & audio-safety logging on active trip."
                            )
                        }
                    )
                    IncidentTile(
                        title = "Breakdown",
                        subtitle = "Tow / Tyre",
                        icon = Icons.Filled.Build,
                        accent = ext.gold,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("alert_breakdown"),
                        onClick = {
                            onTriggerSos(
                                "BREAKDOWN",
                                "Vehicle Breakdown Assist",
                                "Requesting nearby driver assistance for tyre/battery/engine issue."
                            )
                        }
                    )
                }
            }
        }

        // Live Location Sharing Card
        item(key = "live_location_card") {
            val sharingOn = profile?.liveLocationSharing == true
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (sharingOn) ext.onlineContainer else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GpsFixed,
                                contentDescription = null,
                                tint = if (sharingOn) ext.online else ext.mutedText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Live Location Sharing",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (sharingOn) "Sharing with ${profile?.emergencyContactName ?: "Family"}" else "Paused",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText
                            )
                        }
                        Switch(
                            checked = sharingOn,
                            onCheckedChange = { enable ->
                                if (enable) {
                                    val hasFine = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasFine) {
                                        onToggleLiveLocation(true)
                                    } else {
                                        locationPermissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                } else {
                                    onToggleLiveLocation(false)
                                }
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = ext.online),
                            modifier = Modifier.testTag("live_location_switch")
                        )
                    }

                    OutlinedButton(
                        onClick = { shareLiveLocation() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("share_live_location_button")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Share Tracking Link with Family", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Emergency Helplines
        item(key = "helplines_section") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Emergency Helplines",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    HelplineRow("National Emergency / Police", "112", Icons.Filled.Shield, ext.sos) { dialNumber("112") }
                    HelplineRow("Medical Ambulance", "108", Icons.Filled.LocalHospital, ext.medical) { dialNumber("108") }
                    HelplineRow("CAP10 Control Room (24×7)", "1800-102-1010", Icons.Filled.SupportAgent, ext.online) { dialNumber("18001021010") }
                }
            }
        }

        // Alert Log
        if (state.safetyAlerts.isNotEmpty()) {
            item(key = "history_title") {
                Text(
                    text = "Recent Safety Logs",
                    style = MaterialTheme.typography.titleSmall,
                    color = ext.mutedText
                )
            }
            items(state.safetyAlerts.take(6), key = { "log_${it.id}" }) { log ->
                SafetyLogRow(log)
            }
        }
    }
}

@Composable
private fun IncidentTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val ext = Cap10Theme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedText,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HelplineRow(
    title: String,
    number: String,
    icon: ImageVector,
    accent: Color,
    onCall: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onCall)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
            Text(number, style = MaterialTheme.typography.bodySmall, color = accent)
        }
        Icon(Icons.Filled.Call, contentDescription = "Call $title", tint = accent, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SafetyLogRow(alert: SafetyAlertEntity) {
    val ext = Cap10Theme.colors
    val isActive = alert.status == "ACTIVE"
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (isActive) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = if (isActive) ext.sos else ext.online,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(alert.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    "${alert.timestampLabel} • ${alert.nearbyDriversNotified} drivers alerted",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            }
            StatusPill(
                label = if (isActive) "ACTIVE" else "SAFE",
                textColor = if (isActive) ext.onSosContainer else ext.onOnlineContainer,
                backgroundColor = if (isActive) ext.sosContainer else ext.onlineContainer
            )
        }
    }
}
