package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.FarmMetricsSummary
import com.example.data.model.LedgerEntryType
import com.example.data.model.UserProfile
import com.example.ui.components.formatMyr
import com.example.ui.i18n.FarmStrings
import com.example.ui.theme.DaveCreamBg
import com.example.ui.theme.DaveGoldAccent
import com.example.ui.theme.DaveGreenDark
import com.example.ui.theme.DaveGreenPrimary
import com.example.ui.theme.DaveLimeCard
import com.example.ui.theme.DaveLimeSoft
import com.example.ui.theme.DaveOutline
import com.example.ui.theme.DaveTerracotta

@Composable
fun MeProfileScreen(
    language: AppLanguage,
    currentUserId: String,
    userEmail: String?,
    profile: UserProfile?,
    metrics: FarmMetricsSummary,
    isMutating: Boolean,
    onUpdateProfile: (String, String, String, AppLanguage, () -> Unit) -> Unit,
    onQuickAddLedger: (LedgerEntryType) -> Unit,
    onToggleLanguage: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN
    var showEditDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DaveCreamBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Owner & Farm Profile Card (mirroring screenshot #2 structure safely)
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DaveOutline, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(DaveLimeSoft)
                                    .border(2.dp, DaveGoldAccent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Owner Avatar",
                                    tint = DaveGreenPrimary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile?.ownerName ?: "DAVE Farmer",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = DaveGreenDark
                                )
                                Text(
                                    text = userEmail ?: currentUserId.take(12),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = DaveGoldAccent.copy(alpha = 0.28f)
                            ) {
                                Text(
                                    text = "DAVE",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = DaveGreenDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DaveLimeCard
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ProfileDetailRow(
                                    label = if (isBn) "খামারের নাম" else "Farm Name",
                                    value = profile?.farmName ?: "DAVE Integrated Farm"
                                )
                                HorizontalDivider(color = DaveOutline.copy(alpha = 0.5f))
                                ProfileDetailRow(
                                    label = if (isBn) "এলাকা / জেলা" else "Location",
                                    value = profile?.location ?: "Malaysia"
                                )
                                HorizontalDivider(color = DaveOutline.copy(alpha = 0.5f))
                                ProfileDetailRow(
                                    label = if (isBn) "ফার্ম আইডি" else "Farm ID",
                                    value = currentUserId.take(8).uppercase()
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { showEditDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_farm_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isBn) "খামার প্রোফাইল সম্পাদনা করুন" else "Edit Farm Details")
                        }
                    }
                }
            }

            // 2. Dual Accounting Highlight Cards (Sales Income vs Expenses)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = DaveGreenPrimary,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = FarmStrings.totalSalesLabel(language),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = formatMyr(metrics.totalIncomeMYR),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Button(
                                onClick = { onQuickAddLedger(LedgerEntryType.INCOME) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DaveLimeSoft,
                                    contentColor = DaveGreenDark
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (isBn) "+ বিক্রি" else "+ Income")
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = DaveGreenPrimary,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = FarmStrings.totalExpensesLabel(language),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = formatMyr(metrics.totalExpenseMYR),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = DaveGoldAccent
                            )
                            Button(
                                onClick = { onQuickAddLedger(LedgerEntryType.EXPENSE) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DaveTerracotta,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (isBn) "+ খরচ" else "+ Expense")
                            }
                        }
                    }
                }
            }

            // 3. Farm Overview Grid
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DaveGreenPrimary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isBn) "আমার খামার সারসংক্ষেপ" else "My Farm Overview",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OverviewStatCard(
                                icon = Icons.Default.AccountBalanceWallet,
                                label = FarmStrings.netFarmBalance(language),
                                value = formatMyr(metrics.netBalanceMYR),
                                modifier = Modifier.weight(1f)
                            )
                            OverviewStatCard(
                                icon = Icons.Default.Agriculture,
                                label = FarmStrings.activeBatchesLabel(language),
                                value = "${metrics.activeBatchCount}",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OverviewStatCard(
                                icon = Icons.Default.Inventory2,
                                label = if (isBn) "মোট পশুপাখি/মাছ" else "Total Active Stock",
                                value = "${metrics.totalStockCount}",
                                modifier = Modifier.weight(1f)
                            )
                            OverviewStatCard(
                                icon = Icons.Default.WaterDrop,
                                label = if (isBn) "আজকের লগ" else "Today's Yield Logs",
                                value = "${metrics.todayYieldCount}",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 4. Language & Sign Out Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleLanguage,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("profile_language_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = "Switch Language",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isBn) "English" else "বাংলা")
                    }

                    Button(
                        onClick = onSignOut,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DaveTerracotta,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign Out",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isBn) "সাইন আউট" else "Sign Out")
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            language = language,
            initialFarmName = profile?.farmName ?: "DAVE Integrated Farm",
            initialOwnerName = profile?.ownerName ?: "DAVE Farmer",
            initialLocation = profile?.location ?: "Malaysia",
            isSaving = isMutating,
            onDismiss = { showEditDialog = false },
            onConfirm = { farmName, ownerName, location, newLang ->
                onUpdateProfile(farmName, ownerName, location, newLang) {
                    showEditDialog = false
                }
            }
        )
    }
}

@Composable
private fun ProfileDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = DaveGreenDark
        )
    }
}

@Composable
private fun OverviewStatCard(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DaveCreamBg,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = DaveGreenPrimary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = DaveGreenDark
            )
        }
    }
}

@Composable
private fun EditProfileDialog(
    language: AppLanguage,
    initialFarmName: String,
    initialOwnerName: String,
    initialLocation: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, AppLanguage) -> Unit
) {
    val isBn = language == AppLanguage.BN
    var farmName by remember { mutableStateOf(initialFarmName) }
    var ownerName by remember { mutableStateOf(initialOwnerName) }
    var location by remember { mutableStateOf(initialLocation) }
    var selectedLang by remember { mutableStateOf(language) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) "খামার প্রোফাইল" else "Edit Farm Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = farmName,
                    onValueChange = { farmName = it.take(60) },
                    label = { Text(if (isBn) "খামারের নাম" else "Farm Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { ownerName = it.take(60) },
                    label = { Text(if (isBn) "মালিকের নাম" else "Owner Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it.take(60) },
                    label = { Text(if (isBn) "এলাকা / শহর" else "Location") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedLang == AppLanguage.EN,
                        onClick = { selectedLang = AppLanguage.EN },
                        label = { Text("English") }
                    )
                    FilterChip(
                        selected = selectedLang == AppLanguage.BN,
                        onClick = { selectedLang = AppLanguage.BN },
                        label = { Text("বাংলা") }
                    )
                }
                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = DaveGreenPrimary),
                onClick = {
                    val cleanFarm = farmName.trim()
                    val cleanOwner = ownerName.trim()
                    val cleanLoc = location.trim()
                    when {
                        cleanFarm.length < 2 -> errorText = if (isBn) "খামারের নাম কমপক্ষে ২ অক্ষর দিন" else "Farm name needs at least 2 characters"
                        cleanOwner.length < 2 -> errorText = if (isBn) "মালিকের নাম কমপক্ষে ২ অক্ষর দিন" else "Owner name needs at least 2 characters"
                        cleanLoc.isEmpty() -> errorText = if (isBn) "এলাকা লিখুন" else "Location is required"
                        else -> {
                            errorText = null
                            onConfirm(cleanFarm, cleanOwner, cleanLoc, selectedLang)
                        }
                    }
                }
            ) {
                Text(if (isBn) "সংরক্ষণ করুন" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isBn) "বাতিল" else "Cancel")
            }
        }
    )
}
