package com.example.walk_a_living.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.walk_a_living.config.AppConfig
import com.example.walk_a_living.data.HelpType
import com.example.walk_a_living.data.ServiceItem
import com.example.walk_a_living.data.ServicesRepository
import com.example.walk_a_living.data.Voucher
import com.example.walk_a_living.data.WindowsRepository
import com.example.walk_a_living.ui.components.ConsentDialog
import com.example.walk_a_living.ui.screens.PrivacyScreen
import com.example.walk_a_living.ui.screens.StepsScreen
import kotlinx.coroutines.flow.collectLatest
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CustomerMainScreen(
    viewModel: WalkViewModel = viewModel()
) {
    val appState by viewModel.appState.collectAsState()
    val showConsentDialog by viewModel.showConsentDialog.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val navItems = listOf(
        CustomerNavItem("Steps", "👟"),
        CustomerNavItem("Services", "🎟️"),
        CustomerNavItem("Donate", "💖"),
        CustomerNavItem("Get Help", "ℹ️"),
        CustomerNavItem("Privacy", "🔒")
    )

    LaunchedEffect(Unit) {
        viewModel.toastFlow.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (showConsentDialog) {
        ConsentDialog(
            currentConsent = appState.consent,
            onDismiss = { viewModel.closeConsentDialog() },
            onSave = { adult, steps, mood ->
                viewModel.saveConsent(adult, steps, mood)
            },
            onWithdraw = { viewModel.withdrawConsent() }
        )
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
                            text = "Walk a living",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 22.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Lekgalong Application Assistance",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(MaterialTheme.colorScheme.onBackground)
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${String.format(Locale.US, "%,d", appState.balance)} pts",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.background
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        OutlinedButton(
                            onClick = { viewModel.openConsentDialog() },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Privacy", style = MaterialTheme.typography.labelMedium)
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
                0 -> StepsScreen(appState = appState, viewModel = viewModel)
                1 -> CustomerServicesScreen(appState = appState, viewModel = viewModel)
                2 -> CustomerDonationScreen(appState = appState, viewModel = viewModel)
                3 -> CustomerRequestHelpScreen(viewModel = viewModel)
                4 -> CustomerPrivacyAndWindowsScreen(appState = appState, viewModel = viewModel)
                else -> StepsScreen(appState = appState, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun CustomerServicesScreen(
    appState: com.example.walk_a_living.data.AppState,
    viewModel: WalkViewModel
) {
    val context = LocalContext.current
    val services = remember { ServicesRepository.loadServices(context) }
    var selectedService by remember { mutableStateOf<ServiceItem?>(null) }
    var selectedQuantity by remember { mutableIntStateOf(1) }
    var createdVoucher by remember { mutableStateOf<Voucher?>(null) }

    if (createdVoucher != null) {
        VoucherDisplayDialog(
            voucher = createdVoucher!!,
            onDismiss = { createdVoucher = null }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Services & Vouchers",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(4.dp))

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
                    text = "ℹ️ Application help and advice is ALWAYS FREE and is never redeemed with points.",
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
                    text = "Redeem Points for Internet Services",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(12.dp))

                services.forEach { service ->
                    val isSelected = selectedService?.code == service.code
                    val totalCost = service.pointsPerUnit * (if (isSelected) selectedQuantity else 1)
                    val canAfford = appState.balance >= totalCost

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clickable {
                                selectedService = service
                                selectedQuantity = 1
                            }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = service.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${service.pointsPerUnit} points per ${service.unit} • Max ${service.dailyLimitPerPerson} per day",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Button(
                                    onClick = {
                                        selectedService = service
                                        val v = viewModel.redeemServiceItemVoucher(service, selectedQuantity)
                                        if (v != null) {
                                            createdVoucher = v
                                        }
                                    },
                                    enabled = canAfford,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Redeem", style = MaterialTheme.typography.labelSmall)
                                }
                            }

                            if (isSelected) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Quantity (${service.unit}s):",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedButton(
                                            onClick = { if (selectedQuantity > 1) selectedQuantity-- },
                                            enabled = selectedQuantity > 1,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("-")
                                        }
                                        Text(
                                            text = "$selectedQuantity",
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        )
                                        OutlinedButton(
                                            onClick = { if (selectedQuantity < service.dailyLimitPerPerson) selectedQuantity++ },
                                            enabled = selectedQuantity < service.dailyLimitPerPerson,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("+")
                                        }
                                    }
                                }
                                Text(
                                    text = "Total: $totalCost points",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (appState.vouchers.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "🎟️ Voucher History (${appState.vouchers.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val dateFormat = remember { SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()) }

                    appState.vouchers.forEach { v ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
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
                                        text = v.serviceName,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Code: ${v.code}",
                                        fontFamily = FontFamily.Monospace,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Issued: ${dateFormat.format(Date(v.issueDate))} • Expires: ${dateFormat.format(Date(v.expiryDate))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
private fun VoucherDisplayDialog(
    voucher: Voucher,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "🎉 Voucher Generated!",
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = voucher.serviceName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = voucher.code,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Voucher Code", voucher.code)
                        clipboard.setPrimaryClip(clip)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("📋 Copy Code to Clipboard")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Redeemable while resources last. Points have no cash value.",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@Composable
private fun CustomerDonationScreen(
    appState: com.example.walk_a_living.data.AppState,
    viewModel: WalkViewModel
) {
    val context = LocalContext.current
    var activeDonationCode by remember { mutableStateOf<Pair<Int, String>?>(null) }

    val myPointsDonated = appState.give
    val myStepsDonated = myPointsDonated * 100
    val pagesFunded = myStepsDonated / 400

    if (activeDonationCode != null) {
        val (pts, code) = activeDonationCode!!
        val steps = pts * 100

        AlertDialog(
            onDismissRequest = { activeDonationCode = null },
            title = {
                Text(
                    text = "💖 Donation Code Generated!",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Donating $pts points (${String.format(Locale.US, "%,d", steps)} steps)",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = code,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            val msg = "Hello Lekgalong Help Desk,\nI am donating $pts points (${String.format(Locale.US, "%,d", steps)} steps) to the Community Printing Pot!\nDonation Code: $code\nThank you!"
                            val encodedMsg = URLEncoder.encode(msg, "UTF-8")
                            val whatsappUrl = "https://wa.me/${AppConfig.HELPER_WHATSAPP_NUMBER}?text=$encodedMsg"
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(whatsappUrl))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("💬 Send to helper via WhatsApp")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Donation Code", code)
                            clipboard.setPrimaryClip(clip)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📋 Copy Code")
                    }
                }
            },
            confirmButton = {
                Button(onClick = { activeDonationCode = null }) {
                    Text("Done")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Community Printing Pot",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Your steps can help pay for printing and internet for people who cannot afford it.",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "⭐ My contribution",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "$myPointsDonated pts",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("My Points Donated", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Column {
                        Text(
                            text = String.format(Locale.US, "%,d", myStepsDonated),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("My Steps Donated", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Column {
                        Text(
                            text = "$pagesFunded pgs",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text("Pages Funded (400 steps/pg)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                Text(
                    text = "Donate Points",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Your Balance: ${appState.balance} points. Donating 25, 50, or 100 points generates a donation code to send to the helper.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(25, 50, 100).forEach { amount ->
                        val canAfford = appState.balance >= amount
                        Button(
                            onClick = {
                                val result = viewModel.givePoints(amount)
                                if (result != null) {
                                    activeDonationCode = Pair(amount, result.second)
                                }
                            },
                            enabled = canAfford,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Give $amount pts", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerRequestHelpScreen(viewModel: WalkViewModel) {
    val context = LocalContext.current
    var firstName by remember { mutableStateOf("") }
    var selectedHelpType by remember { mutableStateOf(HelpType.STUDY_APPLICATION) }
    var targetInstitution by remember { mutableStateOf("") }
    var deadlineDate by remember { mutableStateOf("") }
    var preferredContact by remember { mutableStateOf("") }
    var guardianContact by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Get Help",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Application assistance at Lekgalong Help Desk is ALWAYS 100% free and never requires points. Fill out this form to send a prefilled request to the helper.",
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
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text("First Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text("What help is needed *", style = MaterialTheme.typography.labelSmall)
                Spacer(modifier = Modifier.height(4.dp))
                HelpType.entries.forEach { type ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedHelpType = type }
                            .padding(vertical = 4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (selectedHelpType == type) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(
                                text = if (selectedHelpType == type) "✓" else " ",
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(type.label, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = targetInstitution,
                    onValueChange = { targetInstitution = it },
                    label = { Text("Institution or Employer") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = deadlineDate,
                    onValueChange = { deadlineDate = it },
                    label = { Text("Application Deadline Date (e.g. 2026-06-30)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = preferredContact,
                    onValueChange = { preferredContact = it },
                    label = { Text("Preferred Contact Phone") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = guardianContact,
                    onValueChange = { guardianContact = it },
                    label = { Text("Optional Guardian Contact (for under-18s)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        // Save local copy
                        val deadlineMillis = try {
                            if (deadlineDate.isNotBlank()) {
                                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(deadlineDate.trim())?.time
                                    ?: (System.currentTimeMillis() + 7 * 86400000L)
                            } else {
                                System.currentTimeMillis() + 7 * 86400000L
                            }
                        } catch (_: Exception) {
                            System.currentTimeMillis() + 7 * 86400000L
                        }
                        viewModel.addHelpRequest(
                            firstName = firstName,
                            phone = preferredContact,
                            guardianPhone = guardianContact,
                            helpNeeded = selectedHelpType,
                            institutionOrEmployer = targetInstitution,
                            deadline = deadlineMillis,
                            slotTimestamp = null,
                            consentNoted = true
                        )

                        // Open prefilled WhatsApp message to helper
                        val message = "Hello Lekgalong Help Desk,\nMy name is ${firstName.trim()}.\nHelp needed: ${selectedHelpType.label}\nInstitution/Employer: ${targetInstitution.trim()}\nDeadline: ${deadlineDate.trim()}\nPreferred contact: ${preferredContact.trim()}${if (guardianContact.isNotBlank()) "\nGuardian contact: ${guardianContact.trim()}" else ""}\n\nThank you!"
                        val encodedMsg = URLEncoder.encode(message, "UTF-8")
                        val whatsappUrl = "https://wa.me/${AppConfig.HELPER_WHATSAPP_NUMBER}?text=$encodedMsg"
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(whatsappUrl))
                        context.startActivity(intent)
                    },
                    enabled = firstName.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("💬 Send Request via WhatsApp")
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "🔒 Privacy Note: Saved only locally. Zero identity documents or ID numbers stored.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CustomerPrivacyAndWindowsScreen(
    appState: com.example.walk_a_living.data.AppState,
    viewModel: WalkViewModel
) {
    val context = LocalContext.current
    val windows = remember { WindowsRepository.loadApplicationWindows(context) }
    val dateFormat = remember { SimpleDateFormat("d MMM yyyy", Locale.getDefault()) }

    val nowMillis = System.currentTimeMillis()
    val upcomingWindow = windows
        .filter { it.closingDate >= nowMillis }
        .minByOrNull { it.closingDate }

    val daysUntilNext = if (upcomingWindow != null) {
        val diff = upcomingWindow.closingDate - nowMillis
        Math.max(0, Math.ceil(diff / (1000.0 * 60 * 60 * 24)).toInt())
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Application Windows (Read-Only)",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Upcoming national intake dates, bursary deadlines, and learnership closings.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        // COUNTDOWN BANNER TO NEXT WINDOW
        if (upcomingWindow != null && daysUntilNext != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "⏰ Next Window Countdown",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${upcomingWindow.title} closes in $daysUntilNext days!",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        windows.forEach { win ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = win.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${win.type.label} • ${win.institutionOrEmployer}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Closing: ${dateFormat.format(Date(win.closingDate))}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.error
                    )
                    if (win.description.isNotBlank()) {
                        Text(
                            text = win.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        PrivacyScreen(appState = appState, viewModel = viewModel)
    }
}

private data class CustomerNavItem(
    val label: String,
    val iconText: String
)
