package com.carlosjimz87.wandertrack.ui.composables.auth

import android.content.res.Configuration
import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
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

private val LoginSerif = FontFamily(Font(R.font.instrument_serif_regular))
private val LoginInter = FontFamily(
    Font(R.font.inter_regular),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)
private val LoginMono = FontFamily(Font(R.font.ibm_plex_mono_regular))
private val LoginLabelStyle = TextStyle(
    fontFamily = LoginInter, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 16.sp
)
private val LoginFieldStyle = TextStyle(fontFamily = LoginInter, fontSize = 15.5.sp, lineHeight = 24.sp)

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
    val forgotPasswordLabel = stringResource(R.string.forgot_password)
    val googleSignInLabel = stringResource(R.string.continue_with_google)
    val emailSignInLabel = stringResource(R.string.sign_in_email_password)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(atlasColors.canvas)
            .windowInsetsPadding(WindowInsets.systemBars)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(start = 24.dp, end = 24.dp, top = 22.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.offset(x = (-12).dp).semantics {
                        contentDescription = backLabel
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = atlasColors.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.welcome_back),
                    style = TextStyle(fontFamily = LoginSerif, fontSize = 42.sp, lineHeight = 46.sp),
                    color = atlasColors.textPrimary,
                    modifier = Modifier.padding(top = 7.dp).semantics { heading() }
                )
                Text(
                    text = stringResource(R.string.login_subtitle),
                    style = TextStyle(
                        fontFamily = LoginInter, fontSize = 15.sp, lineHeight = 20.sp,
                        letterSpacing = (-0.15).sp
                    ),
                    color = atlasColors.textSecondary,
                    modifier = Modifier.padding(top = 12.dp)
                )

                // Scope the existing button typography to this screen only.
                MaterialTheme(
                    typography = MaterialTheme.typography.copy(
                        bodyLarge = TextStyle(
                            fontFamily = LoginInter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp
                        )
                    )
                ) {
                    GoogleButton(
                        onGoogleSignInClick = onGoogleSignInClick,
                        enabled = !isLoading,
                        modifier = Modifier
                            .padding(top = 19.dp)
                            .semantics {
                                contentDescription = googleSignInLabel
                            }
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 16.dp, bottom = 17.dp)
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = atlasColors.textPrimary.copy(alpha = 0.12f)
                    )
                    Text(
                        text = stringResource(R.string.or_with_email),
                        style = TextStyle(
                            fontFamily = LoginMono, fontSize = 10.sp, lineHeight = 14.sp,
                            letterSpacing = 1.sp
                        ),
                        color = atlasColors.textTertiary,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = atlasColors.textPrimary.copy(alpha = 0.12f)
                    )
                }

                // The field itself carries the accessible name; exposing the visual label too
                // duplicates it for TalkBack and makes text lookups land on the non-editable label.
                Text(
                    text = emailLabel,
                    style = LoginLabelStyle,
                    color = atlasColors.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clearAndSetSemantics {}
                )
                LoginTextField(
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
                    errorMessage = stringResource(R.string.invalid_email),
                    enabled = !isLoading,
                    placeholder = stringResource(R.string.login_email_placeholder)
                )
                if (!isEmailValid && email.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.invalid_email),
                        color = atlasColors.statusError,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(Modifier.height(15.dp))
                Box(Modifier.fillMaxWidth()) {
                    Text(
                        text = passwordLabel,
                        style = LoginLabelStyle,
                        color = atlasColors.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clearAndSetSemantics {}
                    )
                    // The visual label stays on the 16 dp baseline; the touch target remains 48 dp.
                    TextButton(
                        onClick = onForgotPasswordClick,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.align(Alignment.CenterEnd).offset(x = 2.dp)
                            .height(with(LocalDensity.current) { LoginLabelStyle.lineHeight.toDp() })
                            .semantics { contentDescription = forgotPasswordLabel }
                    ) {
                        Text(
                            text = stringResource(R.string.login_forgot),
                            color = atlasColors.textPrimary,
                            style = LoginLabelStyle.copy(fontSize = 12.5.sp, textDecoration = TextDecoration.Underline)
                        )
                    }
                }
                LoginTextField(
                    value = passwordSanitized,
                    onValueChange = { onPasswordChange(it.replace(Regex("[<>\"']"), "")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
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
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        val icon = if (passwordVisible) {
                            Icons.Outlined.VisibilityOff
                        } else {
                            Icons.Outlined.Visibility
                        }
                        val description = stringResource(
                            if (passwordVisible) R.string.login_hide_password else R.string.login_show_password
                        )
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = icon, contentDescription = description,
                                tint = atlasColors.textSecondary, modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    isError = attemptedSignIn && password.isBlank(),
                    errorMessage = stringResource(R.string.please_enter_your_password),
                    enabled = !isLoading,
                    placeholder = stringResource(R.string.login_password_placeholder)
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

            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth().padding(top = 24.dp)
            ) {
                Button(
                    onClick = {
                        attemptedSignIn = true
                        if (isFormValid) onSignInClick()
                    },
                    enabled = !isLoading,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = atlasColors.actionPrimary,
                        contentColor = atlasColors.onActionPrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    elevation = null,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).semantics {
                        contentDescription = emailSignInLabel
                    }
                ) {
                    Text(
                        text = stringResource(R.string.sign_in_link),
                        style = TextStyle(fontFamily = LoginInter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    )
                }
                // Visual copy only: Login has no registration callback. Keep navigation unchanged.
                Text(
                    text = buildAnnotatedString {
                        append(stringResource(R.string.login_new_here))
                        append(" ")
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                            append(stringResource(R.string.login_create_account))
                        }
                    },
                    style = TextStyle(fontFamily = LoginInter, fontSize = 14.sp, lineHeight = 20.sp),
                    textAlign = TextAlign.Center,
                    color = atlasColors.textPrimary,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
            }
        }
    }
}

/** Keeps the design's 52 dp field while allowing text to grow with the user's font scale. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoginTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    isError: Boolean,
    errorMessage: String,
    enabled: Boolean,
    placeholder: String,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    val colors = atlasTextFieldColors()
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val textColor = when {
        !enabled -> colors.disabledTextColor
        isError -> colors.errorTextColor
        focused -> colors.focusedTextColor
        else -> colors.unfocusedTextColor
    }
    CompositionLocalProvider(LocalTextSelectionColors provides colors.textSelectionColors) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            // Error semantics mirror OutlinedTextField so the error is announced.
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .then(if (isError) Modifier.semantics { error(errorMessage) } else Modifier),
            enabled = enabled,
            textStyle = LoginFieldStyle.copy(color = textColor),
            cursorBrush = SolidColor(if (isError) colors.errorCursorColor else colors.cursorColor),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            singleLine = true,
            decorationBox = { innerTextField ->
                OutlinedTextFieldDefaults.DecorationBox(
                    value = value,
                    innerTextField = innerTextField,
                    enabled = enabled,
                    singleLine = true,
                    visualTransformation = visualTransformation,
                    interactionSource = interactionSource,
                    isError = isError,
                    placeholder = {
                        Text(placeholder, style = LoginFieldStyle.copy(fontSize = 15.sp, letterSpacing = (-0.05).sp))
                    },
                    trailingIcon = trailingIcon,
                    colors = colors,
                    contentPadding = OutlinedTextFieldDefaults.contentPadding(
                        start = 17.5.dp, end = 16.dp, top = 12.5.dp, bottom = 15.5.dp
                    ),
                    container = {
                        OutlinedTextFieldDefaults.Container(
                            enabled = enabled,
                            isError = isError,
                            interactionSource = interactionSource,
                            colors = colors,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                )
            }
        )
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
    unfocusedBorderColor = LocalAtlasColors.current.textPrimary.copy(alpha = 0.18f),
    focusedLabelColor = LocalAtlasColors.current.textPrimary,
    unfocusedLabelColor = LocalAtlasColors.current.textSecondary,
    focusedPlaceholderColor = LocalAtlasColors.current.textSecondary,
    unfocusedPlaceholderColor = LocalAtlasColors.current.textSecondary,
    cursorColor = LocalAtlasColors.current.travelVisited
)

/** Headless layoutlib has no system-bar insets: reserve 24 dp at each edge explicitly. */
@Composable
private fun LoginScreenContentDesignState() {
    Scaffold(
        contentWindowInsets = WindowInsets(top = 24.dp, bottom = 24.dp),
        containerColor = LocalAtlasColors.current.canvas
    ) { padding ->
        LoginScreenContent(
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
            email = "lawton@mail.com",
            password = "",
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

@Preview(name = "Atlas sign in · light", showBackground = true, widthDp = 360, heightDp = 795)
@Composable
private fun LoginScreenContentPreviewLight() {
    WanderTrackTheme(darkTheme = false) { LoginScreenContentDesignState() }
}

@Preview(
    name = "Atlas sign in · dark", showBackground = true, widthDp = 360, heightDp = 795,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun LoginScreenContentPreviewDark() {
    WanderTrackTheme(darkTheme = true) { LoginScreenContentDesignState() }
}

@Preview(name = "Atlas sign in · compact", widthDp = 360, heightDp = 480)
@Preview(name = "Atlas sign in · large text", widthDp = 320, heightDp = 480, fontScale = 2f)
@Composable
private fun LoginScreenContentPreviewCompact() {
    WanderTrackTheme {
        LoginScreenContent(
            email = "not-an-email",
            password = "",
            onEmailChange = {},
            onPasswordChange = {},
            onSignInClick = {},
            onGoogleSignInClick = {},
            onForgotPasswordClick = {},
            resendVerificationEmail = {},
            onBack = {},
            showResendButton = true
        )
    }
}
