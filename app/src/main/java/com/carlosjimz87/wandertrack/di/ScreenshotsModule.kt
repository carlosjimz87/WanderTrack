package com.carlosjimz87.wandertrack.di

import com.carlosjimz87.wandertrack.data.repo.ScreenshotFirestoreRepository
import com.carlosjimz87.wandertrack.domain.repo.FirestoreRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val screenshotsModule = module {
    single<FirestoreRepository> { ScreenshotFirestoreRepository(androidContext()) }
}
