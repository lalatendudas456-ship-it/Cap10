package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.KycDocumentEntity
import com.example.data.KycStatus
import com.example.data.WelfareTier
import com.example.ui.Cap10UiState
import com.example.ui.components.StatusPill
import com.example.ui.components.formatInr
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber500
import com.example.ui.theme.Cap10Theme
import com.example.ui.theme.Obsidian900

@Composable
fun WelfareScreen(
    state: Cap10UiState,
    onUploadKycDoc: (KycDocumentEntity, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile
    val ext = Cap10Theme.colors
    val currentTier = runCatching { WelfareTier.valueOf(profile?.currentTier ?: "GOLD") }.getOrDefault(WelfareTier.GOLD)
    val nextTier = WelfareTier.entries.getOrNull(currentTier.ordinal + 1)

    var pendingDocUpload by remember { mutableStateOf<KycDocumentEntity?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val targetDoc = pendingDocUpload
        if (uri != null && targetDoc != null) {
            onUploadKycDoc(targetDoc, uri.toString())
        }
        pendingDocUpload = null
    }

    val goldBgPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_welfare_gold_bg_1798508391925)
    } else null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Gold Tier Hero Banner
        item(key = "tier_hero_card") {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Obsidian900,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9.8f)
                ) {
                    AsyncImage(
                        model = R.drawable.img_welfare_gold_bg_1798508391925,
                        contentDescription = stringResource(R.string.cd_gold_tier_bg),
                        placeholder = goldBgPreview,
                        error = goldBgPreview,
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Obsidian900.copy(alpha = 0.65f),
                                        Obsidian900.copy(alpha = 0.90f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                label = "CAP10 ${currentTier.displayName.uppercase()} PARTNER",
                                textColor = Obsidian900,
                                backgroundColor = Amber400,
                                icon = Icons.Filled.WorkspacePremium
                            )
                            Text(
                                text = "${profile?.rating ?: 4.86}★",
                                style = MaterialTheme.typography.titleMedium,
                                color = Amber400
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "${currentTier.commissionPercent}% Commission • ${currentTier.fuelDiscountPercent}% Fuel Back",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            if (nextTier != null && profile != null) {
                                val progress = (profile.totalRides.toFloat() / nextTier.minRides.toFloat()).coerceIn(0f, 1f)
                                val remaining = (nextTier.minRides - profile.totalRides).coerceAtLeast(0)
                                Text(
                                    text = "$remaining rides left to unlock ${nextTier.displayName} (${nextTier.commissionPercent}% fee)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFCBD5E1)
                                )
                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = Amber400,
                                    trackColor = Color(0xFF334155),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            } else {
                                Text(
                                    text = "Top tier unlocked! Enjoy maximum bonuses & lowest fee.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF6EE7B7)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Welfare Tier Ladder
        item(key = "tier_ladder_title") {
            Text(
                text = "Driver Welfare Tiers",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(WelfareTier.entries, key = { "tier_${it.name}" }) { tier ->
            val isCurrent = tier == currentTier
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isCurrent) ext.goldContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (isCurrent) 1.5.dp else 1.dp,
                    color = if (isCurrent) ext.gold else ext.cardBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isCurrent) Obsidian900 else MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isCurrent) Icons.Filled.WorkspacePremium else Icons.Filled.Star,
                            contentDescription = null,
                            tint = if (isCurrent) Amber400 else ext.mutedText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = tier.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isCurrent) ext.onGoldContainer else MaterialTheme.colorScheme.onSurface
                            )
                            if (isCurrent) {
                                StatusPill("CURRENT", Color.White, Obsidian900)
                            }
                        }
                        Text(
                            text = "${tier.minRides}+ rides • ${tier.minRating}★ • ${tier.fuelDiscountPercent}% fuel off",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isCurrent) ext.onGoldContainer.copy(alpha = 0.85f) else ext.mutedText
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${tier.commissionPercent}% fee",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isCurrent) Obsidian900 else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "+${formatInr(tier.monthlyBonus.toDouble())}/mo",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.online
                        )
                    }
                }
            }
        }

        // Onboarding & Automated Verification Section
        item(key = "kyc_header") {
            Column(
                modifier = Modifier.padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "KYC & Auto-Approval",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    StatusPill(
                        label = "${state.verifiedDocCount}/${state.kycDocuments.size} VERIFIED",
                        textColor = ext.onOnlineContainer,
                        backgroundColor = ext.onlineContainer,
                        icon = Icons.Filled.CheckCircle
                    )
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Automated Approval Score",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${profile?.autoApprovalScore ?: 96}/100",
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.online
                            )
                        }
                        LinearProgressIndicator(
                            progress = { ((profile?.autoApprovalScore ?: 96) / 100f).coerceIn(0f, 1f) },
                            color = ext.online,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Text(
                            text = "Status: ${profile?.approvedStatus ?: "Verified Partner"} • Upload clear document photos for instant OCR check.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText
                        )
                    }
                }
            }
        }

        items(state.kycDocuments, key = { "kyc_${it.docType}" }) { doc ->
            KycDocumentCard(
                doc = doc,
                onUploadClick = {
                    pendingDocUpload = doc
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            )
        }
    }
}

@Composable
private fun KycDocumentCard(
    doc: KycDocumentEntity,
    onUploadClick: () -> Unit
) {
    val ext = Cap10Theme.colors
    val isVerified = doc.status == KycStatus.VERIFIED.name
    val icon = when (doc.docType) {
        "DL" -> Icons.Filled.Badge
        "AADHAAR" -> Icons.Filled.Fingerprint
        "PAN" -> Icons.Filled.CreditCard
        else -> Icons.Filled.Shield
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isVerified) ext.cardBorder else Amber500),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("kyc_card_${doc.docType.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isVerified) ext.onlineContainer else ext.goldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isVerified) ext.online else ext.gold,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = doc.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${doc.docNumberMasked} • ${doc.autoCheckNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusPill(
                    label = if (isVerified) "VERIFIED" else "PENDING",
                    textColor = if (isVerified) ext.onOnlineContainer else ext.onGoldContainer,
                    backgroundColor = if (isVerified) ext.onlineContainer else ext.goldContainer,
                    icon = if (isVerified) Icons.Filled.CheckCircle else Icons.Filled.Schedule
                )
            }

            if (!isVerified) {
                Button(
                    onClick = onUploadClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Obsidian900,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("upload_kyc_${doc.docType.lowercase()}")
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Upload & Auto-Verify", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
