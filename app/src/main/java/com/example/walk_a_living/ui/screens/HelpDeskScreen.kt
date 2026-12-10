package com.example.walk_a_living.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.walk_a_living.data.ApplicationWindow
import com.example.walk_a_living.data.AppState
import com.example.walk_a_living.data.AttendanceStatus
import com.example.walk_a_living.data.HelpRequest
import com.example.walk_a_living.data.HelpType
import com.example.walk_a_living.data.RequestStatus
import com.example.walk_a_living.data.WindowType
import com.example.walk_a_living.ui.WalkViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HelpDeskScreen(
    appState: AppState,
    viewModel: WalkViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTopTab by remember { mutableIntStateOf(0) }

    var selectedStatusFilter by remember { mutableStateOf<RequestStatus?>(null) }
    var showAddEditDialog by remember { mutableStateOf(false) }
    var editingRequest by remember { mutableStateOf<HelpRequest?>(null) }
    var deletingRequestId by remember { mutableStateOf<String?>(null) }
    var reminderRequest by remember { mutableStateOf<HelpRequest?>(null) }
    var markPrintedRequest by remember { mutableStateOf<HelpRequest?>(null) }

    var showAddWindowDialog by remember { mutableStateOf(false) }
    var deletingWindowId by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val requests = appState.helpRequests
    val windows = appState.applicationWindows

    val filteredRequests = requests
        .filter { req -> selectedStatusFilter == null || req.status == selectedStatusFilter }
        .sortedBy { it.deadline }

    val attendedCount = requests.count { it.attendance == AttendanceStatus.ATTENDED }
    val noShowCount = requests.count { it.attendance == AttendanceStatus.NO_SHOW }
    val totalMarked = attendedCount + noShowCount
    val noShowPercentage = if (totalMarked > 0) (noShowCount.toFloat() / totalMarked.toFloat() * 100f) else 0f

    val nowMillis = System.currentTimeMillis()
    val fourteenDaysMillis = 14 * 24 * 60 * 60 * 1000L
    val reminderDueWindows = windows.filter { win ->
        win.closingDate in nowMillis..(nowMillis + fourteenDaysMillis)
    }.sortedBy { it.closingDate }

    val stepsPerPage = Math.max(100, appState.stepsPerPrintedPage)
    val pointsPerPage = Math.max(1, stepsPerPage / 100)
    val maxPagesCap = if (appState.costPerPageRand > 0f) (appState.budgetCapRand / appState.costPerPageRand).toInt() else 1000
    val rawPagesFunded = appState.give / pointsPerPage
    val pagesFunded = Math.min(rawPagesFunded, maxPagesCap)
    val availablePages = Math.max(0, pagesFunded - appState.totalPagesPrinted)

    if (showAddEditDialog) {
        HelpRequestFormDialog(
            existingRequest = editingRequest,
            onDismiss = {
                showAddEditDialog = false
                editingRequest = null
            },
            onSave = { firstName, phone, guardianPhone, helpNeeded, instOrEmp, deadline, slotTimestamp, attendance, consentNoted, status, notes ->
                if (editingRequest == null) {
                    viewModel.addHelpRequest(
                        firstName = firstName,
                        phone = phone,
                        guardianPhone = guardianPhone,
                        helpNeeded = helpNeeded,
                        institutionOrEmployer = instOrEmp,
                        deadline = deadline,
                        slotTimestamp = slotTimestamp,
                        consentNoted = consentNoted,
                        notes = notes
                    )
                } else {
                    viewModel.updateHelpRequest(
                        id = editingRequest!!.id,
                        firstName = firstName,
                        phone = phone,
                        guardianPhone = guardianPhone,
                        helpNeeded = helpNeeded,
                        institutionOrEmployer = instOrEmp,
                        deadline = deadline,
                        slotTimestamp = slotTimestamp,
                        attendance = attendance,
                        consentNoted = consentNoted,
                        status = status,
                        notes = notes
                    )
                }
                showAddEditDialog = false
                editingRequest = null
            }
        )
    }

    if (markPrintedRequest != null) {
        var pageCountText by remember { mutableStateOf("1") }
        AlertDialog(
            onDismissRequest = { markPrintedRequest = null },
            title = { Text("Mark Pages Printed for ${markPrintedRequest?.firstName}", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Funded pages available in pot: $availablePages pages", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = pageCountText,
                        onValueChange = { pageCountText = it },
                        label = { Text("Pages Printed") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val count = pageCountText.toIntOrNull() ?: 1
                        viewModel.markPagesPrintedForRequest(markPrintedRequest?.id, count)
                        markPrintedRequest = null
                    },
                    enabled = (pageCountText.toIntOrNull() ?: 0) in 1..availablePages
                ) {
                    Text("Deduct & Mark Printed")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { markPrintedRequest = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showAddWindowDialog) {
        AddWindowDialog(
            helpRequests = requests,
            onDismiss = { showAddWindowDialog = false },
            onSave = { title, type, instOrEmp, startDate, closingDate, description, linkedRequestIds ->
                viewModel.addApplicationWindow(
                    title = title,
                    type = type,
                    institutionOrEmployer = instOrEmp,
                    startDate = startDate,
                    closingDate = closingDate,
                    description = description,
                    linkedRequestIds = linkedRequestIds
                )
                showAddWindowDialog = false
            }
        )
    }

    if (reminderRequest != null) {
        SendReminderDialog(
            request = reminderRequest!!,
            context = context,
            onDismiss = { reminderRequest = null }
        )
    }

    if (deletingRequestId != null) {
        AlertDialog(
            onDismissRequest = { deletingRequestId = null },
            title = { Text("Delete Request", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to remove this request?") },
            confirmButton = {
                Button(
                    onClick = {
                        deletingRequestId?.let { viewModel.deleteHelpRequest(it) }
                        deletingRequestId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { deletingRequestId = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (deletingWindowId != null) {
        AlertDialog(
            onDismissRequest = { deletingWindowId = null },
            title = { Text("Delete Application Window", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete this window?") },
            confirmButton = {
                Button(
                    onClick = {
                        deletingWindowId?.let { viewModel.deleteApplicationWindow(it) }
                        deletingWindowId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { deletingWindowId = null }) {
                    Text("Cancel")
                }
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
                    text = "Help Desk & Calendar",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Lekgalong Free Assistance Desk",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        TabRow(
            selectedTabIndex = selectedTopTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.clip(RoundedCornerShape(12.dp))
        ) {
            val topTabs = listOf("Requests Desk", "Calendar & Windows")
            topTabs.forEachIndexed { index, title ->
                val isSelected = selectedTopTab == index
                Tab(
                    selected = isSelected,
                    onClick = { selectedTopTab = index },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        when (selectedTopTab) {
            0 -> {
                Button(
                    onClick = {
                        editingRequest = null
                        showAddEditDialog = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ New Person Request", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "📊 Slot Attendance Overview",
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
                                    text = "$attendedCount",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF059669)
                                )
                                Text("Attended", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Column {
                                Text(
                                    text = "$noShowCount",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFDC2626)
                                )
                                Text("No-shows", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Column {
                                Text(
                                    text = String.format(Locale.US, "%.1f%%", noShowPercentage),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (noShowPercentage > 25f) Color(0xFFDC2626) else MaterialTheme.colorScheme.onSurface
                                )
                                Text("No-show Rate", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Column {
                                Text(
                                    text = "$totalMarked",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text("Total Slots", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Filter by Status (${filteredRequests.size} shown):",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilterChip(
                        selected = selectedStatusFilter == null,
                        onClick = { selectedStatusFilter = null },
                        label = { Text("All (${requests.size})") }
                    )

                    RequestStatus.entries.forEach { status ->
                        val count = requests.count { it.status == status }
                        FilterChip(
                            selected = selectedStatusFilter == status,
                            onClick = { selectedStatusFilter = if (selectedStatusFilter == status) null else status },
                            label = { Text("${status.label} ($count)") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (filteredRequests.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(28.dp)
                        ) {
                            Text(
                                text = if (requests.isEmpty()) "No requests added yet." else "No requests match the selected filter.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    selectedStatusFilter = null
                                    editingRequest = null
                                    showAddEditDialog = true
                                }
                            ) {
                                Text("+ Add First Request")
                            }
                        }
                    }
                } else {
                    filteredRequests.forEach { request ->
                        HelpRequestCard(
                            request = request,
                            availablePages = availablePages,
                            onAttendanceChange = { att ->
                                viewModel.updateAttendanceStatus(request.id, att)
                            },
                            onStatusChange = { newStatus ->
                                viewModel.updateHelpRequestStatus(request.id, newStatus)
                            },
                            onSendReminder = {
                                reminderRequest = request
                            },
                            onMarkPrinted = {
                                markPrintedRequest = request
                            },
                            onEdit = {
                                editingRequest = request
                                showAddEditDialog = true
                            },
                            onDelete = {
                                deletingRequestId = request.id
                            },
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                }
            }

            1 -> {
                Button(
                    onClick = { showAddWindowDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Add Application Window / Closing Date", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (reminderDueWindows.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "⏰ REMINDER DUE: Closing within 14 days (${reminderDueWindows.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            reminderDueWindows.forEach { win ->
                                val daysLeft = Math.max(0L, (win.closingDate - nowMillis) / (86400000L))
                                val affected = getAffectedPeople(win, requests)

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = win.title,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "$daysLeft days left",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color(0xFFDC2626)
                                            )
                                        }

                                        Text(
                                            text = "Target: ${win.institutionOrEmployer} · ${win.type.label}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Text(
                                            text = "People Affected (${affected.size}): ${if (affected.isEmpty()) "None" else affected.joinToString { it.firstName + " (" + it.status.label + ")" }}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "Application Windows & Closing Dates (${windows.size}):",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(8.dp))

                windows.sortedBy { it.closingDate }.forEach { window ->
                    val affected = getAffectedPeople(window, requests)
                    val dateFormat = remember { SimpleDateFormat("d MMM yyyy", Locale.getDefault()) }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = window.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = window.type.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Institution/Employer: ${window.institutionOrEmployer}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = "Window: ${dateFormat.format(Date(window.startDate))} to ${dateFormat.format(Date(window.closingDate))}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )

                            if (window.description.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = window.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "👥 Affected People (${affected.size}):",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    if (affected.isEmpty()) {
                                        Text(
                                            text = "No linked people matching this window.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        affected.forEach { p ->
                                            Text(
                                                text = "• ${p.firstName} — ${p.helpNeeded.label} [Status: ${p.status.label}]",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                horizontalArrangement = Arrangement.End,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = { deletingWindowId = window.id },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Delete Window", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

private fun getAffectedPeople(
    window: ApplicationWindow,
    requests: List<HelpRequest>
): List<HelpRequest> {
    return requests.filter { req ->
        window.linkedRequestIds.contains(req.id) ||
                (req.institutionOrEmployer.isNotBlank() &&
                        (req.institutionOrEmployer.contains(window.institutionOrEmployer, ignoreCase = true) ||
                                window.institutionOrEmployer.contains(req.institutionOrEmployer, ignoreCase = true) ||
                                window.title.contains(req.institutionOrEmployer, ignoreCase = true)))
    }
}

@Composable
private fun HelpRequestCard(
    request: HelpRequest,
    availablePages: Int,
    onAttendanceChange: (AttendanceStatus) -> Unit,
    onStatusChange: (RequestStatus) -> Unit,
    onSendReminder: () -> Unit,
    onMarkPrinted: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showStatusMenu by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("d MMM yyyy", Locale.getDefault()) }
    val slotFormat = remember { SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()) }

    val statusColor = when (request.status) {
        RequestStatus.REQUESTED -> Color(0xFF2563EB)
        RequestStatus.BOOKED -> Color(0xFFD97706)
        RequestStatus.IN_PROGRESS -> Color(0xFF7C3AED)
        RequestStatus.PRINTED -> Color(0xFF0D9488)
        RequestStatus.SUBMITTED -> Color(0xFF059669)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = request.firstName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = request.helpNeeded.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Box {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = statusColor.copy(alpha = 0.15f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showStatusMenu = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${request.status.label} ▼",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = statusColor
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showStatusMenu,
                        onDismissRequest = { showStatusMenu = false }
                    ) {
                        RequestStatus.entries.forEach { st ->
                            DropdownMenuItem(
                                text = { Text(st.label, fontWeight = if (st == request.status) FontWeight.Bold else FontWeight.Normal) },
                                onClick = {
                                    showStatusMenu = false
                                    onStatusChange(st)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (request.slotTimestamp != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "📅 Slot: ${slotFormat.format(Date(request.slotTimestamp))}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = when (request.attendance) {
                                    AttendanceStatus.PENDING -> MaterialTheme.colorScheme.surfaceVariant
                                    AttendanceStatus.ATTENDED -> Color(0xFFECFDF5)
                                    AttendanceStatus.NO_SHOW -> Color(0xFFFEF2F2)
                                }
                            ) {
                                Text(
                                    text = request.attendance.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = when (request.attendance) {
                                        AttendanceStatus.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant
                                        AttendanceStatus.ATTENDED -> Color(0xFF059669)
                                        AttendanceStatus.NO_SHOW -> Color(0xFFDC2626)
                                    },
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { onAttendanceChange(AttendanceStatus.ATTENDED) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (request.attendance == AttendanceStatus.ATTENDED) Color(0xFF059669) else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (request.attendance == AttendanceStatus.ATTENDED) Color.White else MaterialTheme.colorScheme.onSurface
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("✓ Attended", style = MaterialTheme.typography.labelSmall)
                            }

                            Button(
                                onClick = { onAttendanceChange(AttendanceStatus.NO_SHOW) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (request.attendance == AttendanceStatus.NO_SHOW) Color(0xFFDC2626) else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (request.attendance == AttendanceStatus.NO_SHOW) Color.White else MaterialTheme.colorScheme.onSurface
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("✕ No-show", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }

            if (request.institutionOrEmployer.isNotBlank()) {
                Text(
                    text = "Target: ${request.institutionOrEmployer}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Deadline: ${dateFormat.format(Date(request.deadline))}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.error
                )

                if (request.phone.isNotBlank()) {
                    Text(
                        text = "Phone: ${request.phone}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (request.guardianPhone.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Guardian Phone: ${request.guardianPhone}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (request.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Notes: ${request.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (request.phone.isNotBlank() || request.guardianPhone.isNotBlank()) {
                        Button(
                            onClick = onSendReminder,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("💬 Reminder", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }

                    if (availablePages > 0) {
                        Button(
                            onClick = onMarkPrinted,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("🖨️ Mark Printed", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onEdit,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Edit", style = MaterialTheme.typography.labelSmall)
                    }

                    OutlinedButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Delete", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun SendReminderDialog(
    request: HelpRequest,
    context: Context,
    onDismiss: () -> Unit
) {
    val slotFormat = remember { SimpleDateFormat("EEE d MMM yyyy 'at' HH:mm", Locale.getDefault()) }
    val slotText = if (request.slotTimestamp != null) slotFormat.format(Date(request.slotTimestamp)) else "your upcoming appointment"

    val personMsg = "Hello ${request.firstName}, this is a reminder for your application help desk slot on $slotText at Lekgalong Help Desk for ${request.helpNeeded.label}${if (request.institutionOrEmployer.isNotBlank()) " (${request.institutionOrEmployer})" else ""}. Please reply if you need to reschedule."
    val guardianMsg = "Hello, this is a reminder for ${request.firstName}'s application help desk slot on $slotText at Lekgalong Help Desk for ${request.helpNeeded.label}${if (request.institutionOrEmployer.isNotBlank()) " (${request.institutionOrEmployer})" else ""}. Please reply if you need to reschedule."

    var sendToGuardian by remember { mutableStateOf(request.phone.isBlank() && request.guardianPhone.isNotBlank()) }
    val recipientPhone = if (sendToGuardian) request.guardianPhone else request.phone.ifBlank { request.guardianPhone }
    val currentMsg = if (sendToGuardian) guardianMsg else personMsg

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Send Slot Reminder", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Select recipient and messaging app to open prefilled reminder message (will never send automatically):", style = MaterialTheme.typography.bodySmall)

                Spacer(modifier = Modifier.height(10.dp))

                if (request.guardianPhone.isNotBlank() && request.phone.isNotBlank()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = !sendToGuardian,
                            onClick = { sendToGuardian = false },
                            label = { Text("To Person (${request.firstName})") }
                        )
                        FilterChip(
                            selected = sendToGuardian,
                            onClick = { sendToGuardian = true },
                            label = { Text("To Guardian") }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Message Preview:\n\"$currentMsg\"",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = {
                        val cleanPhone = recipientPhone.replace(Regex("[^0-9]"), "").let {
                            if (it.startsWith("0")) "27" + it.substring(1) else it
                        }
                        val url = "https://wa.me/$cleanPhone?text=${Uri.encode(currentMsg)}"
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(intent)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                ) {
                    Text("WhatsApp", color = Color.White)
                }

                Button(
                    onClick = {
                        val smsIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$recipientPhone")).apply {
                            putExtra("sms_body", currentMsg)
                        }
                        context.startActivity(smsIntent)
                        onDismiss()
                    }
                ) {
                    Text("SMS")
                }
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
private fun HelpRequestFormDialog(
    existingRequest: HelpRequest?,
    onDismiss: () -> Unit,
    onSave: (
        firstName: String,
        phone: String,
        guardianPhone: String,
        helpNeeded: HelpType,
        institutionOrEmployer: String,
        deadline: Long,
        slotTimestamp: Long?,
        attendance: AttendanceStatus,
        consentNoted: Boolean,
        status: RequestStatus,
        notes: String
    ) -> Unit
) {
    var firstName by remember { mutableStateOf(existingRequest?.firstName ?: "") }
    var phone by remember { mutableStateOf(existingRequest?.phone ?: "") }
    var guardianPhone by remember { mutableStateOf(existingRequest?.guardianPhone ?: "") }
    var selectedHelpType by remember { mutableStateOf(existingRequest?.helpNeeded ?: HelpType.STUDY_APPLICATION) }
    var institutionOrEmployer by remember { mutableStateOf(existingRequest?.institutionOrEmployer ?: "") }
    var consentNoted by remember { mutableStateOf(existingRequest?.consentNoted ?: true) }
    var status by remember { mutableStateOf(existingRequest?.status ?: RequestStatus.REQUESTED) }
    var attendance by remember { mutableStateOf(existingRequest?.attendance ?: AttendanceStatus.PENDING) }
    var notes by remember { mutableStateOf(existingRequest?.notes ?: "") }

    var deadlineDaysOffset by remember { mutableStateOf(7) }
    var slotDaysOffset by remember { mutableStateOf<Int?>(existingRequest?.slotTimestamp?.let { 1 }) }

    val computedDeadline = remember(deadlineDaysOffset) {
        Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, deadlineDaysOffset)
        }.timeInMillis
    }

    val computedSlotTimestamp = remember(slotDaysOffset) {
        slotDaysOffset?.let { offset ->
            Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, offset)
                set(Calendar.HOUR_OF_DAY, 10)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }.timeInMillis
        }
    }

    val dateFormat = remember { SimpleDateFormat("d MMM yyyy", Locale.getDefault()) }
    val slotFormat = remember { SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existingRequest == null) "New Help Request" else "Edit Help Request",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text("First Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number (Optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = guardianPhone,
                    onValueChange = { guardianPhone = it },
                    label = { Text("Guardian Phone (Optional, for under-18s)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Help Needed *",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(4.dp))

                HelpType.entries.forEach { ht ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedHelpType = ht }
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = selectedHelpType == ht,
                            onCheckedChange = { if (it) selectedHelpType = ht }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(ht.label, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = institutionOrEmployer,
                    onValueChange = { institutionOrEmployer = it },
                    label = { Text("Institution or Employer Name") },
                    placeholder = { Text("e.g. College Name or Employer Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (Optional)") },
                    placeholder = { Text("e.g. Preferred morning appointment") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Book Slot (Date & Time): ${computedSlotTimestamp?.let { slotFormat.format(Date(it)) } ?: "None"}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilterChip(
                        selected = slotDaysOffset == null,
                        onClick = { slotDaysOffset = null },
                        label = { Text("No slot") }
                    )
                    FilterChip(
                        selected = slotDaysOffset == 0,
                        onClick = { slotDaysOffset = 0 },
                        label = { Text("Today 10am") }
                    )
                    FilterChip(
                        selected = slotDaysOffset == 1,
                        onClick = { slotDaysOffset = 1 },
                        label = { Text("Tomorrow 10am") }
                    )
                    FilterChip(
                        selected = slotDaysOffset == 2,
                        onClick = { slotDaysOffset = 2 },
                        label = { Text("In 2d 10am") }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Deadline Date: ${dateFormat.format(Date(computedDeadline))}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.error
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(
                        1 to "1d",
                        3 to "3d",
                        7 to "1w",
                        14 to "2w",
                        30 to "1m"
                    ).forEach { (days, label) ->
                        FilterChip(
                            selected = deadlineDaysOffset == days,
                            onClick = { deadlineDaysOffset = days },
                            label = { Text(label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { consentNoted = !consentNoted }
                ) {
                    Checkbox(
                        checked = consentNoted,
                        onCheckedChange = { consentNoted = it }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Consent noted (Person agreed to request logging)",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (existingRequest != null) {
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Attendance Status",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    AttendanceStatus.entries.forEach { att ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { attendance = att }
                                .padding(vertical = 2.dp)
                        ) {
                            Checkbox(
                                checked = attendance == att,
                                onCheckedChange = { if (it) attendance = att }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(att.label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Current Status",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    RequestStatus.entries.forEach { st ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { status = st }
                                .padding(vertical = 2.dp)
                        ) {
                            Checkbox(
                                checked = status == st,
                                onCheckedChange = { if (it) status = st }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(st.label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        firstName,
                        phone,
                        guardianPhone,
                        selectedHelpType,
                        institutionOrEmployer,
                        computedDeadline,
                        computedSlotTimestamp,
                        attendance,
                        consentNoted,
                        status,
                        notes
                    )
                },
                enabled = firstName.isNotBlank() && consentNoted
            ) {
                Text(if (existingRequest == null) "Add Request" else "Save Changes")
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
private fun AddWindowDialog(
    helpRequests: List<HelpRequest>,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        type: WindowType,
        institutionOrEmployer: String,
        startDate: Long,
        closingDate: Long,
        description: String,
        linkedRequestIds: List<String>
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(WindowType.INSTITUTION) }
    var institutionOrEmployer by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    var closingDaysOffset by remember { mutableStateOf(14) }
    val selectedRequestIds = remember { mutableStateListOf<String>() }

    val computedClosingDate = remember(closingDaysOffset) {
        Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, closingDaysOffset)
        }.timeInMillis
    }

    val dateFormat = remember { SimpleDateFormat("d MMM yyyy", Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Add Application Window",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Window Title *") },
                    placeholder = { Text("e.g. Health Bursary 2026") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Window Category *",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(4.dp))

                WindowType.entries.forEach { wt ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedType = wt }
                            .padding(vertical = 2.dp)
                    ) {
                        Checkbox(
                            checked = selectedType == wt,
                            onCheckedChange = { if (it) selectedType = wt }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(wt.label, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = institutionOrEmployer,
                    onValueChange = { institutionOrEmployer = it },
                    label = { Text("Institution or Employer Name") },
                    placeholder = { Text("e.g. TVET Colleges or Dept of Health") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Closing Date: ${dateFormat.format(Date(computedClosingDate))}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.error
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(
                        7 to "7d",
                        14 to "14d",
                        30 to "May '26",
                        60 to "Jun '26",
                        90 to "Jul '26"
                    ).forEach { (days, label) ->
                        FilterChip(
                            selected = closingDaysOffset == days,
                            onClick = { closingDaysOffset = days },
                            label = { Text(label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Notes / Requirements (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (helpRequests.isNotEmpty()) {
                    Text(
                        text = "Link Affected People:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    helpRequests.forEach { req ->
                        val isChecked = selectedRequestIds.contains(req.id)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isChecked) selectedRequestIds.remove(req.id) else selectedRequestIds.add(req.id)
                                }
                                .padding(vertical = 2.dp)
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = {
                                    if (it) selectedRequestIds.add(req.id) else selectedRequestIds.remove(req.id)
                                }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${req.firstName} (${req.helpNeeded.label})",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title,
                        selectedType,
                        institutionOrEmployer,
                        System.currentTimeMillis(),
                        computedClosingDate,
                        description,
                        selectedRequestIds.toList()
                    )
                },
                enabled = title.isNotBlank()
            ) {
                Text("Add Window")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
