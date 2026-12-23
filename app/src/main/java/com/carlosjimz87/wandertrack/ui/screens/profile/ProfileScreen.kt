package com.carlosjimz87.wandertrack.ui.screens.profile

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.common.SetBottomBarColor
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.composables.profile.DestructiveActionDialog
import com.carlosjimz87.wandertrack.ui.composables.profile.ProfileScreenContent
import com.carlosjimz87.wandertrack.ui.preview.PreviewData
import com.carlosjimz87.wandertrack.ui.screens.auth.viewmodel.AuthViewModel
import com.carlosjimz87.wandertrack.ui.screens.profile.state.toScreenUiState
import com.carlosjimz87.wandertrack.ui.screens.profile.viewmodel.ProfileViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel = koinViewModel(),
    profileViewModel: ProfileViewModel = koinViewModel(),
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val user by authViewModel.authState.collectAsState()
    val uiState by authViewModel.authUiState.collectAsState()
    val profile = profileViewModel.profileState.toScreenUiState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    context.SetBottomBarColor()
    BackHandler(onBack = onBack)

    LaunchedEffect(user?.uid) {
        if (user != null) {
            profileViewModel.loadProfile()
        }
    }

    LaunchedEffect(user) {
        if (user == null) {
            onLogout()
        }
    }

    LaunchedEffect(uiState.isAccountDeleted) {
        if (uiState.isAccountDeleted) {
            authViewModel.clearUiState()
            onLogout()
            Toast.makeText(
                context,
                context.getString(R.string.account_deleted_successfully),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
        }
    }

    ProfileScreenContent(
        profile = profile,
        isLoading = profileViewModel.isLoading,
        onBack = onBack,
        onEditProfile = { /* TODO Edit */ },
        onLogout = {
            authViewModel.logout()
            authViewModel.clearUiState()
        },
        onDeleteAccountClick = { showDeleteDialog = true }
    )

    if (showDeleteDialog) {
        DestructiveActionDialog(
            onConfirm = {
                showDeleteDialog = false
                authViewModel.deleteAccount()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

/** Preview host for [ProfileScreen]; profile values never come from Firestore or a remote avatar. */
@Preview(name = "ProfileScreen · traveler", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
internal fun ProfileScreenPreview() {
    WanderTrackTheme {
        ProfileScreenContent(
            profile = PreviewData.profile,
            onBack = {},
            onEditProfile = {},
            onLogout = {},
            onDeleteAccountClick = {},
        )
    }
}

@Preview(name = "ProfileScreen · new traveler", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ProfileScreenEmptyPreview() {
    WanderTrackTheme {
        ProfileScreenContent(
            profile = com.carlosjimz87.wandertrack.ui.screens.profile.state.ProfileScreenUiState(username = "New traveler"),
            onBack = {},
            onEditProfile = {},
            onLogout = {},
            onDeleteAccountClick = {},
        )
    }
}
