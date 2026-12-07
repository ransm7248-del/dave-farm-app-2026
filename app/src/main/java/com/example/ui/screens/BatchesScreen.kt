package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Phishing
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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.data.model.BatchHealthStatus
import com.example.data.model.FarmBatch
import com.example.data.model.FarmCategory
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryContainerColor
import com.example.ui.components.healthStatusColor
import com.example.ui.components.healthStatusContainerColor
import com.example.ui.i18n.FarmStrings
import com.example.ui.theme.DaveCreamBg
import com.example.ui.theme.DaveGreenDark
import com.example.ui.theme.DaveGreenPrimary
import com.example.ui.theme.DaveLimeCard
import com.example.ui.theme.DaveLimeSoft
import com.example.ui.theme.DaveOutline
import com.example.ui.viewmodel.UiState

@Composable
fun BatchesScreen(
    language: AppLanguage,
    batchesState: UiState<List<FarmBatch>>,
    selectedCategory: FarmCategory?,
    onSelectCategory: (FarmCategory?) -> Unit,
    onOpenAddBatch: () -> Unit,
    onCycleHealthStatus: (FarmBatch, BatchHealthStatus) -> Unit,
    onDeleteBatch: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DaveCreamBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenAddBatch,
                containerColor = DaveGreenPrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("batches_add_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = FarmStrings.addBatch(language)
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text(if (isBn) "সবগুলো" else "All") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DaveGreenPrimary,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("filter_batches_all")
                    )
                    FarmCategory.entries.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { onSelectCategory(category) },
                            label = { Text(FarmStrings.categoryLabel(category, language)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DaveGreenPrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("filter_batches_${category.name.lowercase()}")
                        )
                    }
                }

                when (batchesState) {
                    UiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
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
                                text = batchesState.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    is UiState.Success -> {
                        val filtered = if (selectedCategory == null) {
                            batchesState.data
                        } else {
                            batchesState.data.filter { it.resolvedCategory() == selectedCategory }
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
                                        imageVector = Icons.Default.Agriculture,
                                        contentDescription = null,
                                        tint = DaveGreenPrimary.copy(alpha = 0.6f),
                                        modifier = Modifier.size(52.dp)
                                    )
                                    Text(
                                        text = if (isBn) "কোনো ব্যাচ পাওয়া যায়নি" else "No farm batches yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DaveGreenDark
                                    )
                                    Text(
                                        text = if (isBn) {
                                            "নিচের + বাটনে চাপ দিয়ে গরু, মাছ বা মুরগির ব্যাচ যোগ করুন।"
                                        } else {
                                            "Tap the + button below to add your first Dairy herd, Fish pond, or Poultry coop."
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
                                items(filtered, key = { it.id.ifBlank { it.name } }) { batch ->
                                    BatchCard(
                                        batch = batch,
                                        language = language,
                                        onCycleHealthStatus = onCycleHealthStatus,
                                        onDelete = { onDeleteBatch(batch.id) }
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
private fun BatchCard(
    batch: FarmBatch,
    language: AppLanguage,
    onCycleHealthStatus: (FarmBatch, BatchHealthStatus) -> Unit,
    onDelete: () -> Unit
) {
    val category = batch.resolvedCategory()
    val status = batch.resolvedHealthStatus()
    val nextStatus = when (status) {
        BatchHealthStatus.HEALTHY -> BatchHealthStatus.ATTENTION
        BatchHealthStatus.ATTENTION -> BatchHealthStatus.COMPLETED
        BatchHealthStatus.COMPLETED -> BatchHealthStatus.HEALTHY
    }
    val icon = when (category) {
        FarmCategory.DAIRY -> Icons.Default.Agriculture
        FarmCategory.AQUACULTURE -> Icons.Default.Phishing
        FarmCategory.POULTRY -> Icons.Default.Egg
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DaveOutline.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(categoryContainerColor(category)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = batch.name,
                        tint = categoryColor(category),
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = batch.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${FarmStrings.categoryLabel(category, language)} • ${batch.quantity} ${batch.unit}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_batch_${batch.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete batch",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!batch.notes.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DaveLimeCard
                ) {
                    Text(
                        text = batch.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = healthStatusContainerColor(status),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onCycleHealthStatus(batch, nextStatus) }
                        .testTag("batch_status_chip_${batch.id}")
                ) {
                    Text(
                        text = FarmStrings.healthLabel(status, language),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = healthStatusColor(status),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Text(
                    text = if (language == AppLanguage.BN) {
                        "স্ট্যাটাস বদলাতে ট্যাপ করুন"
                    } else {
                        "Tap badge to update status"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AddBatchDialog(
    language: AppLanguage,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        category: FarmCategory,
        quantity: Long,
        unit: String,
        healthStatus: BatchHealthStatus,
        notes: String?
    ) -> Unit
) {
    val isBn = language == AppLanguage.BN
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(FarmCategory.DAIRY) }
    var quantityText by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("Cows") }
    var notes by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(FarmStrings.addBatch(language)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                    FarmCategory.DAIRY -> "Cows"
                                    FarmCategory.AQUACULTURE -> "Fish"
                                    FarmCategory.POULTRY -> "Hens"
                                }
                            },
                            label = { Text(FarmStrings.categoryLabel(cat, language)) }
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    label = { Text(if (isBn) "ব্যাচ / শেডের নাম" else "Batch / Shed Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_batch_name")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = { quantityText = it.filter { ch -> ch.isDigit() }.take(7) },
                        label = { Text(if (isBn) "সংখ্যা" else "Count") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_batch_quantity")
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it.take(20) },
                        label = { Text(if (isBn) "একক" else "Unit") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_batch_unit")
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(200) },
                    label = { Text(if (isBn) "নোট (ঐচ্ছিক)" else "Care Notes (Optional)") },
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
                    val cleanName = name.trim()
                    val qty = quantityText.toLongOrNull() ?: 0L
                    val cleanUnit = unit.trim()
                    when {
                        cleanName.length < 2 -> errorText = if (isBn) "কমপক্ষে ২ অক্ষরের নাম লিখুন" else "Enter at least 2 characters for name"
                        qty !in 1L..1_000_000L -> errorText = if (isBn) "সংখ্যা ১ থেকে ১০,০০,০০০ এর মধ্যে দিন" else "Enter count between 1 and 1,000,000"
                        cleanUnit.isEmpty() -> errorText = if (isBn) "একক লিখুন" else "Unit is required"
                        else -> {
                            errorText = null
                            onConfirm(cleanName, category, qty, cleanUnit, BatchHealthStatus.HEALTHY, notes.trim())
                        }
                    }
                },
                modifier = Modifier.testTag("save_batch_button")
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
