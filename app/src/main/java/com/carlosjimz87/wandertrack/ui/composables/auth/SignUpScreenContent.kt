package com.carlosjimz87.wandertrack.ui.composables.auth

import android.content.res.Configuration
import android.util.Patterns
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme

private val InstrumentSerif = FontFamily(Font(R.font.instrument_serif_regular, FontWeight.Normal))

private val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

private val PlexMono = FontFamily(Font(R.font.ibm_plex_mono_regular, FontWeight.Normal))

private val FieldShape = RoundedCornerShape(12.dp)
private val FieldTextStyle = TextStyle(fontFamily = Inter, fontSize = 16.sp)
private const val HAIRLINE_ALPHA = 0.18f

/**
 * Live state of the password requirements shown under the password field.
 *
 * Visual indicator only: it does not gate the form, which still uses the 6-character minimum
 * (see docs/todo-signup-followups.md).
 */
internal data class SignUpPasswordRequirements(
    val hasMinLength: Boolean,
    val hasNumber: Boolean
)

internal const val SIGN_UP_INDICATOR_MIN_LENGTH = 8

/** Evaluates the indicator on the trimmed value, which is what sign-up submits. */
internal fun signUpPasswordRequirements(password: String): SignUpPasswordRequirements {
    val submitted = password.trim()
    return SignUpPasswordRequirements(
        hasMinLength = submitted.length >= SIGN_UP_INDICATOR_MIN_LENGTH,
        hasNumber = submitted.any { it.isDigit() }
    )
}

@Composable
fun SignUpScreenContent(
    modifier: Modifier = Modifier,
    email: String,
    password: String,
    confirmPassword: String,
    isLoading: Boolean = false,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    // Not rendered: the design has no confirmation field. Removal is tracked in
    // docs/todo-signup-followups.md; the parameter stays so callers keep compiling.
    @Suppress("UNUSED_PARAMETER") onConfirmPasswordChange: (String) -> Unit,
    onGetStartedClick: () -> Unit,
    onSignInClick: () -> Unit,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState,
    // Not wired to any sign-in flow yet (docs/todo-signup-followups.md).
    onGoogleSignInClick: () -> Unit = {},
) {
    val atlasColors = LocalAtlasColors.current
    val focusManager = LocalFocusManager.current
    val passwordFocusRequester = remember { FocusRequester() }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    val isEmailValid = remember(email) {
        Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    }
    val isPasswordValid = password.trim().length >= 6
    val isFormValid = isEmailValid && isPasswordValid && password == confirmPassword
    val requirements = signUpPasswordRequirements(password)
    val emailLabel = stringResource(R.string.email_address)
    val passwordLabel = stringResource(R.string.password)
    val backLabel = stringResource(R.string.back)
    val submit = {
        focusManager.clearFocus(force = true)
        onGetStartedClick()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = atlasColors.canvas
    ) { padding ->
        // Scaffold padding already contains the system bars; apply it once.
        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                .background(atlasColors.canvas)
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
        ) {
            // Form pinned to the top and the primary action to the bottom; scrolls instead of
            // overlapping when the keyboard, a large font scale or a short screen makes them meet.
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .offset(x = (-10).dp)
                            .semantics { contentDescription = backLabel }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = atlasColors.textPrimary
                        )
                    }

                    Text(
                        text = stringResource(R.string.create_account),
                        style = TextStyle(
                            fontFamily = InstrumentSerif,
                            fontSize = 42.sp,
                            lineHeight = 46.sp
                        ),
                        color = atlasColors.textPrimary,
                        modifier = Modifier
                            .padding(top = 7.dp)
                            .semantics { heading() }
                    )
                    Text(
                        text = stringResource(R.string.create_account_description),
                        style = TextStyle(
                            fontFamily = Inter,
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            letterSpacing = (-0.15).sp
                        ),
                        color = atlasColors.textSecondary,
                        modifier = Modifier.padding(top = 5.dp)
                    )

                    // GoogleButton reads bodyLarge; scope Inter to it without changing the shared
                    // component (extraction is tracked in docs/todo-signup-followups.md).
                    MaterialTheme(
                        typography = MaterialTheme.typography.copy(
                            bodyLarge = TextStyle(
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                        )
                    ) {
                        GoogleButton(
                            onGoogleSignInClick = onGoogleSignInClick,
                            enabled = !isLoading,
                            modifier = Modifier.padding(top = 19.dp)
                        )
                    }

                    OrWithEmailDivider(modifier = Modifier.padding(top = 16.dp))

                    FieldLabel(text = emailLabel, modifier = Modifier.padding(top = 17.dp))
                    AtlasTextField(
                        value = email,
                        onValueChange = onEmailChange,
                        modifier = Modifier.semantics { contentDescription = emailLabel },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { passwordFocusRequester.requestFocus() }
                        ),
                        isError = email.isNotBlank() && !isEmailValid,
                        enabled = !isLoading
                    )
                    if (!isEmailValid && email.isNotBlank()) {
                        Text(
                            text = stringResource(R.string.invalid_email),
                            color = atlasColors.statusError,
                            style = TextStyle(fontFamily = Inter, fontSize = 12.sp),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    FieldLabel(text = passwordLabel, modifier = Modifier.padding(top = 16.dp))
                    AtlasTextField(
                        value = password,
                        onValueChange = onPasswordChange,
                        modifier = Modifier
                            .focusRequester(passwordFocusRequester)
                            .semantics { contentDescription = passwordLabel },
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
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = "Toggle password",
                                    tint = atlasColors.textSecondary
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { submit() }),
                        isError = password.isNotBlank() && !isPasswordValid,
                        enabled = !isLoading
                    )
                    PasswordRequirementsRow(
                        requirements = requirements,
                        modifier = Modifier.padding(top = 17.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp)
                        .padding(top = 24.dp)
                ) {
                    Button(
                        onClick = submit,
                        enabled = isFormValid && !isLoading,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = atlasColors.actionPrimary,
                            contentColor = atlasColors.onActionPrimary,
                            disabledContainerColor = atlasColors.surfaceSunken,
                            disabledContentColor = atlasColors.textTertiary
                        ),
                        elevation = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.sign_up),
                            style = TextStyle(
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                        )
                    }
                    SignInPrompt(
                        onClick = onSignInClick,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp),
        color = LocalAtlasColors.current.textPrimary,
        modifier = modifier.padding(bottom = 5.dp)
    )
}

@Composable
private fun OrWithEmailDivider(modifier: Modifier = Modifier) {
    val atlasColors = LocalAtlasColors.current
    val lineColor = atlasColors.textPrimary.copy(alpha = HAIRLINE_ALPHA)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        Hairline(color = lineColor, modifier = Modifier.weight(1f))
        Text(
            text = stringResource(R.string.or_with_email),
            style = TextStyle(
                fontFamily = PlexMono,
                fontSize = 11.sp,
                letterSpacing = 0.5.sp,
                textAlign = TextAlign.Center
            ),
            color = atlasColors.textTertiary,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Hairline(color = lineColor, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun Hairline(color: Color, modifier: Modifier = Modifier) {
    Spacer(
        modifier = modifier
            .height(1.dp)
            .background(color)
    )
}

@Composable
private fun PasswordRequirementsRow(
    requirements: SignUpPasswordRequirements,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        PasswordRequirement(
            text = stringResource(R.string.password_requirement_length),
            met = requirements.hasMinLength
        )
        Spacer(Modifier.width(18.dp))
        PasswordRequirement(
            text = stringResource(R.string.password_requirement_number),
            met = requirements.hasNumber
        )
    }
}

@Composable
private fun PasswordRequirement(text: String, met: Boolean) {
    val atlasColors = LocalAtlasColors.current
    val color = if (met) atlasColors.statusSuccess else atlasColors.textSecondary
    val state = stringResource(
        if (met) R.string.password_requirement_met else R.string.password_requirement_not_met
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clearAndSetSemantics {
            contentDescription = text
            stateDescription = state
        }
    ) {
        RequirementIcon(met = met, color = color)
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = TextStyle(fontFamily = Inter, fontSize = 13.sp),
            color = color
        )
    }
}

/** Outlined circle, with a check mark when the requirement is met. */
@Composable
private fun RequirementIcon(met: Boolean, color: Color) {
    Canvas(Modifier.size(14.dp)) {
        val strokeWidth = 1.5.dp.toPx()
        drawCircle(
            color = color,
            radius = size.minDimension / 2 - strokeWidth / 2,
            style = Stroke(strokeWidth)
        )
        if (met) {
            val check = Path().apply {
                moveTo(size.width * 0.29f, size.height * 0.52f)
                lineTo(size.width * 0.44f, size.height * 0.66f)
                lineTo(size.width * 0.72f, size.height * 0.37f)
            }
            drawPath(
                path = check,
                color = color,
                style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
private fun SignInPrompt(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val atlasColors = LocalAtlasColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(
            text = stringResource(R.string.already_have_account_prompt),
            style = TextStyle(fontFamily = Inter, fontSize = 14.sp),
            color = atlasColors.textSecondary
        )
        Text(
            text = stringResource(R.string.sign_in_link),
            style = TextStyle(
                fontFamily = Inter,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                textDecoration = TextDecoration.Underline
            ),
            color = atlasColors.textPrimary,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

/**
 * Outlined Atlas field, 52 dp tall like the design. Material's OutlinedTextField pads the text by 16 dp
 * vertically (56 dp); this keeps its decoration, border and colours with a 14 dp padding. It still
 * grows with the font scale.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AtlasTextField(
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean,
    enabled: Boolean,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    modifier: Modifier = Modifier,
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
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            enabled = enabled,
            textStyle = FieldTextStyle.copy(color = textColor),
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
                    trailingIcon = trailingIcon,
                    colors = colors,
                    contentPadding = OutlinedTextFieldDefaults.contentPadding(
                        top = 14.dp,
                        bottom = 14.dp
                    ),
                    container = {
                        OutlinedTextFieldDefaults.Container(
                            enabled = enabled,
                            isError = isError,
                            interactionSource = interactionSource,
                            colors = colors,
                            shape = FieldShape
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
    unfocusedBorderColor = LocalAtlasColors.current.textPrimary.copy(alpha = HAIRLINE_ALPHA),
    focusedLabelColor = LocalAtlasColors.current.textPrimary,
    unfocusedLabelColor = LocalAtlasColors.current.textSecondary,
    cursorColor = LocalAtlasColors.current.travelVisited
)

/**
 * Preview state matching the design: valid email, an 8-letter password (first requirement met,
 * second not) and, optionally, focus on the password field.
 */
@Composable
private fun SignUpScreenContentDesignState(focusPassword: Boolean = true) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    if (focusPassword) {
        LaunchedEffect(Unit) {
            repeat(3) { focusManager.moveFocus(FocusDirection.Next) }
            // The design shows the focused field without the keyboard.
            repeat(3) { withFrameNanos { } }
            keyboardController?.hide()
        }
    }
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

@Preview(name = "Atlas sign up · light", showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun SignUpScreenContentPreviewLight() {
    WanderTrackTheme(darkTheme = false) {
        SignUpScreenContentDesignState()
    }
}

@Preview(
    name = "Atlas sign up · dark",
    showBackground = true,
    widthDp = 360,
    heightDp = 780,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SignUpScreenContentPreviewDark() {
    WanderTrackTheme(darkTheme = true) {
        SignUpScreenContentDesignState()
    }
}

@Preview(name = "Atlas sign up · invalid email", showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun SignUpScreenContentPreviewInvalidEmail() {
    WanderTrackTheme(darkTheme = false) {
        SignUpScreenContent(
            email = "not-an-email",
            password = "pass1",
            confirmPassword = "pass1",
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

@Preview(name = "Atlas sign up · large text", widthDp = 320, heightDp = 480, fontScale = 2f)
@Composable
private fun SignUpScreenContentPreviewLargeText() {
    WanderTrackTheme(darkTheme = false) {
        SignUpScreenContentDesignState(focusPassword = false)
    }
}
