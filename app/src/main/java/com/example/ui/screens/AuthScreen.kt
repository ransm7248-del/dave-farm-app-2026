package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.auth.GoogleSignInButton
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.i18n.FarmStrings
import com.example.ui.theme.DaveCreamBg
import com.example.ui.theme.DaveGoldAccent
import com.example.ui.theme.DaveGreenDark
import com.example.ui.theme.DaveGreenPrimary
import com.example.ui.theme.DaveLimeCard
import com.example.ui.theme.DaveLimeSoft
import com.example.ui.theme.DaveTerracottaSoft
import com.example.ui.theme.PlayfairDisplayFontFamily

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var language by remember { mutableStateOf(AppLanguage.EN) }
    var authErrorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DaveGreenDark, DaveGreenPrimary, DaveCreamBg)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = DaveCreamBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_dave_dairy_banner_1796117857644),
                            contentDescription = "DAVE Farm Dairy Banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            DaveGreenDark.copy(alpha = 0.55f),
                                            Color.Transparent,
                                            DaveGreenDark.copy(alpha = 0.65f)
                                        )
                                    )
                                )
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DaveGreenDark.copy(alpha = 0.85f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Eco,
                                    contentDescription = null,
                                    tint = DaveGoldAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "DAVE FARM",
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = DaveGoldAccent,
                                    letterSpacing = 1.sp
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    language = if (language == AppLanguage.EN) AppLanguage.BN else AppLanguage.EN
                                }
                                .testTag("auth_language_toggle")
                        ) {
                            Text(
                                text = if (language == AppLanguage.EN) "English / বাংলা" else "বাংলা / English",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = DaveGreenDark,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = FarmStrings.authHeadline(language),
                            style = MaterialTheme.typography.headlineMedium,
                            color = DaveGreenDark
                        )
                        Text(
                            text = FarmStrings.authSubtitle(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        AuthFeatureRow(
                            icon = Icons.Default.Agriculture,
                            title = if (language == AppLanguage.BN) {
                                "ব্যাচ ও পশুপাখি ব্যবস্থাপনা"
                            } else {
                                "Dairy, Aquaculture & Poultry Batches"
                            },
                            subtitle = if (language == AppLanguage.BN) {
                                "গরু, মাছের পুকুর ও মুরগির শেডের স্বাস্থ্য পর্যবেক্ষণ"
                            } else {
                                "Track stock counts, shed status & care notes"
                            }
                        )
                        AuthFeatureRow(
                            icon = Icons.Default.WaterDrop,
                            title = if (language == AppLanguage.BN) {
                                "দৈনিক উৎপাদন রেকর্ড"
                            } else {
                                "Daily Yield & Harvest Logging"
                            },
                            subtitle = if (language == AppLanguage.BN) {
                                "প্রতিদিনের দুধ (লিটার), মাছ (কেজি) ও ডিমের হিসাব"
                            } else {
                                "Log fresh milk, fish harvest & egg trays"
                            }
                        )
                        AuthFeatureRow(
                            icon = Icons.Default.AccountBalanceWallet,
                            title = if (language == AppLanguage.BN) {
                                "MYR খামার আয়-ব্যয় খাতা"
                            } else {
                                "MYR Sales & Expense Ledger"
                            },
                            subtitle = if (language == AppLanguage.BN) {
                                "বিক্রি ও খরচের নিট লাভ রিয়েল-টাইমে সংরক্ষণ"
                            } else {
                                "Cloud-backed farm accounting in Malaysian Ringgit"
                            }
                        )

                        if (authErrorMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DaveTerracottaSoft
                            ) {
                                Text(
                                    text = authErrorMessage!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        GoogleSignInButton(
                            buttonText = FarmStrings.signInWithGoogle(language),
                            onAuthSuccess = {
                                authErrorMessage = null
                                onAuthSuccess()
                            },
                            onAuthError = { msg -> authErrorMessage = msg }
                        )

                        Text(
                            text = if (language == AppLanguage.BN) {
                                "আপনার খামারের তথ্য Google অ্যাকাউন্টের সাথে নিরাপদ ক্লাউডে সংরক্ষিত থাকবে।"
                            } else {
                                "Your farm batches, yields, and ledger sync securely with your Google account."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthFeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DaveLimeCard
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DaveLimeSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = DaveGreenPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
