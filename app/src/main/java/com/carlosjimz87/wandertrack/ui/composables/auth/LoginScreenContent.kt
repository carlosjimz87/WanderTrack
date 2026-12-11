package com.carlosjimz87.wandertrack.ui.composables.auth

import android.content.res.Configuration
import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
fun LoginScreenContent(
    modifier: Modifier = Modifier,
    email: String,
    password: String,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSignInClick: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    resendVerificationEmail: () -> Unit,
    onBack: () -> Unit,
    showResendButton: Boolean = false,
    isLoading: Boolean = false,
) {
    val atlasColors = LocalAtlasColors.current
    val focusManager = LocalFocusManager.current
    val emailFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    val isEmailValid = remember(email) {
        Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    }
    val isFormValid = isEmailValid && password.trim().isNotEmpty()
    var attemptedSignIn by remember { mutableStateOf(false) }

    val emailSanitized = remember(email) { email.replace(Regex("[<>\"']"), "") }
    val passwordSanitized = remember(password) { password.replace(Regex("[<>\"']"), "") }
    val emailLabel = stringResource(R.string.email_address)
    val passwordLabel = stringResource(R.string.password)
    val backLabel = stringResource(R.string.back)
    val googleSignInLabel = stringResource(R.string.continue_with_google)
    val emailSignInLabel = stringResource(R.string.sign_in_email_password)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(atlasColors.canvas)
            .padding(WindowInsets.systemBars.asPaddingValues())
            .imePadding()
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
                modifier = Modifier.semantics {
                    contentDescription = backLabel
                }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = atlasColors.textPrimary
                )
            }

            Text(
                text = stringResource(R.string.welcome_back),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 32.sp,
                    lineHeight = 38.sp
                ),
                color = atlasColors.textPrimary,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.login_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = atlasColors.textSecondary,
                modifier = Modifier.padding(top = 8.dp)
            )

            GoogleButton(
                onGoogleSignInClick = onGoogleSignInClick,
                enabled = !isLoading,
                modifier = Modifier
                    .padding(top = 24.dp)
                    .semantics {
                        contentDescription = googleSignInLabel
                    }
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 20.dp)
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = atlasColors.textTertiary.copy(alpha = 0.35f)
                )
                Text(
                    text = stringResource(R.string.or_with_email),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = atlasColors.textTertiary,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = atlasColors.textTertiary.copy(alpha = 0.35f)
                )
            }

            Text(
                text = emailLabel,
                style = MaterialTheme.typography.labelLarge,
                color = atlasColors.textPrimary,
                fontWeight = FontWeight.SemiBold
            )
            OutlinedTextField(
                value = emailSanitized,
                onValueChange = { onEmailChange(it.replace(Regex("[<>\"']"), "")) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .focusRequester(emailFocusRequester)
                    .semantics { contentDescription = emailLabel },
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { passwordFocusRequester.requestFocus() }
                ),
                isError = email.isNotBlank() && !isEmailValid,
                singleLine = true,
                enabled = !isLoading,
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

            Spacer(Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = passwordLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = atlasColors.textPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(onClick = onForgotPasswordClick) {
                    Text(
                        text = stringResource(R.string.forgot_password),
                        color = atlasColors.textPrimary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            OutlinedTextField(
                value = passwordSanitized,
                onValueChange = { onPasswordChange(it.replace(Regex("[<>\"']"), "")) },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(passwordFocusRequester)
                    .semantics { contentDescription = passwordLabel },
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        if (isFormValid) onSignInClick()
                    }
                ),
                singleLine = true,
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
                    val description = if (passwordVisible) "Hide password" else "Show password"
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = icon, contentDescription = description)
                    }
                },
                isError = attemptedSignIn && password.isBlank(),
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = atlasTextFieldColors()
            )
            if (attemptedSignIn && password.isBlank()) {
                Text(
                    text = stringResource(R.string.please_enter_your_password),
                    color = atlasColors.statusError,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (showResendButton) {
                TextButton(
                    onClick = resendVerificationEmail,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.resend_verification_email),
                        color = atlasColors.textPrimary
                    )
                }
            }

            PrimaryButton(
                text = stringResource(R.string.sign_in),
                onClick = {
                    attemptedSignIn = true
                    if (isFormValid) onSignInClick()
                },
                enabled = !isLoading,
                containerColor = atlasColors.actionPrimary,
                contentColor = atlasColors.onActionPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
                    .semantics {
                        contentDescription = emailSignInLabel
                    }
            )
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

@Preview(name = "Atlas sign in · light", showBackground = true)
@Composable
private fun LoginScreenContentPreviewLight() {
    WanderTrackTheme(darkTheme = false) {
        LoginScreenContent(
            email = "user@email.com",
            password = "password",
            onEmailChange = {},
            onPasswordChange = {},
            onSignInClick = {},
            onGoogleSignInClick = {},
            onForgotPasswordClick = {},
            resendVerificationEmail = {},
            onBack = {}
        )
    }
}

@Preview(
    name = "Atlas sign in · dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun LoginScreenContentPreviewDark() {
    WanderTrackTheme(darkTheme = true) {
        LoginScreenContent(
            email = "user@email.com",
            password = "password",
            onEmailChange = {},
            onPasswordChange = {},
            onSignInClick = {},
            onGoogleSignInClick = {},
            onForgotPasswordClick = {},
            resendVerificationEmail = {},
            onBack = {}
        )
    }
}
