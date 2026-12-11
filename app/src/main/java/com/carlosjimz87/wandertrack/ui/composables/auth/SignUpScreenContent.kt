package com.carlosjimz87.wandertrack.ui.composables.auth

import android.content.res.Configuration
import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme

@Composable
fun SignUpScreenContent(
    modifier: Modifier = Modifier,
    email: String,
    password: String,
    confirmPassword: String,
    isLoading: Boolean = false,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onGetStartedClick: () -> Unit,
    onSignInClick: () -> Unit,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    val atlasColors = LocalAtlasColors.current
    val focusManager = LocalFocusManager.current
    val emailFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }
    val confirmFocusRequester = remember { FocusRequester() }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }

    val isEmailValid = remember(email) {
        Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    }
    val isPasswordValid = password.trim().length >= 6
    val isFormValid = isEmailValid && isPasswordValid && password == confirmPassword
    val emailLabel = stringResource(R.string.email_address)
    val passwordLabel = stringResource(R.string.password)
    val confirmPasswordLabel = stringResource(R.string.confirm_password)
    val backLabel = stringResource(R.string.back)

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = atlasColors.canvas
    ) { padding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(WindowInsets.systemBars.asPaddingValues())
                .imePadding()
                .background(atlasColors.canvas)
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.semantics { contentDescription = backLabel }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = atlasColors.textPrimary
                    )
                }

                Text(
                    text = stringResource(R.string.create_account),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 32.sp,
                        lineHeight = 38.sp
                    ),
                    color = atlasColors.textPrimary,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = stringResource(R.string.create_account_description),
                    style = MaterialTheme.typography.bodyLarge,
                    color = atlasColors.textSecondary,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = emailLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = atlasColors.textPrimary
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .focusRequester(emailFocusRequester)
                        .semantics { contentDescription = emailLabel },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { passwordFocusRequester.requestFocus() }
                    ),
                    isError = email.isNotBlank() && !isEmailValid,
                    enabled = !isLoading,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = atlasTextFieldColors()
                )
                if (!isEmailValid && email.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.invalid_email),
                        color = atlasColors.statusError,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = passwordLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = atlasColors.textPrimary
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .focusRequester(passwordFocusRequester)
                        .semantics { contentDescription = passwordLabel },
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        val icon = if (passwordVisible) {
                            Icons.Default.VisibilityOff
                        } else {
                            Icons.Default.Visibility
                        }
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = icon, contentDescription = "Toggle password")
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { confirmFocusRequester.requestFocus() }
                    ),
                    isError = password.isNotBlank() && !isPasswordValid,
                    enabled = !isLoading,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = atlasTextFieldColors()
                )
                if (password.isBlank() || !isPasswordValid) {
                    Text(
                        text = stringResource(R.string.password_minimum_hint),
                        color = if (password.isNotBlank()) {
                            atlasColors.statusError
                        } else {
                            atlasColors.textTertiary
                        },
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = confirmPasswordLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = atlasColors.textPrimary
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = onConfirmPasswordChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .focusRequester(confirmFocusRequester)
                        .semantics { contentDescription = confirmPasswordLabel },
                    visualTransformation = if (confirmPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        val icon = if (confirmPasswordVisible) {
                            Icons.Default.VisibilityOff
                        } else {
                            Icons.Default.Visibility
                        }
                        IconButton(onClick = {
                            confirmPasswordVisible = !confirmPasswordVisible
                        }) {
                            Icon(imageVector = icon, contentDescription = "Toggle confirm password")
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus(force = true)
                            onGetStartedClick()
                        }
                    ),
                    isError = confirmPassword.isNotBlank() && password != confirmPassword,
                    enabled = !isLoading,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = atlasTextFieldColors()
                )
                if (confirmPassword.isNotBlank() && password != confirmPassword) {
                    Text(
                        text = stringResource(R.string.passwords_do_not_match),
                        color = atlasColors.statusError,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                PrimaryButton(
                    text = stringResource(R.string.sign_up),
                    onClick = {
                        focusManager.clearFocus(force = true)
                        onGetStartedClick()
                    },
                    enabled = isFormValid && !isLoading,
                    containerColor = atlasColors.actionPrimary,
                    contentColor = atlasColors.onActionPrimary,
                    modifier = Modifier.padding(top = 24.dp)
                )

                TextButton(
                    onClick = onSignInClick,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.already_have_account),
                        color = atlasColors.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun atlasTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = LocalAtlasColors.current.textPrimary,
    unfocusedTextColor = LocalAtlasColors.current.textPrimary,
    focusedContainerColor = LocalAtlasColors.current.surfaceRaised,
    unfocusedContainerColor = LocalAtlasColors.current.surfaceRaised,
    disabledContainerColor = LocalAtlasColors.current.surfaceSunken,
    focusedBorderColor = LocalAtlasColors.current.focusRing,
    unfocusedBorderColor = LocalAtlasColors.current.textTertiary.copy(alpha = 0.5f),
    focusedLabelColor = LocalAtlasColors.current.textPrimary,
    unfocusedLabelColor = LocalAtlasColors.current.textSecondary,
    cursorColor = LocalAtlasColors.current.travelVisited
)

@Preview(name = "Atlas sign up · light", showBackground = true)
@Composable
private fun SignUpScreenContentPreviewLight() {
    WanderTrackTheme(darkTheme = false) {
        SignUpScreenContent(
            email = "traveller@example.com",
            password = "password",
            confirmPassword = "password",
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onGetStartedClick = {},
            onSignInClick = {},
            onBack = {},
            snackbarHostState = remember { SnackbarHostState() }
        )
    }
}

@Preview(
    name = "Atlas sign up · dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SignUpScreenContentPreviewDark() {
    WanderTrackTheme(darkTheme = true) {
        SignUpScreenContent(
            email = "traveller@example.com",
            password = "password",
            confirmPassword = "password",
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onGetStartedClick = {},
            onSignInClick = {},
            onBack = {},
            snackbarHostState = remember { SnackbarHostState() }
        )
    }
}
