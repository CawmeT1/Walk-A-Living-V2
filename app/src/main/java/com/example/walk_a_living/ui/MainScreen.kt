package com.example.walk_a_living.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.walk_a_living.ui.components.ConsentDialog
import com.example.walk_a_living.ui.screens.HelpDeskScreen
import com.example.walk_a_living.ui.screens.PrintingPotScreen
import com.example.walk_a_living.ui.screens.PrivacyScreen
import com.example.walk_a_living.ui.screens.StepsScreen
import com.example.walk_a_living.ui.screens.SummaryScreen
import kotlinx.coroutines.flow.collectLatest
import java.util.Locale

@Composable
fun MainScreen(
    viewModel: WalkViewModel = viewModel()
) {
    val appState by viewModel.appState.collectAsState()
    val showConsentDialog by viewModel.showConsentDialog.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val navItems = listOf(
        NavItem("Steps", "👟"),
        NavItem("Help Desk", "ℹ️"),
        NavItem("Printing Pot", "🖨️"),
        NavItem("Summary", "📊"),
        NavItem("Privacy", "🔒")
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
                // Top Header Row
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
                            text = "Lekgalong Free Application Service",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Points Balance Pill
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

                        // Privacy Quick Action Button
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
                1 -> HelpDeskScreen(appState = appState, viewModel = viewModel)
                2 -> PrintingPotScreen(appState = appState, viewModel = viewModel)
                3 -> SummaryScreen(appState = appState, viewModel = viewModel)
                4 -> PrivacyScreen(appState = appState, viewModel = viewModel)
                else -> StepsScreen(appState = appState, viewModel = viewModel)
            }
        }
    }
}

private data class NavItem(
    val label: String,
    val iconText: String
)
