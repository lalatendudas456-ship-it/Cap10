package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DriverProfileEntity
import com.example.data.RideCategory
import com.example.data.RideEntity
import com.example.data.WelfareTier
import com.example.ui.Cap10UiState
import com.example.ui.components.StatusPill
import com.example.ui.components.categoryStyle
import com.example.ui.components.formatInr
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber500
import com.example.ui.theme.Cap10Theme
import com.example.ui.theme.Obsidian800
import com.example.ui.theme.Obsidian900

@Composable
fun RidesScreen(
    state: Cap10UiState,
    onToggleOnline: () -> Unit,
    onSelectCategory: (RideCategory?) -> Unit,
    onAcceptRide: (RideEntity) -> Unit,
    onDeclineRide: (RideEntity) -> Unit,
    onCompleteRide: (RideEntity) -> Unit,
    onNavigateToEarnings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile
    val ext = Cap10Theme.colors

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Cockpit Duty Card
        if (profile != null) {
            item(key = "duty_hero") {
                CockpitDutyCard(
                    profile = profile,
                    onToggleOnline = onToggleOnline,
                    onOpenEarnings = onNavigateToEarnings
                )
            }
        }

        // Active Trip Banner
        val activeRide = state.activeRide
        if (activeRide != null) {
            item(key = "active_ride_${activeRide.id}") {
                ActiveRideCard(
                    ride = activeRide,
                    onComplete = { onCompleteRide(activeRide) }
                )
            }
        }

        // Category Filter Pills
        item(key = "category_filters") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Dispatch Queue",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${state.availableRides.size} requests",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.mutedText
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = state.selectedCategory == null,
                            onClick = { onSelectCategory(null) },
                            label = { Text("All Modes") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Obsidian900,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("filter_chip_all")
                        )
                    }
                    items(RideCategory.entries) { cat ->
                        val isSelected = state.selectedCategory == cat
                        val (accent, _, icon) = categoryStyle(cat.name)
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectCategory(if (isSelected) null else cat) },
                            leadingIcon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else accent,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(cat.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("filter_chip_${cat.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Empty or Offline Notice
        if (profile != null && !profile.isOnline) {
            item(key = "offline_banner") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PowerSettingsNew,
                            contentDescription = null,
                            tint = ext.mutedText,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "You're currently offline",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Go online to accept City, Medical, Outstation, Rental & Multi-Day bookings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText
                            )
                        }
                    }
                }
            }
        }

        if (state.availableRides.isEmpty()) {
            item(key = "empty_rides") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DirectionsCar,
                            contentDescription = null,
                            tint = ext.mutedText,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No requests in this category",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Switch back to All Modes to view active bookings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText
                        )
                    }
                }
            }
        } else {
            items(state.availableRides, key = { "avail_${it.id}" }) { ride ->
                RideRequestCard(
                    ride = ride,
                    enabled = profile?.isOnline == true && activeRide == null,
                    onAccept = { onAcceptRide(ride) },
                    onDecline = { onDeclineRide(ride) }
                )
            }
        }

        // Completed Trips Today
        if (state.completedRides.isNotEmpty()) {
            item(key = "completed_header") {
                Text(
                    text = "Completed Today (${state.completedRides.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = ext.mutedText,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(state.completedRides, key = { "done_${it.id}" }) { ride ->
                CompletedRideRow(ride = ride)
            }
        }
    }
}

@Composable
private fun CockpitDutyCard(
    profile: DriverProfileEntity,
    onToggleOnline: () -> Unit,
    onOpenEarnings: () -> Unit
) {
    val ext = Cap10Theme.colors
    val tier = runCatching { WelfareTier.valueOf(profile.currentTier) }.getOrDefault(WelfareTier.GOLD)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Obsidian900,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(Obsidian900, Obsidian800, Color(0xFF1A2538))
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (profile.isOnline) ext.online else Color(0xFF64748B))
                        )
                        Text(
                            text = if (profile.isOnline) "ON DUTY • ACCEPTING ALL" else "OFF DUTY",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (profile.isOnline) Color(0xFF6EE7B7) else Color(0xFFCBD5E1)
                        )
                    }
                    Switch(
                        checked = profile.isOnline,
                        onCheckedChange = { onToggleOnline() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Obsidian900,
                            checkedTrackColor = ext.online,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFF475569)
                        ),
                        modifier = Modifier.testTag("online_status_switch")
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenEarnings)
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "Today's Net Earnings",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8)
                        )
                        Text(
                            text = formatInr(profile.todayEarnings),
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White
                        )
                    }
                    StatusPill(
                        label = "${tier.displayName.uppercase()} • ${tier.commissionPercent}% FEE",
                        textColor = Obsidian900,
                        backgroundColor = Amber400,
                        icon = Icons.Filled.Star
                    )
                }

                HorizontalDivider(color = Color(0xFF334155))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MiniCockpitStat(label = "Rating", value = "${profile.rating}★")
                    MiniCockpitStat(label = "This Month", value = "${profile.completedThisMonth} rides")
                    MiniCockpitStat(
                        label = "Fuel Saved",
                        value = formatInr(profile.fuelCashbackBalance),
                        highlightColor = Amber400
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalGasStation,
                        contentDescription = null,
                        tint = Amber500,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${profile.vehicleModel} • ${profile.vehicleNumber}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE2E8F0),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniCockpitStat(
    label: String,
    value: String,
    highlightColor: Color = Color.White
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF94A3B8)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = highlightColor
        )
    }
}

@Composable
private fun ActiveRideCard(
    ride: RideEntity,
    onComplete: () -> Unit
) {
    val ext = Cap10Theme.colors
    val (accent, container, icon) = categoryStyle(ride.category)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = container,
        border = BorderStroke(1.5.dp, accent),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_ride_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    label = "ACTIVE TRIP • ${ride.category}",
                    textColor = Color.White,
                    backgroundColor = accent,
                    icon = icon
                )
                Text(
                    text = formatInr(ride.netEarning),
                    style = MaterialTheme.typography.titleLarge,
                    color = accent
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Passenger: ${ride.passengerName} (${ride.passengerRating}★)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                RouteTimeline(
                    pickup = ride.pickupAddress,
                    drop = ride.dropAddress
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Navigation,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${ride.distanceKm} km • ${ride.durationLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Button(
                onClick = onComplete,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ext.online,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("complete_ride_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Complete Trip & Credit ${formatInr(ride.netEarning)}",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun RideRequestCard(
    ride: RideEntity,
    enabled: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    val ext = Cap10Theme.colors
    val (accent, container, icon) = categoryStyle(ride.category)
    var showFareDetails by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (ride.isPriority) 1.5.dp else 1.dp,
            color = if (ride.isPriority) ext.medical else ext.cardBorder
        ),
        shadowElevation = if (ride.isPriority) 3.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ride_card_${ride.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusPill(
                            label = runCatching { RideCategory.valueOf(ride.category).label }.getOrDefault(ride.category),
                            textColor = accent,
                            backgroundColor = container,
                            icon = icon
                        )
                        if (ride.isPriority) {
                            StatusPill(
                                label = "0% FEE",
                                textColor = Color.White,
                                backgroundColor = ext.medical
                            )
                        }
                    }
                    Text(
                        text = "${ride.scheduledTime} • ${ride.distanceKm} km",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatInr(ride.netEarning),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Net Take-Home",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.online
                    )
                }
            }

            RouteTimeline(
                pickup = ride.pickupAddress,
                drop = ride.dropAddress
            )

            // Passenger & Notes Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = ext.online,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${ride.passengerName} (${ride.passengerRating}★)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showFareDetails = !showFareDetails }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Fare Breakup",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                    Icon(
                        imageVector = if (showFareDetails) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = "Toggle fare breakdown",
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            AnimatedVisibility(visible = showFareDetails) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        FareRow("Base Fare", formatInr(ride.baseFare))
                        FareRow("Distance (${ride.distanceKm} km)", formatInr(ride.distanceFare))
                        FareRow("Bonus / Surge", "+${formatInr(ride.bonusFare)}", ext.online)
                        FareRow(
                            "Platform Fee",
                            if (ride.platformFee == 0.0) "₹0 (Medical Waived)" else "-${formatInr(ride.platformFee)}",
                            if (ride.platformFee == 0.0) ext.medical else ext.mutedText
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 3.dp))
                        FareRow("Driver Net Earning", formatInr(ride.netEarning), MaterialTheme.colorScheme.onSurface, bold = true)
                        if (ride.notes.isNotBlank()) {
                            Text(
                                text = ride.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDecline,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier
                        .weight(0.38f)
                        .height(48.dp)
                        .testTag("decline_ride_${ride.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Pass", style = MaterialTheme.typography.labelLarge)
                }

                Button(
                    onClick = onAccept,
                    enabled = enabled,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (ride.isPriority) ext.medical else Obsidian900,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.62f)
                        .height(48.dp)
                        .testTag("accept_ride_${ride.id}")
                ) {
                    Text(
                        text = if (ride.isPriority) "Accept Priority" else "Accept Ride",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun RouteTimeline(pickup: String, drop: String) {
    val ext = Cap10Theme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(ext.online)
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(22.dp)
                    .background(ext.cardBorder)
            )
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(ext.sos)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = pickup,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = drop,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FareRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodySmall,
            color = if (bold) MaterialTheme.colorScheme.onSurface else Cap10Theme.colors.mutedText
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor
        )
    }
}

@Composable
private fun CompletedRideRow(ride: RideEntity) {
    val ext = Cap10Theme.colors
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
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(ext.onlineContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = ext.online,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${ride.pickupAddress.substringBefore(",")} → ${ride.dropAddress.substringBefore(",")}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${ride.scheduledTime} • ${ride.distanceKm} km • ${ride.passengerName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "+${formatInr(ride.netEarning)}",
                style = MaterialTheme.typography.titleSmall,
                color = ext.online
            )
        }
    }
}
