package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.FarmMetricsSummary
import com.example.data.model.LedgerCategory
import com.example.data.model.LedgerEntry
import com.example.data.model.LedgerEntryType
import com.example.ui.components.formatMyr
import com.example.ui.components.formatTimestamp
import com.example.ui.i18n.FarmStrings
import com.example.ui.theme.DaveCreamBg
import com.example.ui.theme.DaveGoldAccent
import com.example.ui.theme.DaveGreenDark
import com.example.ui.theme.DaveGreenPrimary
import com.example.ui.theme.DaveLimeSoft
import com.example.ui.theme.DaveOutline
import com.example.ui.theme.DaveSuccess
import com.example.ui.theme.DaveTerracotta
import com.example.ui.theme.DaveTerracottaSoft
import com.example.ui.viewmodel.UiState

@Composable
fun LedgerScreen(
    language: AppLanguage,
    ledgerState: UiState<List<LedgerEntry>>,
    metrics: FarmMetricsSummary,
    onOpenAddLedger: () -> Unit,
    onDeleteLedgerEntry: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN
    var typeFilter by remember { mutableStateOf<LedgerEntryType?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DaveCreamBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenAddLedger,
                containerColor = DaveGreenPrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("ledger_add_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = FarmStrings.recordSale(language)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
            ) {
                // MYR Net Profit & Income/Expense Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DaveGreenPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = FarmStrings.netFarmBalance(language),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = formatMyr(metrics.netBalanceMYR),
                            style = MaterialTheme.typography.headlineMedium,
                            color = DaveGoldAccent
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = FarmStrings.totalSalesLabel(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "+ ${formatMyr(metrics.totalIncomeMYR)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB7F0B1)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = FarmStrings.totalExpensesLabel(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "- ${formatMyr(metrics.totalExpenseMYR)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFC5B3)
                                )
                            }
                        }
                    }
                }

                // Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = typeFilter == null,
                        onClick = { typeFilter = null },
                        label = { Text(if (isBn) "সব হিসাব" else "All") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DaveGreenPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = typeFilter == LedgerEntryType.INCOME,
                        onClick = { typeFilter = LedgerEntryType.INCOME },
                        label = { Text(FarmStrings.ledgerTypeLabel(LedgerEntryType.INCOME, language)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DaveGreenPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = typeFilter == LedgerEntryType.EXPENSE,
                        onClick = { typeFilter = LedgerEntryType.EXPENSE },
                        label = { Text(FarmStrings.ledgerTypeLabel(LedgerEntryType.EXPENSE, language)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DaveTerracotta,
                            selectedLabelColor = Color.White
                        )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                when (ledgerState) {
                    UiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = DaveGreenPrimary)
                        }
                    }
                    is UiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ledgerState.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    is UiState.Success -> {
                        val filtered = if (typeFilter == null) {
                            ledgerState.data
                        } else {
                            ledgerState.data.filter { it.resolvedEntryType() == typeFilter }
                        }

                        if (filtered.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                        contentDescription = null,
                                        tint = DaveGreenPrimary.copy(alpha = 0.6f),
                                        modifier = Modifier.size(52.dp)
                                    )
                                    Text(
                                        text = if (isBn) "কোনো লেনদেন লেখা নেই" else "No ledger entries yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DaveGreenDark
                                    )
                                    Text(
                                        text = if (isBn) {
                                            "দুধ, মাছ, ডিম বিক্রি অথবা খাদ্য ও ওষুধের খরচ লিখতে + বাটনে ট্যাপ করুন।"
                                        } else {
                                            "Tap + to record farm produce sales or feed/vet expenses in MYR."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 88.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(filtered, key = { it.id.ifBlank { "${it.title}_${it.amountMYR}" } }) { entry ->
                                    LedgerEntryCard(
                                        entry = entry,
                                        language = language,
                                        onDelete = { onDeleteLedgerEntry(entry.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LedgerEntryCard(
    entry: LedgerEntry,
    language: AppLanguage,
    onDelete: () -> Unit
) {
    val isIncome = entry.resolvedEntryType() == LedgerEntryType.INCOME
    val accent = if (isIncome) DaveSuccess else DaveTerracotta
    val container = if (isIncome) DaveLimeSoft else DaveTerracottaSoft

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DaveOutline.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(container),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isIncome) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                    contentDescription = FarmStrings.ledgerTypeLabel(entry.resolvedEntryType(), language),
                    tint = accent
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val catLabel = FarmStrings.ledgerCategoryLabel(entry.resolvedCategory(), language)
                val partySuffix = if (!entry.partyName.isNullOrBlank()) " • ${entry.partyName}" else ""
                Text(
                    text = "$catLabel$partySuffix",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatTimestamp(entry.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = (if (isIncome) "+ " else "- ") + formatMyr(entry.amountMYR),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_ledger_${entry.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete ledger entry",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun AddLedgerDialog(
    language: AppLanguage,
    initialType: LedgerEntryType = LedgerEntryType.INCOME,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        entryType: LedgerEntryType,
        category: LedgerCategory,
        amountMYR: Double,
        partyName: String?,
        notes: String?
    ) -> Unit
) {
    val isBn = language == AppLanguage.BN
    var entryType by remember { mutableStateOf(initialType) }
    var category by remember {
        mutableStateOf(
            if (initialType == LedgerEntryType.INCOME) LedgerCategory.DAIRY else LedgerCategory.FEED
        )
    }
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var partyName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(FarmStrings.recordSale(language)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LedgerEntryType.entries.forEach { type ->
                        FilterChip(
                            selected = entryType == type,
                            onClick = {
                                entryType = type
                                category = if (type == LedgerEntryType.INCOME) {
                                    LedgerCategory.DAIRY
                                } else {
                                    LedgerCategory.FEED
                                }
                            },
                            label = { Text(FarmStrings.ledgerTypeLabel(type, language)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (type == LedgerEntryType.INCOME) DaveGreenPrimary else DaveTerracotta,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LedgerCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(FarmStrings.ledgerCategoryLabel(cat, language)) }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text(if (isBn) "বিবরণ" else "Description") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_ledger_title")
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(12) },
                    label = { Text(if (isBn) "পরিমাণ (MYR)" else "Amount (MYR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_ledger_amount")
                )

                OutlinedTextField(
                    value = partyName,
                    onValueChange = { partyName = it.take(60) },
                    label = { Text(if (isBn) "ক্রেতা / সরবরাহকারী (ঐচ্ছিক)" else "Buyer / Supplier (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(200) },
                    label = { Text(if (isBn) "নোট (ঐচ্ছিক)" else "Notes (Optional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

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
                    val cleanTitle = title.trim()
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    when {
                        cleanTitle.length < 2 -> errorText = if (isBn) "কমপক্ষে ২ অক্ষরের বিবরণ লিখুন" else "Enter at least 2 characters for description"
                        amt <= 0.0 || amt > 10_000_000.0 -> errorText = if (isBn) "সঠিক MYR পরিমাণ লিখুন" else "Enter valid MYR amount > 0"
                        else -> {
                            errorText = null
                            onConfirm(cleanTitle, entryType, category, amt, partyName.trim(), notes.trim())
                        }
                    }
                },
                modifier = Modifier.testTag("save_ledger_button")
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
