package com.example.mindtrackapp.screens

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

@Composable
fun LoginRequiredDialog(
    onDismiss: () -> Unit,
    onLogin: () -> Unit,
    onSignup: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Create an account to continue") },
        text = {
            Text(
                "You’re currently exploring as a guest. Log in or create an account to save your habits, mood, and journal entries."
            )
        },
        confirmButton = {
            Button(onClick = onLogin) {
                Text("Log In")
            }
        },
        dismissButton = {
            TextButton(onClick = onSignup) {
                Text("Create Account")
            }
        }
    )
}