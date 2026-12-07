package com.example.ui.components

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.BatchHealthStatus
import com.example.data.model.FarmBatch
import com.example.data.model.FarmCategory
import com.example.data.model.FarmMetricsSummary
import com.example.ui.i18n.FarmStrings
import com.example.ui.theme.DaveAquaBlue
import com.example.ui.theme.DaveAquaSoft
import com.example.ui.theme.DaveGoldAccent
import com.example.ui.theme.DaveGreenDark
import com.example.ui.theme.DaveGreenPrimary
import com.example.ui.theme.DaveLimeSoft
import com.example.ui.theme.DavePoultryAmber
import com.example.ui.theme.DavePoultrySoft
import com.example.ui.theme.DaveSageGreen
import com.example.ui.theme.DaveSuccess
import com.example.ui.theme.DaveTerracotta
import com.example.ui.theme.DaveTerracottaSoft
import com.example.ui.theme.DaveWarning
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

fun formatMyr(amount: Double): String =
    String.format(Locale.US, "RM %,.2f", amount)

fun formatNumberClean(amount: Double): String =
    if (amount % 1.0 == 0.0) String.format(Locale.US, "%,.0f", amount)
    else String.format(Locale.US, "%,.1f", amount)

fun formatTimestamp(ts: Timestamp?): String {
    val date = ts?.toDate() ?: return "Just now"
    return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(date)
}

fun categoryColor(category: FarmCategory): Color = when (category) {
    FarmCategory.DAIRY -> DaveGreenPrimary
    FarmCategory.AQUACULTURE -> DaveAquaBlue
    FarmCategory.POULTRY -> DavePoultryAmber
}

fun categoryContainerColor(category: FarmCategory): Color = when (category) {
    FarmCategory.DAIRY -> DaveLimeSoft
    FarmCategory.AQUACULTURE -> DaveAquaSoft
    FarmCategory.POULTRY -> DavePoultrySoft
}

fun healthStatusColor(status: BatchHealthStatus): Color = when (status) {
    BatchHealthStatus.HEALTHY -> DaveSuccess
    BatchHealthStatus.ATTENTION -> DaveWarning
    BatchHealthStatus.COMPLETED -> DaveAquaBlue
}

fun healthStatusContainerColor(status: BatchHealthStatus): Color = when (status) {
    BatchHealthStatus.HEALTHY -> DaveLimeSoft
    BatchHealthStatus.ATTENTION -> DavePoultrySoft
    BatchHealthStatus.COMPLETED -> DaveAquaSoft
}

@Composable
fun DaveBrandHeader(
    language: AppLanguage,
    attentionCount: Int,
    onToggleLanguage: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenAlerts: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DaveGreenDark, DaveGreenPrimary, DaveSageGreen)
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DaveGoldAccent.copy(alpha = 0.22f))
                        .border(1.5.dp, DaveGoldAccent, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Eco,
                        contentDescription = "DAVE Farm Logo",
                        tint = DaveGoldAccent,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "DAVE",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = DaveGoldAccent,
                        letterSpacing = 1.5.sp,
                        maxLines = 1
                    )
                    Text(
                        text = FarmStrings.brandSubtitle(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f),
                        letterSpacing = 0.8.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onToggleLanguage)
                        .testTag("header_language_toggle")
                ) {
                    Text(
                        text = if (language == AppLanguage.BN) "বাংলা" else "EN",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                IconButton(
                    onClick = onOpenHelp,
                    modifier = Modifier.testTag("header_help_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = FarmStrings.helpCentre(language),
                        tint = Color.White
                    )
                }

                IconButton(
                    onClick = onOpenAlerts,
                    modifier = Modifier.testTag("header_alerts_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (attentionCount > 0) {
                                Badge(
                                    containerColor = DaveTerracotta,
                                    contentColor = Color.White
                                ) {
                                    Text(attentionCount.toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Farm Alerts",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FarmHelpDialog(
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    val isBn = language == AppLanguage.BN
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isBn) "DAVE ফার্ম সহায়িকা" else "DAVE Farm Guide",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isBn) {
                        "১. ব্যাচ ট্যাবে গরু, মাছ ও মুরগির ব্যাচ এবং স্বাস্থ্য অবস্থা আপডেট করুন।"
                    } else {
                        "1. Use Batches to track Dairy herds, Aquaculture ponds, and Poultry flocks along with health status."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = if (isBn) {
                        "২. উৎপাদন ট্যাবে প্রতিদিনের দুধ, মাছ ও ডিমের পরিমাণ সংরক্ষণ করুন।"
                    } else {
                        "2. Log daily milk (Liters), fish (kg), and eggs in the Yield tab tied to any batch."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = if (isBn) {
                        "৩. হিসাব ট্যাবে MYR মুদ্রায় বিক্রি ও খাদ্য/চিকিৎসার খরচ নথিভুক্ত করুন।"
                    } else {
                        "3. Record real farm sales income and feed/vet expenses in MYR in the Ledger tab. All records sync securely to your Google account."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isBn) "বুঝেছি" else "Got it")
            }
        }
    )
}

@Composable
fun FarmAlertsDialog(
    language: AppLanguage,
    batches: List<FarmBatch>,
    metrics: FarmMetricsSummary,
    onGoToBatches: () -> Unit,
    onDismiss: () -> Unit
) {
    val isBn = language == AppLanguage.BN
    val attentionBatches = batches.filter { it.resolvedHealthStatus() == BatchHealthStatus.ATTENTION }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isBn) "খামার সতর্কতা ও সারসংক্ষেপ" else "Farm Activity & Alerts",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (attentionBatches.isEmpty()) DaveLimeSoft else DaveTerracottaSoft
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (attentionBatches.isEmpty()) Icons.Default.CheckCircle else Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = if (attentionBatches.isEmpty()) DaveSuccess else DaveTerracotta
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (attentionBatches.isEmpty()) {
                                if (isBn) "সব সক্রিয় ব্যাচ সুস্থ আছে।" else "All active farm batches are healthy."
                            } else {
                                if (isBn) "${attentionBatches.size}টি ব্যাচে নজরদারি প্রয়োজন।"
                                else "${attentionBatches.size} batch(es) marked for Attention."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                attentionBatches.take(3).forEach { batch ->
                    Text(
                        text = "• ${batch.name} (${batch.quantity} ${batch.unit})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = if (isBn) {
                        "আজকের উৎপাদন এন্ট্রি: ${metrics.todayYieldCount}টি • নিট ব্যালেন্স: ${formatMyr(metrics.netBalanceMYR)}"
                    } else {
                        "Today's yield logs: ${metrics.todayYieldCount} • Net balance: ${formatMyr(metrics.netBalanceMYR)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            if (attentionBatches.isNotEmpty()) {
                TextButton(onClick = {
                    onDismiss()
                    onGoToBatches()
                }) {
                    Text(if (isBn) "ব্যাচ দেখুন" else "View Batches")
                }
            }
            TextButton(onClick = onDismiss) {
                Text(if (isBn) "বন্ধ করুন" else "Close")
            }
        }
    )
}
