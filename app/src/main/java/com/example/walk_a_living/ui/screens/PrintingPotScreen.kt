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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.walk_a_living.data.AppState
import com.example.walk_a_living.ui.WalkViewModel
import com.example.walk_a_living.ui.theme.LocalExtraColors
import java.util.Locale

@Composable
fun PrintingPotScreen(
    appState: AppState,
    viewModel: WalkViewModel,
    modifier: Modifier = Modifier
) {
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showMarkPrintedDialog by remember { mutableStateOf(false) }

    // Math calculations
    val stepsPerPage = Math.max(100, appState.stepsPerPrintedPage)
    val pointsPerPage = Math.max(1, stepsPerPage / 100)

    val budgetCapRand = appState.budgetCapRand
    val costPerPageRand = appState.costPerPageRand
    val maxPagesCap = if (costPerPageRand > 0f) (budgetCapRand / costPerPageRand).toInt() else 1000

    val totalPotPoints = appState.give
    val totalStepsDonated = totalPotPoints * 100

    val rawPagesFunded = totalPotPoints / pointsPerPage
    // Mandatory Capping: Pot NEVER funds more pages than the cap!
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
                    text = "Printing Pot",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Step-backed free printing for application forms.",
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

        // Donate Points Section
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Donate Steps & Points",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Your Balance: ${appState.balance} points. Donating 25, 50, or 100 points reduces your balance and sponsors free application printing for the community.",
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

        // Pot Rules & Rate Information
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Pot Rules & Active Rate",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "• Current Rate: $stepsPerPage steps = 1 printed page ($pointsPerPage pts / page).\n• Budget Cap: R${String.format(Locale.US, "%.2f", budgetCapRand)} (Max $maxPagesCap pages @ R${String.format(Locale.US, "%.2f", costPerPageRand)} per page).\n• The Printing Pot will NEVER fund more pages than the maximum budget cap.",
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 22.sp),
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
