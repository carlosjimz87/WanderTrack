package com.carlosjimz87.wandertrack.ui.composables.auth

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme

@Composable
fun MessageDialog(
    title: String = "Notice",
    message: String = "This is a message dialog.",
    onDismiss: () -> Unit
    ) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK")
            }
        },
        title = { Text(title) },
        text = { Text(message) }
    )
}

@Preview(name = "MessageDialog", showBackground = true, widthDp = 390, heightDp = 600)
@Composable
private fun MessageDialogPreview() {
    WanderTrackTheme {
        MessageDialog(
            title = "Verify your email",
            message = "A verification link has been sent to traveler@example.test.",
            onDismiss = {},
        )
    }
}
