package com.carlosjimz87.wandertrack.ui.screens.auth

import androidx.activity.compose.BackHandler
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.composables.auth.MessageDialog
import com.carlosjimz87.wandertrack.ui.composables.auth.SignUpScreenContent
import com.carlosjimz87.wandertrack.ui.screens.auth.viewmodel.AuthViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun SignUpScreen(
    authViewModel: AuthViewModel = koinViewModel(),
    onNavigateToLogin: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val uiState by authViewModel.authUiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var showDialog by remember { mutableStateOf(false) }
    var dialogMessage by remember { mutableStateOf("") }

    BackHandler(onBack = onBack)

    // 🔹 Handle success navigation
    LaunchedEffect(uiState.isLoginSuccessful) {
        if (uiState.isLoginSuccessful) {
            onNavigateToLogin()
            authViewModel.clearUiState()
        }
    }

    // 🔹 Show snackbar or dialog based on message length
    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            authViewModel.clearUiState()
        }

        uiState.errorMessage?.let { msg ->
            if (msg.length > 80) {
                dialogMessage = msg
                showDialog = true
            } else {
                snackbarHostState.showSnackbar(msg)
            }
            authViewModel.clearUiState()
        }
    }

    if (showDialog) {
        MessageDialog(message = dialogMessage) { showDialog = false }
    }

    SignUpScreenContent(
        email = email,
        password = password,
        confirmPassword = confirmPassword,
        isLoading = uiState.isLoading,
        onEmailChange = { email = it },
        // The design has no confirmation field: mirror the password so the match check below
        // always passes. Removing it for real is in docs/todo-signup-followups.md.
        onPasswordChange = {
            password = it
            confirmPassword = it
        },
        onConfirmPasswordChange = { confirmPassword = it },
        onGetStartedClick = {
            if (password != confirmPassword) {
                dialogMessage = context.getString(R.string.passwords_do_not_match)
                showDialog = true
            } else {
                authViewModel.signup(email.trim(), password.trim())
            }
        },
        onSignInClick = onNavigateToLogin,
        onBack = onBack,
        snackbarHostState = snackbarHostState
    )
}

/** Preview host for [SignUpScreen], with local form values and no authentication effects. */
@Preview(name = "SignUpScreen · submitting", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
internal fun SignUpScreenPreview() {
    WanderTrackTheme {
        SignUpScreenContent(
            email = "traveler@example.test",
            password = "preview-password",
            confirmPassword = "preview-password",
            isLoading = true,
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onGetStartedClick = {},
            onSignInClick = {},
            onBack = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}
