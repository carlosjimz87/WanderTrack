package com.carlosjimz87.wandertrack.data.repo

import com.carlosjimz87.wandertrack.managers.LocalDataManager
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.*
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/** Verifies the production adapter uses one commit, never delete-then-recreate for Keep. */
class AtomicCountryVisitsTest {
    private val database = mockk<FirebaseFirestore>()
    private val users = mockk<CollectionReference>()
    private val user = mockk<DocumentReference>()
    private val cityCollection = mockk<CollectionReference>()
    private val city = mockk<DocumentReference>()
    private val snapshot = mockk<DocumentSnapshot>()
    private val citySnapshot = mockk<QuerySnapshot>()
    private val batch = mockk<WriteBatch>(relaxed = true)
    private val localData = mockk<LocalDataManager>()
    private lateinit var repository: FirestoreRepositoryImpl

    @Before
    fun setup() {
        every { database.collection(any()) } returns users
        every { users.document("user") } returns user
        every { user.get() } returns Tasks.forResult(snapshot)
        every { snapshot.exists() } returns true
        every { snapshot.get("visited_countries") } returns emptyList<String>()
        every { user.collection("visited_cities") } returns cityCollection
        every { cityCollection.document("GB") } returns city
        every { cityCollection.get() } returns Tasks.forResult(citySnapshot)
        every { citySnapshot.documents } returns emptyList()
        every { citySnapshot.iterator() } answers { emptyList<QueryDocumentSnapshot>().toMutableList().iterator() }
        every { localData.preloadedCountries } returns emptyList()
        every { user.set(any(), any<SetOptions>()) } returns Tasks.forResult(null)
        every { database.batch() } returns batch
        every { batch.commit() } returns Tasks.forResult(null)
        repository = FirestoreRepositoryImpl(database, localData)
    }

    @Test
    fun `keep changes country in batch without touching city document`() = runTest {
        repository.updateCountryAndCities("user", "GB", false, null)
        verify(exactly = 1) { batch.update(user, "visited_countries", any<FieldValue>()) }
        verify(exactly = 0) { batch.delete(any()) }
        verify(exactly = 0) { batch.set(any(), any()) }
        verify(exactly = 1) { batch.commit() }
    }

    @Test
    fun `remove clears cities in same commit as country flag`() = runTest {
        repository.updateCountryAndCities("user", "GB", false, emptySet())
        verifyOrder {
            batch.update(user, "visited_countries", any<FieldValue>())
            batch.delete(city)
            batch.commit()
        }
        verify(exactly = 1) { batch.commit() }
        verify(exactly = 0) { city.delete() }
    }

    @Test
    fun `undo restores cities and country in one commit`() = runTest {
        repository.updateCountryAndCities("user", "GB", true, setOf("London", "Portsmouth"))
        verifyOrder {
            batch.update(user, "visited_countries", any<FieldValue>())
            batch.set(city, mapOf("cities" to listOf("London", "Portsmouth")))
            batch.commit()
        }
        verify(exactly = 1) { batch.commit() }
    }

    @Test
    fun `failed commit propagates without publishing new stats`() = runTest {
        val error = IllegalStateException("commit rejected")
        every { batch.commit() } returns Tasks.forException(error)
        val actual = runCatching { repository.updateCountryAndCities("user", "GB", false, emptySet()) }.exceptionOrNull()
        assertSame(error, actual)
        verify(exactly = 0) { user.set(any(), any<SetOptions>()) }
    }
}
