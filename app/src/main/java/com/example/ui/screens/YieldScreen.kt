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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import com.example.data.model.FarmBatch
import com.example.data.model.FarmCategory
import com.example.data.model.FarmMetricsSummary
import com.example.data.model.YieldLog
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryContainerColor
import com.example.ui.components.formatNumberClean
import com.example.ui.components.formatTimestamp
import com.example.ui.i18n.FarmStrings
import com.example.ui.theme.DaveAquaBlue
import com.example.ui.theme.DaveAquaSoft
import com.example.ui.theme.DaveCreamBg
import com.example.ui.theme.DaveGreenDark
import com.example.ui.theme.DaveGreenPrimary
import com.example.ui.theme.DaveLimeSoft
import com.example.ui.theme.DaveOutline
import com.example.ui.theme.DavePoultryAmber
import com.example.ui.theme.DavePoultrySoft
import com.example.ui.viewmodel.UiState

@Composable
fun YieldScreen(
    language: AppLanguage,
    yieldsState: UiState<List<YieldLog>>,
    metrics: FarmMetricsSummary,
    onOpenLogYield: () -> Unit,
    onDeleteYield: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DaveCreamBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenLogYield,
                containerColor = DaveGreenPrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("yield_add_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = FarmStrings.logYield(language)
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
                // Summary Strip across Dairy, Aquaculture, Poultry
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    YieldSummaryChip(
                        label = FarmStrings.categoryLabel(FarmCategory.DAIRY, language),
                        value = "${formatNumberClean(metrics.dairyYieldTotal)} L",
                        containerColor = DaveLimeSoft,
                        accentColor = DaveGreenPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    YieldSummaryChip(
                        label = FarmStrings.categoryLabel(FarmCategory.AQUACULTURE, language),
                        value = "${formatNumberClean(metrics.aquaYieldTotal)} kg",
                        containerColor = DaveAquaSoft,
                        accentColor = DaveAquaBlue,
                        modifier = Modifier.weight(1f)
                    )
                    YieldSummaryChip(
                        label = FarmStrings.categoryLabel(FarmCategory.POULTRY, language),
                        value = "${formatNumberClean(metrics.poultryYieldTotal)}",
                        containerColor = DavePoultrySoft,
                        accentColor = DavePoultryAmber,
                        modifier = Modifier.weight(1f)
                    )
                }

                when (yieldsState) {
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
                                text = yieldsState.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    is UiState.Success -> {
                        val logs = yieldsState.data
                        if (logs.isEmpty()) {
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
                                        imageVector = Icons.Default.WaterDrop,
                                        contentDescription = null,
                                        tint = DaveGreenPrimary.copy(alpha = 0.6f),
                                        modifier = Modifier.size(52.dp)
                                    )
                                    Text(
                                        text = if (isBn) "কোনো উৎপাদন রেকর্ড নেই" else "No production logs yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DaveGreenDark
                                    )
                                    Text(
                                        text = if (isBn) {
                                            "নিচের + বাটনে ট্যাপ করে আজকের দুধ, মাছ বা ডিমের হিসাব যোগ করুন।"
                                        } else {
                                            "Tap + to record daily milk liters, fish weight, or egg counts."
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
                                items(logs, key = { it.id.ifBlank { "${it.batchName}_${it.amount}" } }) { log ->
                                    YieldLogCard(
                                        log = log,
                                        language = language,
                                        onDelete = { onDeleteYield(log.id) }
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
private fun YieldSummaryChip(
    label: String,
    value: String,
    containerColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
        }
    }
}

@Composable
private fun YieldLogCard(
    log: YieldLog,
    language: AppLanguage,
    onDelete: () -> Unit
) {
    val category = log.resolvedCategory()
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
                    .background(categoryContainerColor(category)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.WaterDrop,
                    contentDescription = log.batchName,
                    tint = categoryColor(category)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${formatNumberClean(log.amount)} ${log.unit}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${log.batchName} • ${FarmStrings.categoryLabel(category, language)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!log.notes.isNullOrBlank()) {
                    Text(
                        text = log.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = formatTimestamp(log.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_yield_${log.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete yield log",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AddYieldDialog(
    language: AppLanguage,
    batches: List<FarmBatch>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (
        batchId: String,
        batchName: String,
        category: FarmCategory,
        amount: Double,
        unit: String,
        notes: String?
    ) -> Unit
) {
    val isBn = language == AppLanguage.BN
    val firstBatch = batches.firstOrNull()
    var selectedBatchId by remember { mutableStateOf(firstBatch?.id ?: "GENERAL") }
    var batchName by remember { mutableStateOf(firstBatch?.name ?: "Dairy Collection") }
    var category by remember { mutableStateOf(firstBatch?.resolvedCategory() ?: FarmCategory.DAIRY) }
    var amountText by remember { mutableStateOf("") }
    var unit by remember {
        mutableStateOf(
            when (category) {
                FarmCategory.DAIRY -> "Liters"
                FarmCategory.AQUACULTURE -> "kg"
                FarmCategory.POULTRY -> "Eggs"
            }
        )
    }
    var notes by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(FarmStrings.logYield(language)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (batches.isNotEmpty()) {
                    Text(
                        text = if (isBn) "ব্যাচ বাছাই করুন" else "Select Batch",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        batches.forEach { batch ->
                            FilterChip(
                                selected = selectedBatchId == batch.id,
                                onClick = {
                                    selectedBatchId = batch.id
                                    batchName = batch.name
                                    category = batch.resolvedCategory()
                                    unit = when (category) {
                                        FarmCategory.DAIRY -> "Liters"
                                        FarmCategory.AQUACULTURE -> "kg"
                                        FarmCategory.POULTRY -> "Eggs"
                                    }
                                },
                                label = { Text(batch.name) }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FarmCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                category = cat
                                unit = when (cat) {
                                    FarmCategory.DAIRY -> "Liters"
                                    FarmCategory.AQUACULTURE -> "kg"
                                    FarmCategory.POULTRY -> "Eggs"
                                }
                            },
                            label = { Text(FarmStrings.categoryLabel(cat, language)) }
                        )
                    }
                }

                OutlinedTextField(
                    value = batchName,
                    onValueChange = {
                        batchName = it.take(60)
                        if (batches.none { b -> b.id == selectedBatchId && b.name == it }) {
                            selectedBatchId = "GENERAL"
                        }
                    },
                    label = { Text(if (isBn) "ব্যাচ / উৎসের নাম" else "Batch / Source Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(10) },
                        label = { Text(if (isBn) "পরিমাণ" else "Amount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_yield_amount")
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it.take(20) },
                        label = { Text(if (isBn) "একক" else "Unit") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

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
                    val cleanName = batchName.trim()
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    val cleanUnit = unit.trim()
                    when {
                        cleanName.isEmpty() -> errorText = if (isBn) "ব্যাচের নাম লিখুন" else "Batch name is required"
                        amt <= 0.0 || amt > 1_000_000.0 -> errorText = if (isBn) "সঠিক পরিমাণ লিখুন" else "Enter valid amount > 0"
                        cleanUnit.isEmpty() -> errorText = if (isBn) "একক লিখুন" else "Unit is required"
                        else -> {
                            errorText = null
                            onConfirm(selectedBatchId, cleanName, category, amt, cleanUnit, notes.trim())
                        }
                    }
                },
                modifier = Modifier.testTag("save_yield_button")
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
