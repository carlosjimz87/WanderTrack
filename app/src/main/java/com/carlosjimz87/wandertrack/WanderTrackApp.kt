package com.carlosjimz87.wandertrack

import android.app.Application
import com.carlosjimz87.wandertrack.di.appModule
import com.carlosjimz87.wandertrack.di.authUseCaseModule
import com.carlosjimz87.wandertrack.di.firebaseModule
import com.carlosjimz87.wandertrack.di.screenshotsModule
import com.carlosjimz87.wandertrack.di.useCaseModule
import com.carlosjimz87.wandertrack.managers.StylesManager
import com.carlosjimz87.wandertrack.utils.Logger
import com.google.firebase.FirebaseApp
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin


class WanderTrackApp : Application(){
    override fun onCreate() {
        super.onCreate()
        if (!BuildConfig.SCREENSHOT_MODE) initializeFirebase()
        initializeKoin()
    }

    companion object {
        lateinit var instance: WanderTrackApp
            private set
    }

    private fun initializeKoin(){
        startKoin {
            androidContext(this@WanderTrackApp)
            allowOverride(true)
            val appModules = mutableListOf(appModule, firebaseModule, useCaseModule, authUseCaseModule)
            if (BuildConfig.SCREENSHOT_MODE) appModules += screenshotsModule
            modules(appModules)
        }
        get<StylesManager>().preloadStyles()
    }

    private fun initializeFirebase() {
        try {
            FirebaseApp.initializeApp(this)
           // FirebaseFirestore.setLoggingEnabled(true)
        } catch (e: Exception) {
            Logger.e("Error initializing Firebase [$e]")
        }
    }
}
