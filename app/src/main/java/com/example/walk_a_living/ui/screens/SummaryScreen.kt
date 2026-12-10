package com.example.walk_a_living.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.walk_a_living.data.AppState
import com.example.walk_a_living.data.AttendanceStatus
import com.example.walk_a_living.data.RequestStatus
import com.example.walk_a_living.data.ServicesRepository
import com.example.walk_a_living.ui.WalkViewModel
import java.util.Locale

@Composable
fun SummaryScreen(
    appState: AppState,
    viewModel: WalkViewModel,
    modifier: Modifier = Modifier,
    scrollable: Boolean = true
) {
    val context = LocalContext.current
    val services = remember { ServicesRepository.loadServices(context) }

    val requests = appState.helpRequests
    val totalPeopleRegistered = requests.size
    val inPersonCount = requests.count { it.consentNoted }

    val attendedCount = requests.count { it.attendance == AttendanceStatus.ATTENDED }
    val noShowCount = requests.count { it.attendance == AttendanceStatus.NO_SHOW }
    val totalMarkedSlots = attendedCount + noShowCount
    val attendancePercentage = if (totalMarkedSlots > 0) (attendedCount.toFloat() / totalMarkedSlots.toFloat() * 100f) else 0f

    val submittedCount = requests.count { it.status == RequestStatus.SUBMITTED }
    val pagesPrinted = appState.totalPagesPrinted
    val pointsDonated = appState.give
    val totalStepsDonated = pointsDonated * 100

    val vouchers = appState.vouchers
    val vouchersFulfilledCount = vouchers.count { it.isRedeemed }
    val vouchersTotalCount = vouchers.size

    val budgetCapRand = appState.budgetCapRand
    val costPerPage = appState.costPerPageRand
    val totalRandsSpent = pagesPrinted * costPerPage
    val pctBudgetUsed = if (budgetCapRand > 0f) (totalRandsSpent / budgetCapRand * 100f) else 0f

    val serviceUsageBreakdown = remember(vouchers) {
        services.map { s ->
            val count = vouchers.filter { it.serviceCode == s.code && it.isRedeemed }.sumOf { it.quantity }
            val pts = count * s.pointsPerUnit
            Triple(s.name, count, pts)
        }
    }

    val plainTextSummary = remember(
        totalPeopleRegistered,
        inPersonCount,
        attendancePercentage,
        attendedCount,
        noShowCount,
        submittedCount,
        vouchersFulfilledCount,
        vouchersTotalCount,
        pagesPrinted,
        pointsDonated,
        totalStepsDonated,
        totalRandsSpent,
        budgetCapRand,
        pctBudgetUsed
    ) {
        """
        Walk-a-Living Community Pilot Summary
        Lekgalong Free Application & Service Overview

        • People Registered: $totalPeopleRegistered ($inPersonCount registered in person)
        • Slot Attendance Rate: ${String.format(Locale.US, "%.1f%%", attendancePercentage)} ($attendedCount attended, $noShowCount no-shows)
        • Requests at Submitted: $submittedCount
        • Vouchers Fulfilled: $vouchersFulfilledCount of $vouchersTotalCount
        • Pages Printed: $pagesPrinted
        • Community Pot Balance & Points Donated: $pointsDonated pts (${String.format(Locale.US, "%,d", totalStepsDonated)} steps)
        • Budget Usage: R${String.format(Locale.US, "%.2f", totalRandsSpent)} of R${String.format(Locale.US, "%.2f", budgetCapRand)} (${String.format(Locale.US, "%.1f%%", pctBudgetUsed)})

        Privacy Note: All metrics are aggregated locally on-device with zero personal details.
        """.trimIndent()
    }

    val columnModifier = if (scrollable) {
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    } else {
        modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    }

    Column(modifier = columnModifier) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pilot Summary",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Lekgalong Community Impact Overview",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = {
                    exportSummaryText(context, plainTextSummary)
                },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("📤 Export Summary", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Card 1: People Registered & Slots
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "👥 Registration & Attendance",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "$totalPeopleRegistered",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("People Registered", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Column {
                        Text(
                            text = String.format(Locale.US, "%.1f%%", attendancePercentage),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("Attendance Rate", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Column {
                        Text(
                            text = "$noShowCount",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.error
                        )
                        Text("No-shows", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Card 2: Submitted Requests & Vouchers
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "✅ Submitted",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$submittedCount",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Requests at Submitted",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🎟️ Vouchers Fulfilled",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$vouchersFulfilledCount / $vouchersTotalCount",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Vouchers Fulfilled",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Card 3: Printing Pot Balance & Steps Donated
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "🖨️ Community Pot Balance & Impact",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "$pointsDonated pts",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("Pot Balance", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Column {
                        Text(
                            text = String.format(Locale.US, "%,d", totalStepsDonated),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("Steps Donated", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Column {
                        Text(
                            text = "$pagesPrinted",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text("Pages Printed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card 4: Service Units Used Breakdown
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "🛠️ Units Used per Service Breakdown",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(10.dp))

                serviceUsageBreakdown.forEachIndexed { idx, (name, units, pts) ->
                    SummaryRow(name, "$units units ($pts pts)")
                    if (idx < serviceUsageBreakdown.size - 1) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { exportSummaryText(context, plainTextSummary) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("📤 Export Plain Text Summary", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(text = value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
    }
}

private fun exportSummaryText(context: Context, text: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Walk-a-Living Pilot Summary")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val shareIntent = Intent.createChooser(sendIntent, "Export Summary")
    context.startActivity(shareIntent)
}
