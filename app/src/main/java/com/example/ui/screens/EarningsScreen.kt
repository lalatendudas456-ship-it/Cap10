package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PayoutTransactionEntity
import com.example.data.WelfareTier
import com.example.ui.Cap10UiState
import com.example.ui.components.StatusPill
import com.example.ui.components.formatInr
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber500
import com.example.ui.theme.Cap10Theme
import com.example.ui.theme.Obsidian800
import com.example.ui.theme.Obsidian900

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EarningsScreen(
    state: Cap10UiState,
    onWithdrawInstant: (Double) -> Unit,
    onRequestAdvance: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile
    val ext = Cap10Theme.colors
    val clipboard = LocalClipboardManager.current
    var showWithdrawSheet by remember { mutableStateOf(false) }
    var showAdvanceSheet by remember { mutableStateOf(false) }
    var copiedPass by remember { mutableStateOf(false) }

    val tier = runCatching { WelfareTier.valueOf(profile?.currentTier ?: "GOLD") }.getOrDefault(WelfareTier.GOLD)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Instant Payout Wallet Card
        item(key = "wallet_card") {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Obsidian900,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .background(Brush.linearGradient(listOf(Obsidian900, Obsidian800)))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    imageVector = Icons.Filled.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = Amber400,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Instant Payout Balance",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFCBD5E1)
                                )
                            }
                            StatusPill(
                                label = "0s IMPS",
                                textColor = Obsidian900,
                                backgroundColor = Color(0xFF6EE7B7),
                                icon = Icons.Filled.ElectricBolt
                            )
                        }

                        Text(
                            text = formatInr(profile?.walletBalance ?: 0.0),
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White
                        )

                        Text(
                            text = "Linked Bank: HDFC Bank •••• 4419 • Zero withdrawal fee",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8)
                        )

                        Button(
                            onClick = { showWithdrawSheet = true },
                            enabled = (profile?.walletBalance ?: 0.0) >= 100.0,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Amber500,
                                contentColor = Obsidian900
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("withdraw_instant_button")
                        ) {
                            Icon(Icons.Filled.ElectricBolt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Withdraw Instantly", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Transparent Fare Structure Bar
        item(key = "fare_split_card") {
            val driverShare = 100 - tier.commissionPercent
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Transparent Fare Split",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        StatusPill(
                            label = "${tier.displayName} Tier",
                            textColor = ext.onGoldContainer,
                            backgroundColor = ext.goldContainer,
                            icon = Icons.Filled.Star
                        )
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                    ) {
                        val driverW = size.width * (driverShare / 100f)
                        drawRoundRect(
                            color = ext.online,
                            topLeft = Offset.Zero,
                            size = Size(driverW - 4f, size.height),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        drawRoundRect(
                            color = Amber500,
                            topLeft = Offset(driverW + 4f, 0f),
                            size = Size(size.width - driverW - 4f, size.height),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "You keep $driverShare% + 100% tips",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = ext.online
                        )
                        Text(
                            text = "Platform ${tier.commissionPercent}%",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = ext.gold
                        )
                    }
                    Text(
                        text = "Medical Emergency rides carry 0% platform commission for all verified CAP10 drivers.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                }
            }
        }

        // Fuel Discount & Emergency Financial Support
        item(key = "perks_row") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ext.goldContainer,
                    border = BorderStroke(1.dp, ext.gold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Obsidian900),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.LocalGasStation, contentDescription = null, tint = Amber400)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Fuel Discount • ${tier.fuelDiscountPercent}% Cashback",
                                style = MaterialTheme.typography.titleSmall,
                                color = ext.onGoldContainer
                            )
                            Text(
                                text = "Code: ${profile?.fuelPassCode ?: "CAP10-FUEL"} • Saved ${formatInr(profile?.fuelCashbackBalance ?: 0.0)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.onGoldContainer.copy(alpha = 0.85f)
                            )
                        }
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(profile?.fuelPassCode ?: "CAP10-FUEL-8842"))
                                copiedPass = true
                            },
                            modifier = Modifier.testTag("copy_fuel_code_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = "Copy fuel discount code",
                                tint = ext.onGoldContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                if (copiedPass) {
                    Text(
                        text = "Fuel pass code copied! Show at any HPCL / IndianOil partner station.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.online,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ext.medicalContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.HealthAndSafety, contentDescription = null, tint = ext.medical)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Emergency Support Fund",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "0% interest micro-advance for medical or repair needs",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText
                            )
                        }
                        OutlinedButton(
                            onClick = { showAdvanceSheet = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("emergency_advance_button")
                        ) {
                            Text("Request", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Payout Ledger
        item(key = "ledger_header") {
            Text(
                text = "Payout & Earnings Ledger",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(state.transactions, key = { "tx_${it.id}" }) { tx ->
            TransactionRow(tx = tx)
        }
    }

    if (showWithdrawSheet && profile != null) {
        ModalBottomSheet(onDismissRequest = { showWithdrawSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Instant IMPS Withdrawal", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Available balance: ${formatInr(profile.walletBalance)} • Transfers in seconds to HDFC •••• 4419",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
                val options = listOf(1000.0, 2500.0, profile.walletBalance).distinct().filter { it <= profile.walletBalance && it > 0 }
                options.forEach { amt ->
                    Button(
                        onClick = {
                            onWithdrawInstant(amt)
                            showWithdrawSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Obsidian900, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        val label = if (amt == profile.walletBalance) "Withdraw Full (${formatInr(amt)})" else "Withdraw ${formatInr(amt)}"
                        Text(label, style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showAdvanceSheet) {
        ModalBottomSheet(onDismissRequest = { showAdvanceSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Emergency Financial Support", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Pre-approved 0% interest micro-advance for Gold Tier partners. Repay automatically across 4 weekly splits.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
                listOf(1500.0, 3000.0, 5000.0).forEach { amt ->
                    Button(
                        onClick = {
                            onRequestAdvance(amt)
                            showAdvanceSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ext.medical, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Credit ${formatInr(amt)} Support Advance", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun TransactionRow(tx: PayoutTransactionEntity) {
    val ext = Cap10Theme.colors
    val color = if (tx.isCredit) ext.online else MaterialTheme.colorScheme.onSurface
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
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (tx.isCredit) ext.onlineContainer else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (tx.isCredit) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                    contentDescription = null,
                    tint = if (tx.isCredit) ext.online else ext.mutedText,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${tx.subtitle} • ${tx.timestampLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = (if (tx.isCredit) "+" else "-") + formatInr(tx.amount),
                style = MaterialTheme.typography.titleSmall,
                color = color
            )
        }
    }
}
