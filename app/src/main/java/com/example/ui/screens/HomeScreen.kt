package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.FarmBatch
import com.example.data.model.FarmCategory
import com.example.data.model.FarmMetricsSummary
import com.example.data.model.UserProfile
import com.example.ui.components.formatMyr
import com.example.ui.components.formatNumberClean
import com.example.ui.i18n.FarmStrings
import com.example.ui.theme.DaveAquaBlue
import com.example.ui.theme.DaveAquaSoft
import com.example.ui.theme.DaveCreamBg
import com.example.ui.theme.DaveGoldAccent
import com.example.ui.theme.DaveGreenDark
import com.example.ui.theme.DaveGreenPrimary
import com.example.ui.theme.DaveLimeCard
import com.example.ui.theme.DaveLimeSoft
import com.example.ui.theme.DaveOliveBanner
import com.example.ui.theme.DaveOutline
import com.example.ui.theme.DavePoultryAmber
import com.example.ui.theme.DavePoultrySoft
import com.example.ui.theme.DaveSageGreen
import com.example.ui.theme.DaveSkySoft
import com.example.ui.theme.DaveSkyTop
import com.example.ui.theme.DaveTerracotta
import com.example.ui.theme.PlayfairDisplayFontFamily

@Composable
fun HomeScreen(
    language: AppLanguage,
    profile: UserProfile?,
    batches: List<FarmBatch>,
    metrics: FarmMetricsSummary,
    hasAnyRecords: Boolean,
    isMutating: Boolean,
    onOpenDivision: (FarmCategory) -> Unit,
    onOpenAddBatch: () -> Unit,
    onOpenLogYield: () -> Unit,
    onOpenAddLedger: () -> Unit,
    onOpenLedgerTab: () -> Unit,
    onOpenYieldTab: () -> Unit,
    onOpenHelp: () -> Unit,
    onSeedStarterData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DaveSkyTop, DaveSkySoft, DaveCreamBg, DaveCreamBg)
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Dairy Farming Hero Banner matching reference layout
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .testTag("home_hero_banner")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_dave_dairy_banner_1796117857644),
                            contentDescription = "Dairy Farming with DAVE",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.88f),
                                            Color.White.copy(alpha = 0.58f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.fillMaxWidth(0.68f)) {
                                Text(
                                    text = FarmStrings.heroTitle(language),
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp,
                                    lineHeight = 28.sp,
                                    color = DaveGreenDark
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = FarmStrings.heroTagline(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DaveGreenPrimary
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = DaveOliveBanner,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(24.dp))
                                    .clickable(onClick = onOpenHelp)
                                    .testTag("hero_learn_more_button")
                            ) {
                                Text(
                                    text = FarmStrings.learnMore(language),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Five-item Division & Quick Action Tiles
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickDivisionTile(
                        label = FarmStrings.categoryLabel(FarmCategory.DAIRY, language),
                        icon = Icons.Default.Agriculture,
                        iconTint = DaveGreenPrimary,
                        iconBg = DaveLimeSoft,
                        onClick = { onOpenDivision(FarmCategory.DAIRY) },
                        testTag = "tile_dairy",
                        modifier = Modifier.weight(1f)
                    )
                    QuickDivisionTile(
                        label = FarmStrings.categoryLabel(FarmCategory.AQUACULTURE, language),
                        icon = Icons.Default.Phishing,
                        iconTint = DaveAquaBlue,
                        iconBg = DaveAquaSoft,
                        onClick = { onOpenDivision(FarmCategory.AQUACULTURE) },
                        testTag = "tile_aquaculture",
                        modifier = Modifier.weight(1f)
                    )
                    QuickDivisionTile(
                        label = FarmStrings.categoryLabel(FarmCategory.POULTRY, language),
                        icon = Icons.Default.Egg,
                        iconTint = DavePoultryAmber,
                        iconBg = DavePoultrySoft,
                        onClick = { onOpenDivision(FarmCategory.POULTRY) },
                        testTag = "tile_poultry",
                        modifier = Modifier.weight(1f)
                    )
                    QuickDivisionTile(
                        label = FarmStrings.logYield(language),
                        icon = Icons.Default.WaterDrop,
                        iconTint = DaveSageGreen,
                        iconBg = DaveLimeSoft,
                        onClick = onOpenLogYield,
                        testTag = "tile_log_yield",
                        modifier = Modifier.weight(1f)
                    )
                    QuickDivisionTile(
                        label = FarmStrings.recordSale(language),
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        iconTint = DaveTerracotta,
                        iconBg = Color(0xFFFDECE6),
                        onClick = onOpenAddLedger,
                        testTag = "tile_add_ledger",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. Deep Olive Balance & Active Batches Capsule Bar
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DaveGreenPrimary,
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DaveGoldAccent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalanceWallet,
                                    contentDescription = FarmStrings.netFarmBalance(language),
                                    tint = DaveGoldAccent
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = FarmStrings.netFarmBalance(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = formatMyr(metrics.netBalanceMYR),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(36.dp)
                                .background(Color.White.copy(alpha = 0.28f))
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Text(
                                text = FarmStrings.activeBatchesLabel(language),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "${metrics.activeBatchCount}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = DaveGoldAccent
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = DaveTerracotta,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(22.dp))
                                .clickable(onClick = onOpenLedgerTab)
                                .testTag("home_open_ledger_pill")
                        ) {
                            Text(
                                text = if (isBn) "খাতা দেখুন" else "Ledger",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            // 4. Farm Bulletin / Ticker Strip
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DaveOliveBanner,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenYieldTab)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Campaign,
                            contentDescription = null,
                            tint = DaveGoldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isBn) {
                                "${profile?.farmName ?: "DAVE ফার্ম"} • দুধ ${formatNumberClean(metrics.dairyYieldTotal)}L • মাছ ${formatNumberClean(metrics.aquaYieldTotal)}kg • ডিম ${formatNumberClean(metrics.poultryYieldTotal)}"
                            } else {
                                "${profile?.farmName ?: "DAVE Farm"} • Milk ${formatNumberClean(metrics.dairyYieldTotal)}L • Fish ${formatNumberClean(metrics.aquaYieldTotal)}kg • Eggs ${formatNumberClean(metrics.poultryYieldTotal)}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }
            }

            // Optional First-Launch Starter Farm Setup Card (only when completely empty)
            if (!hasAnyRecords && batches.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = DaveLimeCard),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, DaveOutline, RoundedCornerShape(18.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Grass,
                                    contentDescription = null,
                                    tint = DaveGreenPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isBn) "নতুন খামার শুরু করুন" else "Quick-Start Your Farm Workspace",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DaveGreenDark
                                )
                            }
                            Text(
                                text = if (isBn) {
                                    "নিজের ব্যাচ যোগ করুন অথবা নমুনা ডেইরি, মৎস্য ও পোল্ট্রি রেকর্ড দিয়ে শুরু করুন।"
                                } else {
                                    "Add your own herds & ponds, or load starter Dairy, Tilapia & Poultry records to explore."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onSeedStarterData,
                                enabled = !isMutating,
                                colors = ButtonDefaults.buttonColors(containerColor = DaveGreenPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("seed_starter_button")
                            ) {
                                Text(
                                    text = if (isBn) "নমুনা খামার রেকর্ড যোগ করুন" else "Load Starter Farm Records"
                                )
                            }
                        }
                    }
                }
            }

            // 5. Sustainable Farming Community Banner
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_dave_community_banner_1796117858104),
                            contentDescription = "Grow Together Sustainable Farming",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.88f),
                                            Color.White.copy(alpha = 0.48f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .fillMaxWidth(0.65f)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = FarmStrings.communityBannerTitle(language),
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                color = DaveGreenDark
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = FarmStrings.communityBannerSubtitle(language),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = DaveGreenPrimary
                            )
                        }
                    }
                }
            }

            // 6. Four Quick Tools Grid matching bottom section of Home
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BottomToolCard(
                        label = FarmStrings.addBatch(language),
                        icon = Icons.Default.AddCircleOutline,
                        iconTint = DaveGreenPrimary,
                        iconBg = DaveLimeSoft,
                        onClick = onOpenAddBatch,
                        testTag = "tool_add_batch",
                        modifier = Modifier.weight(1f)
                    )
                    BottomToolCard(
                        label = FarmStrings.logYield(language),
                        icon = Icons.Default.PostAdd,
                        iconTint = DavePoultryAmber,
                        iconBg = DavePoultrySoft,
                        onClick = onOpenLogYield,
                        testTag = "tool_log_yield",
                        modifier = Modifier.weight(1f)
                    )
                    BottomToolCard(
                        label = FarmStrings.recordSale(language),
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        iconTint = DaveTerracotta,
                        iconBg = Color(0xFFFDECE6),
                        onClick = onOpenAddLedger,
                        testTag = "tool_add_ledger",
                        modifier = Modifier.weight(1f)
                    )
                    BottomToolCard(
                        label = FarmStrings.helpCentre(language),
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        iconTint = DaveAquaBlue,
                        iconBg = DaveAquaSoft,
                        onClick = onOpenHelp,
                        testTag = "tool_help_centre",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun QuickDivisionTile(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DaveLimeCard,
        shadowElevation = 1.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .border(1.dp, DaveOutline.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BottomToolCard(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .border(1.dp, DaveOutline.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
