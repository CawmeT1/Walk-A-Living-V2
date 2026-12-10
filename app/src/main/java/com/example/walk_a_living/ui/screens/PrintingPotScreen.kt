package com.example.walk_a_living.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.walk_a_living.data.AppState
import com.example.walk_a_living.data.ServicesRepository
import com.example.walk_a_living.ui.WalkViewModel
import com.example.walk_a_living.ui.theme.LocalExtraColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PrintingPotScreen(
    appState: AppState,
    viewModel: WalkViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val services = remember { ServicesRepository.loadServices(context) }

    var showSettingsDialog by remember { mutableStateOf(false) }
    var showMarkPrintedDialog by remember { mutableStateOf(false) }
    var inputVerifyCode by remember { mutableStateOf("") }

    // Math calculations
    val stepsPerPage = Math.max(100, appState.stepsPerPrintedPage)
    val pointsPerPage = Math.max(1, stepsPerPage / 100)

    val budgetCapRand = appState.budgetCapRand
    val costPerPageRand = appState.costPerPageRand
    val maxPagesCap = if (costPerPageRand > 0f) (budgetCapRand / costPerPageRand).toInt() else 1000

    val totalPotPoints = appState.give
    val totalStepsDonated = totalPotPoints * 100

    val rawPagesFunded = totalPotPoints / pointsPerPage
    val pagesFunded = Math.min(rawPagesFunded, maxPagesCap)
    val totalPrinted = appState.totalPagesPrinted
    val availablePages = Math.max(0, pagesFunded - totalPrinted)

    val pctFunded = (pagesFunded.toFloat() / maxPagesCap.toFloat()).coerceIn(0f, 1f)

    if (showSettingsDialog) {
        PotSettingsDialog(
            currentStepsPerPage = stepsPerPage,
            currentCapRand = budgetCapRand,
            currentCostPerPageRand = costPerPageRand,
            onDismiss = { showSettingsDialog = false },
            onSave = { sPerPage, capRand, cPerPage ->
                viewModel.updatePotSettings(sPerPage, capRand, cPerPage)
                showSettingsDialog = false
            }
        )
    }

    if (showMarkPrintedDialog) {
        MarkPagesPrintedDialog(
            availablePages = availablePages,
            appState = appState,
            onDismiss = { showMarkPrintedDialog = false },
            onConfirm = { reqId, pages ->
                viewModel.markPagesPrintedForRequest(reqId, pages)
                showMarkPrintedDialog = false
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Printing Pot & Services",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Lekgalong Internet & Printing Service",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedButton(
                onClick = { showSettingsDialog = true },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("⚙️ Settings", style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Community Counter Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "🌐 Community Counter & Pot Status",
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
                            text = String.format(Locale.US, "%,d", totalStepsDonated),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("Steps Donated", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Column {
                        Text(
                            text = "$totalPotPoints",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("Points Donated", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Column {
                        Text(
                            text = "$pagesFunded / $maxPagesCap",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text("Pages Funded", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Column {
                        Text(
                            text = "$totalPrinted",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text("Pages Printed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Funding Progress against Budget Cap (Max $maxPagesCap pages):",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(6.dp))

                LinearProgressIndicator(
                    progress = { pctFunded },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = LocalExtraColors.current.line
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Available Funded Pages to Print: $availablePages pages" + if (rawPagesFunded >= maxPagesCap) " (Budget Cap Reached!)" else "",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = if (availablePages > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = { showMarkPrintedDialog = true },
                    enabled = availablePages > 0,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("🖨️ Mark Pages Printed (Deduct from Pot)")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Code Verification Input (Trial Mode)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "🔑 Prototype Code Verification (SHA-256 Checksum)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Verify & redeem voucher or donation codes (Base32 SHA-256 checksum with 7-day expiry & duplicate protection).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = inputVerifyCode,
                        onValueChange = { inputVerifyCode = it },
                        placeholder = { Text("e.g. PR05 312K 7QD9 XA2") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (inputVerifyCode.isNotBlank()) {
                                viewModel.verifyAndRedeemCode(inputVerifyCode)
                                inputVerifyCode = ""
                            }
                        },
                        enabled = inputVerifyCode.isNotBlank(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Verify Code")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Donate Points Section
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Donate Steps & Points to Community Pot",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Your Balance: ${appState.balance} points. Donating 25, 50, or 100 points reduces your balance and sponsors free application printing for community members who cannot afford it.",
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
                        val pagesFundedByAmount = amount / pointsPerPage

                        Button(
                            onClick = { viewModel.givePoints(amount) },
                            enabled = canAfford,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Give $amount pts", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                Text("($pagesFundedByAmount pgs)", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Redeem Internet Services Section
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

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Redeem points earned from walking for Wi-Fi hours, printing, copying, scanning, or typing services.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                services.forEach { service ->
                    val canAfford = appState.balance >= service.pointsPerUnit
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = service.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${service.pointsPerUnit} points per ${service.unit} • Max ${service.dailyLimitPerPerson}/day",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Button(
                            onClick = { viewModel.redeemServiceItemVoucher(service, 1) },
                            enabled = canAfford,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(if (canAfford) "Redeem" else "Need ${service.pointsPerUnit} pts", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // My Redeemed Vouchers Card
        if (appState.vouchers.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "🎟️ My Redeemed Service Vouchers (${appState.vouchers.size})",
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
                                Column {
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
                                        text = "Issued: ${dateFormat.format(Date(v.createdAt))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (v.isRedeemed) Color(0xFF6B7280) else Color(0xFF059669)
                                ) {
                                    Text(
                                        text = if (v.isRedeemed) "Used" else "Active",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Prototype Security & Trial Disclaimer Card
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "🔒 Trusted Trial Security Notice",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Prototype-level cryptographic verification using a shared secret. Intended strictly for trusted local trial builds. Production deployment requires server-side validation.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 16.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun PotSettingsDialog(
    currentStepsPerPage: Int,
    currentCapRand: Float,
    currentCostPerPageRand: Float,
    onDismiss: () -> Unit,
    onSave: (stepsPerPage: Int, budgetCapRand: Float, costPerPageRand: Float) -> Unit
) {
    var stepsText by remember { mutableStateOf("$currentStepsPerPage") }
    var capText by remember { mutableStateOf(String.format(Locale.US, "%.2f", currentCapRand)) }
    var costText by remember { mutableStateOf(String.format(Locale.US, "%.2f", currentCostPerPageRand)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Printing Pot Settings", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = stepsText,
                    onValueChange = { stepsText = it },
                    label = { Text("Steps per printed page (default 400)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = capText,
                    onValueChange = { capText = it },
                    label = { Text("Budget Cap (Rands, e.g. 500)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = costText,
                    onValueChange = { costText = it },
                    label = { Text("Cost per page (Rands, e.g. 0.50)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val s = stepsText.toIntOrNull() ?: 400
                    val cap = capText.toFloatOrNull() ?: 500f
                    val cost = costText.toFloatOrNull() ?: 0.50f
                    onSave(s, cap, cost)
                }
            ) {
                Text("Save Settings")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun MarkPagesPrintedDialog(
    availablePages: Int,
    appState: AppState,
    onDismiss: () -> Unit,
    onConfirm: (selectedRequestId: String?, pageCount: Int) -> Unit
) {
    var pagesText by remember { mutableStateOf("1") }
    var selectedRequestId by remember { mutableStateOf<String?>(null) }
    var showRequestDropdown by remember { mutableStateOf(false) }

    val requests = appState.helpRequests
    val selectedRequest = requests.find { it.id == selectedRequestId }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mark Pages Printed", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Funded Pages Available in Pot: $availablePages pages",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = pagesText,
                    onValueChange = { pagesText = it },
                    label = { Text("Number of pages printed") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text("Link to Application Request (Optional):", style = MaterialTheme.typography.labelSmall)

                Spacer(modifier = Modifier.height(4.dp))

                Box {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showRequestDropdown = true }
                            .padding(12.dp)
                    ) {
                        Text(
                            text = selectedRequest?.let { "${it.firstName} (${it.helpNeeded.label})" } ?: "General / Unlinked Printing",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    DropdownMenu(
                        expanded = showRequestDropdown,
                        onDismissRequest = { showRequestDropdown = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("General / Unlinked Printing") },
                            onClick = {
                                selectedRequestId = null
                                showRequestDropdown = false
                            }
                        )
                        requests.forEach { req ->
                            DropdownMenuItem(
                                text = { Text("${req.firstName} (${req.helpNeeded.label})") },
                                onClick = {
                                    selectedRequestId = req.id
                                    showRequestDropdown = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val count = pagesText.toIntOrNull() ?: 1
                    onConfirm(selectedRequestId, count)
                },
                enabled = (pagesText.toIntOrNull() ?: 0) in 1..availablePages
            ) {
                Text("Deduct & Mark Printed")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
