package com.carlosjimz87.wandertrack.ui.screens.profile.viewmodel

import com.carlosjimz87.wandertrack.fakes.FakeAuthRepositoryImpl
import com.carlosjimz87.wandertrack.fakes.FakeFirestoreRepositoryImpl
import com.carlosjimz87.wandertrack.fakes.FakeGetProfileDataUseCase
import com.carlosjimz87.wandertrack.domain.models.profile.ProfileData
import com.carlosjimz87.wandertrack.domain.models.profile.Achievement
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private lateinit var authRepo: FakeAuthRepositoryImpl
    private lateinit var firestoreRepo: FakeFirestoreRepositoryImpl
    private lateinit var getProfileDataUseCase: FakeGetProfileDataUseCase
    private lateinit var viewModel: ProfileViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        authRepo = FakeAuthRepositoryImpl()
        firestoreRepo = FakeFirestoreRepositoryImpl()
        getProfileDataUseCase = FakeGetProfileDataUseCase(firestoreRepo, authRepo)
        viewModel = ProfileViewModel(getProfileDataUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is loading before the screen requests data`() {
        assertTrue(viewModel.isLoading)
    }

    @Test
    fun `loading lasts until the suspended request returns populated data`() = runTest {
        val response = CompletableDeferred<Unit>()
        val profile = ProfileData(
            username = "Traveler", countriesVisited = 13, citiesVisited = 21,
            continentsVisited = 4, worldPercent = 7,
            achievements = listOf(Achievement("🏁", "First country visited"))
        )
        getProfileDataUseCase.profileDataToReturn = profile
        getProfileDataUseCase.beforeReturn = { response.await() }

        viewModel.loadProfile()
        assertTrue(viewModel.isLoading)
        runCurrent()
        assertTrue(viewModel.isLoading)

        response.complete(Unit)
        advanceUntilIdle()

        assertFalse(viewModel.isLoading)
        assertEquals(profile, viewModel.profileState)
    }

    @Test
    fun `a loaded empty profile is not loading`() = runTest {
        val profile = ProfileData(username = "New traveler")
        getProfileDataUseCase.profileDataToReturn = profile

        viewModel.loadProfile()
        advanceUntilIdle()

        assertFalse(viewModel.isLoading)
        assertEquals(profile, viewModel.profileState)
        assertEquals(0, viewModel.profileState.countriesVisited)
        assertEquals(0, viewModel.profileState.citiesVisited)
        assertEquals(0, viewModel.profileState.continentsVisited)
        assertEquals(0, viewModel.profileState.worldPercent)
        assertTrue(viewModel.profileState.achievements.isEmpty())
    }

    @Test
    fun `reload keeps already loaded data visible until the next response`() = runTest {
        val first = ProfileData(username = "Traveler", countriesVisited = 1)
        getProfileDataUseCase.profileDataToReturn = first
        viewModel.loadProfile()
        advanceUntilIdle()
        assertFalse(viewModel.isLoading)

        val response = CompletableDeferred<Unit>()
        val updated = first.copy(countriesVisited = 2)
        getProfileDataUseCase.profileDataToReturn = updated
        getProfileDataUseCase.beforeReturn = { response.await() }
        viewModel.loadProfile()
        assertFalse(viewModel.isLoading)
        runCurrent()
        assertFalse(viewModel.isLoading)
        assertEquals(first, viewModel.profileState)

        response.complete(Unit)
        advanceUntilIdle()
        assertFalse(viewModel.isLoading)
        assertEquals(updated, viewModel.profileState)
    }

    @Test
    fun `a new load cancels the previous pending request`() = runTest {
        val response = CompletableDeferred<Unit>()
        var firstRequestCancelled = false
        getProfileDataUseCase.beforeReturn = {
            try {
                response.await()
            } finally {
                firstRequestCancelled = true
            }
        }
        viewModel.loadProfile()
        runCurrent()
        assertTrue(viewModel.isLoading)

        val latest = ProfileData(username = "Latest traveler", countriesVisited = 3)
        getProfileDataUseCase.profileDataToReturn = latest
        getProfileDataUseCase.beforeReturn = {}
        viewModel.loadProfile()
        advanceUntilIdle()

        assertTrue(firstRequestCancelled)
        assertFalse(viewModel.isLoading)
        assertEquals(latest, viewModel.profileState)
    }

    @Test
    fun `loadProfile loads user data and avatar`() = runTest {
        authRepo.seedLoggedUser()
        firestoreRepo.setFakeProfile(
            "uid", ProfileData(
                username = "Test User",
                avatarUrl = "https://fake.com/avatar.png"
            )
        )

        viewModel.loadProfile()
        advanceUntilIdle()

        assertEquals("Test User", viewModel.profileState.username)
        assertEquals("https://fake.com/avatar.png", viewModel.profileState.avatarUrl)
    }

    @Test
    fun `loadProfile formats username from Firestore`() = runTest {
        authRepo.seedLoggedUser()
        val rawUsername = "carlos.jimz_dev@domain.com"
        firestoreRepo.setFakeProfile(
            "uid",
            ProfileData(username = rawUsername)
        )
        viewModel.loadProfile()
        advanceUntilIdle()

        assertEquals("Carlos.jimz_...", viewModel.profileState.username)
    }

    @Test
    fun `loadProfile does nothing if user is null`() = runTest {
        authRepo.logout()
        viewModel.loadProfile()
        advanceUntilIdle()

        assertEquals("Guest", viewModel.profileState.username)
        assertNull(viewModel.profileState.avatarUrl)
    }
}
