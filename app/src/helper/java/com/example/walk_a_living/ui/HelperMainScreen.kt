package com.example.walk_a_living.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.walk_a_living.data.ServiceItem
import com.example.walk_a_living.data.ServicesRepository
import com.example.walk_a_living.ui.screens.HelpDeskScreen
import com.example.walk_a_living.ui.screens.PrintingPotScreen
import com.example.walk_a_living.ui.screens.PrivacyScreen
import com.example.walk_a_living.ui.screens.SummaryScreen
import com.example.walk_a_living.ui.security.PinManager
import com.example.walk_a_living.utils.CodeGenerator
import com.example.walk_a_living.utils.CodeVerificationResult
import kotlinx.coroutines.flow.collectLatest
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

@Composable
fun HelperMainScreen(
    onLockRequested: () -> Unit,
    viewModel: WalkViewModel = viewModel()
) {
    val appState by viewModel.appState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val navItems = listOf(
        HelperNavItem("Help Desk", "📋"),
        HelperNavItem("Calendar", "📅"),
        HelperNavItem("Vouchers", "🔑"),
        HelperNavItem("Pot", "🖨️"),
        HelperNavItem("Settings & Summary", "⚙️")
    )

    LaunchedEffect(Unit) {
        viewModel.toastFlow.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "Walk a living Helper",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 22.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Lekgalong Assistance & Service Manager",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = onLockRequested,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("🔒 Lock", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                navItems.forEachIndexed { index, item ->
                    val isSelected = selectedTabIndex == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTabIndex = index },
                        icon = {
                            Text(
                                text = item.iconText,
                                fontSize = 20.sp
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        }
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTabIndex) {
                0 -> HelpDeskScreen(appState = appState, viewModel = viewModel)
                1 -> HelperCalendarTabScreen(appState = appState, viewModel = viewModel)
                2 -> HelperVerifyVoucherScreen(appState = appState, viewModel = viewModel)
                3 -> PrintingPotScreen(appState = appState, viewModel = viewModel)
                4 -> HelperSettingsAndSummaryScreen(onLockRequested = onLockRequested, appState = appState, viewModel = viewModel)
                else -> HelpDeskScreen(appState = appState, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun HelperCalendarTabScreen(
    appState: com.example.walk_a_living.data.AppState,
    viewModel: WalkViewModel
) {
    Column(modifier = Modifier.fillMaxSize()) {
        HelpDeskScreen(appState = appState, viewModel = viewModel)
    }
}

@Composable
private fun HelperVerifyVoucherScreen(
    appState: com.example.walk_a_living.data.AppState,
    viewModel: WalkViewModel
) {
    var inputCode by remember { mutableStateOf("") }
    var decodedResult by remember { mutableStateOf<CodeVerificationResult?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Vouchers & Verification",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Type or paste a customer code. Checks SHA-256 Base32 checksum, 7-day expiry, and duplicate use.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                OutlinedTextField(
                    value = inputCode,
                    onValueChange = {
                        inputCode = it
                        decodedResult = null
                    },
                    label = { Text("Customer Code (e.g. PR05 312K 7QD9 XA2)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (inputCode.isNotBlank()) {
                            decodedResult = CodeGenerator.verifyAndDecodeCode(inputCode, appState.usedCodes)
                        }
                    },
                    enabled = inputCode.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("🔍 Check Code Checksum & Expiry")
                }
            }
        }

        if (decodedResult != null) {
            Spacer(modifier = Modifier.height(16.dp))

            when (val res = decodedResult!!) {
                is CodeVerificationResult.ValidVoucher -> {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF059669),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "✓ Valid Service Voucher Code",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Code: ${res.formattedCode}",
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Service Code: ${res.serviceCode} • Quantity: ${res.quantity} unit(s)",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        viewModel.fulfilVoucherCode(res.cleanCode, res.quantity, fromPot = false)
                                        inputCode = ""
                                        decodedResult = null
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("✓ Fulfil (Mark Used & Log Units)")
                                }

                                OutlinedButton(
                                    onClick = {
                                        viewModel.declineVoucherOutOfStock(res.cleanCode)
                                        inputCode = ""
                                        decodedResult = null
                                    },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD97706)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("✕ Decline (Out of Stock — Keeps Code Valid)")
                                }

                                Button(
                                    onClick = {
                                        viewModel.fulfilVoucherCode(res.cleanCode, res.quantity, fromPot = true)
                                        inputCode = ""
                                        decodedResult = null
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("🖨️ Fulfil from Community Pot")
                                }
                            }
                        }
                    }
                }

                is CodeVerificationResult.ValidDonation -> {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF059669),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "💖 Valid Donation Code",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Code: ${res.formattedCode}",
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Donation Value: ${res.points} points (${res.points * 100} steps)",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    viewModel.verifyAndRedeemCode(res.cleanCode)
                                    inputCode = ""
                                    decodedResult = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("✓ Redeem Donation into Community Pot")
                            }
                        }
                    }
                }

                is CodeVerificationResult.AlreadyUsed -> {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "✕ Code Already Used & Rejected!",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "This code (${res.cleanCode}) has already been fulfilled and cannot be redeemed a second time.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                is CodeVerificationResult.Expired -> {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "✕ Code Expired!",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "This code (${res.cleanCode}) has passed its 7-day validity limit.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                is CodeVerificationResult.InvalidChecksum -> {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "✕ Invalid Checksum (Tampered Code)!",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "SHA-256 Base32 checksum verification failed. Code string was modified or forged.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                is CodeVerificationResult.InvalidFormat -> {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "✕ Invalid Code Format!",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "Expected code in format PR05 312K 7QD9 XA2.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HelperSettingsAndSummaryScreen(
    onLockRequested: () -> Unit,
    appState: com.example.walk_a_living.data.AppState,
    viewModel: WalkViewModel
) {
    val context = LocalContext.current
    val pinManager = remember { PinManager(context) }
    val services = remember { ServicesRepository.loadServices(context) }

    val budgetCapRand = appState.budgetCapRand
    val costPerPage = appState.costPerPageRand
    val randsSpent = appState.totalPagesPrinted * costPerPage
    val pctUsed = if (budgetCapRand > 0f) (randsSpent / budgetCapRand * 100f) else 0f
    val isWarning = pctUsed >= 80f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Settings & Budget Management",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF065F46),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(14.dp)
            ) {
                Text(
                    text = "ℹ️ ALWAYS FREE: Application help and advice is 100% free and is never redeemed with points.",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "📈 Monthly Budget & Usage Tracker",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Usage: R${String.format(Locale.US, "%.2f", randsSpent)} of R${String.format(Locale.US, "%.2f", budgetCapRand)} cap (${String.format(Locale.US, "%.1f%%", pctUsed)})",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isWarning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(6.dp))

                LinearProgressIndicator(
                    progress = { (pctUsed / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = if (isWarning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                if (isWarning) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFEF2F2),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "⚠️ WARNING: Monthly service budget usage is at ${String.format(Locale.US, "%.1f%%", pctUsed)} of cap!",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFDC2626),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "🛠️ Services List & Stock Control",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                services.forEach { service ->
                    var isStockActive by remember { mutableStateOf(service.active) }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = service.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Code: ${service.code} • ${service.pointsPerUnit} pts / ${service.unit} • Max ${service.dailyLimitPerPerson}/day",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isStockActive) "In Stock" else "Out of Stock",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isStockActive) Color(0xFF059669) else Color(0xFFDC2626),
                                    modifier = Modifier.padding(end = 6.dp)
                                )
                                Switch(
                                    checked = isStockActive,
                                    onCheckedChange = { isStockActive = it }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        try {
                            val jsonArr = JSONArray()
                            services.forEach { s ->
                                val obj = JSONObject()
                                obj.put("code", s.code)
                                obj.put("name", s.name)
                                obj.put("unit", s.unit)
                                obj.put("pointsPerUnit", s.pointsPerUnit)
                                obj.put("dailyLimitPerPerson", s.dailyLimitPerPerson)
                                obj.put("active", s.active)
                                jsonArr.put(obj)
                            }
                            val jsonText = jsonArr.toString(2)
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("services.json", jsonText)
                            clipboard.setPrimaryClip(clip)
                            viewModel.emitToast("✓ services.json exported & copied to clipboard!")
                        } catch (e: Exception) {
                            viewModel.emitToast("Error exporting services.json")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("📤 Export services.json for Customer App")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        SummaryScreen(appState = appState, viewModel = viewModel, scrollable = false)

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "🔒 Helper Protection & Security Settings",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "• PIN Protection: Hashed with SHA-256 + salt. Auto-locks after 2 minutes in background or 3 wrong attempts.\n• Screen Security: FLAG_SECURE active (screenshots blocked).\n• Data Encryption: EncryptedSharedPreferences active.",
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onLockRequested,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Lock Helper App")
                    }

                    Button(
                        onClick = {
                            pinManager.clearPin()
                            onLockRequested()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reset Helper PIN")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        PrivacyScreen(appState = appState, viewModel = viewModel, scrollable = false)
    }
}

private data class HelperNavItem(
    val label: String,
    val iconText: String
)
