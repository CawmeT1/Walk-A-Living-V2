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
import com.example.walk_a_living.ui.WalkViewModel
import java.util.Locale

@Composable
fun SummaryScreen(
    appState: AppState,
    viewModel: WalkViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Underlying Data Calculations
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

    val requestedCount = requests.count { it.status == RequestStatus.REQUESTED }
    val bookedCount = requests.count { it.status == RequestStatus.BOOKED }
    val inProgressCount = requests.count { it.status == RequestStatus.IN_PROGRESS }
    val printedCount = requests.count { it.status == RequestStatus.PRINTED }

    val plainTextSummary = remember(
        totalPeopleRegistered,
        inPersonCount,
        attendancePercentage,
        submittedCount,
        pagesPrinted,
        pointsDonated,
        totalStepsDonated,
        requestedCount,
        bookedCount,
        inProgressCount,
        printedCount
    ) {
        """
        Walk-a-Living Community Pilot Summary
        Lekgalong Free Application Service

        • People Registered: $totalPeopleRegistered ($inPersonCount registered in person)
        • Slot Attendance Rate: ${String.format(Locale.US, "%.1f%%", attendancePercentage)} ($attendedCount attended, $noShowCount no-shows)
        • Requests at Submitted: $submittedCount
        • Pages Printed: $pagesPrinted
        • Points Donated: $pointsDonated pts
        • Total Steps Donated: ${String.format(Locale.US, "%,d", totalStepsDonated)} steps

        Request Status Breakdown:
        - Requested: $requestedCount
        - Booked: $bookedCount
        - In Progress: $inProgressCount
        - Printed: $printedCount
        - Submitted: $submittedCount

        Privacy Note: All statistics are aggregated locally on-device with zero personal details.
        """.trimIndent()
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

        // Stat Card 1: People Registered
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "👥 People Registered",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "$totalPeopleRegistered",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "($inPersonCount registered in person)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Stat Card 2: Attendance Rate & Submitted Requests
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
                        text = "📅 Attendance",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f%%", attendancePercentage),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "$attendedCount attended / $noShowCount no-shows",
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
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Stat Card 3: Printing Pot Impact
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "🖨️ Printing Pot & Steps Donated",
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
                            text = "$pagesPrinted",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text("Pages Printed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Column {
                        Text(
                            text = "$pointsDonated pts",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text("Points Donated", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Column {
                        Text(
                            text = String.format(Locale.US, "%,d", totalStepsDonated),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("Steps Donated", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Breakdown Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "📋 Request Workflow Breakdown",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(10.dp))

                SummaryRow("Requested", "$requestedCount")
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                SummaryRow("Booked", "$bookedCount")
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                SummaryRow("In Progress", "$inProgressCount")
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                SummaryRow("Printed", "$printedCount")
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                SummaryRow("Submitted", "$submittedCount")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Export Button Card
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
