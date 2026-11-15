package com.example.walk_a_living.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.walk_a_living.data.ConsentState

@Composable
fun ConsentDialog(
    currentConsent: ConsentState?,
    onDismiss: () -> Unit,
    onSave: (adult: Boolean, steps: Boolean, mood: Boolean) -> Unit,
    onWithdraw: () -> Unit
) {
    var c0 by remember { mutableStateOf(currentConsent?.adult ?: false) }
    var c1 by remember { mutableStateOf(currentConsent?.steps ?: false) }
    var c2 by remember { mutableStateOf(currentConsent?.mood ?: false) }

    val canSave = c0 && c1

    Dialog(onDismissRequest = {
        if (currentConsent != null) {
            onDismiss()
        }
    }) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Your privacy and consent",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Walk a living turns your daily steps into points for free page printing. Step counts can reveal activity patterns, so we ask for your consent first before any step data is accessed. You can change your mind or withdraw consent at any time.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                ConsentCheckbox(
                    checked = c0,
                    onCheckedChange = { c0 = it },
                    text = "I am 18 or older.",
                    badge = "Required"
                )

                ConsentCheckbox(
                    checked = c1,
                    onCheckedChange = { c1 = it },
                    text = "I agree to my daily step counts and points being processed.",
                    badge = "Required"
                )

                ConsentCheckbox(
                    checked = c2,
                    onCheckedChange = { c2 = it },
                    text = "Let me log how I feel after walking (stays on my device).",
                    badge = "Optional"
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "No location, no documents or ID numbers stored, data stays on this device.",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { onSave(c0, c1, c2) },
                        enabled = canSave,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save and continue")
                    }

                    if (currentConsent != null) {
                        Spacer(modifier = Modifier.width(8.dp))

                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(0.8f)
                        ) {
                            Text("Close")
                        }
                    }
                }

                if (currentConsent != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onWithdraw,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Withdraw consent and delete my data")
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsentCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    text: String,
    badge: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(
            modifier = Modifier.padding(top = 10.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
