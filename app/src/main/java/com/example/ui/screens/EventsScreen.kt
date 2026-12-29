package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CommunityEventEntity
import com.example.ui.Cap10UiState
import com.example.ui.components.StatusPill
import com.example.ui.theme.Amber400
import com.example.ui.theme.Cap10Theme
import com.example.ui.theme.Obsidian900

@Composable
fun EventsScreen(
    state: Cap10UiState,
    onToggleRsvp: (CommunityEventEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ext = Cap10Theme.colors
    val featured = state.communityEvents.firstOrNull { it.isFeatured }
    val others = state.communityEvents.filter { !it.isFeatured }

    fun shareEvent(event: CommunityEventEntity) {
        val text = "Join me at ${event.title} on ${event.dateLabel} (${event.timeLabel}) at ${event.venue}, ${event.city}. Organized by CAP10 Driver Community!"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Invite Fellow Driver"))
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (featured != null) {
            item(key = "featured_event") {
                FeaturedEventCard(
                    event = featured,
                    onToggleRsvp = { onToggleRsvp(featured) },
                    onShare = { shareEvent(featured) }
                )
            }
        }

        item(key = "schedule_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Community Schedule 2027",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${state.communityEvents.count { it.isRsvped }} registered",
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.online
                )
            }
        }

        items(others, key = { "event_${it.id}" }) { event ->
            EventScheduleCard(
                event = event,
                onToggleRsvp = { onToggleRsvp(event) },
                onShare = { shareEvent(event) }
            )
        }
    }
}

@Composable
private fun FeaturedEventCard(
    event: CommunityEventEntity,
    onToggleRsvp: () -> Unit,
    onShare: () -> Unit
) {
    val ext = Cap10Theme.colors
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_community_banner_1798508393064)
    } else null

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("featured_event_card")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                AsyncImage(
                    model = R.drawable.img_community_banner_1798508393064,
                    contentDescription = stringResource(R.string.cd_community_banner),
                    placeholder = previewPainter,
                    error = previewPainter,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Obsidian900.copy(alpha = 0.85f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                        .align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        label = "ANNUAL FLAGSHIP",
                        textColor = Obsidian900,
                        backgroundColor = Amber400
                    )
                    if (event.isRsvped) {
                        StatusPill(
                            label = "REGISTERED",
                            textColor = Color.White,
                            backgroundColor = ext.online,
                            icon = Icons.Filled.CheckCircle
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "${event.dateLabel} • ${event.city}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Amber400
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = event.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                EventMetaLine(Icons.Filled.Schedule, event.timeLabel)
                EventMetaLine(Icons.Filled.LocationOn, "${event.venue}, ${event.city}")

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val fillRatio = (event.registeredCount.toFloat() / event.capacity.toFloat()).coerceIn(0f, 1f)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${event.registeredCount} / ${event.capacity} drivers attending",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.mutedText
                        )
                        Text(
                            text = "${(event.capacity - event.registeredCount).coerceAtLeast(0)} seats left",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.gold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { fillRatio },
                        color = ext.gold,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (event.isRsvped) {
                        OutlinedButton(
                            onClick = onToggleRsvp,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("rsvp_event_${event.id}")
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ext.online, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Seat Confirmed", color = ext.online, style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Button(
                            onClick = onToggleRsvp,
                            colors = ButtonDefaults.buttonColors(containerColor = Obsidian900, contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("rsvp_event_${event.id}")
                        ) {
                            Text("Reserve Free Seat", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.testTag("share_event_${event.id}")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share event invite", tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
private fun EventScheduleCard(
    event: CommunityEventEntity,
    onToggleRsvp: () -> Unit,
    onShare: () -> Unit
) {
    val ext = Cap10Theme.colors
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (event.isRsvped) ext.online else ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("event_card_${event.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                StatusPill(
                    label = event.category.uppercase(),
                    textColor = ext.outstation,
                    backgroundColor = ext.outstationContainer
                )
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.testTag("share_event_${event.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Share event",
                        tint = ext.mutedText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = event.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = event.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            EventMetaLine(Icons.Filled.CalendarMonth, "${event.dateLabel} • ${event.timeLabel}")
            EventMetaLine(Icons.Filled.LocationOn, "${event.venue}, ${event.city}")
            EventMetaLine(Icons.Filled.Groups, "${event.registeredCount}/${event.capacity} registered")

            if (event.isRsvped) {
                OutlinedButton(
                    onClick = onToggleRsvp,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("rsvp_event_${event.id}")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ext.online, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Registered — Tap to Cancel", color = ext.online, style = MaterialTheme.typography.labelLarge)
                }
            } else {
                Button(
                    onClick = onToggleRsvp,
                    colors = ButtonDefaults.buttonColors(containerColor = Obsidian900, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("rsvp_event_${event.id}")
                ) {
                    Text("RSVP Now (Free Entry)", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun EventMetaLine(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Cap10Theme.colors.mutedText,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
