package com.yubera.app

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.yubera.app.BuildConfig
import com.yubera.app.features.catalog.CatalogUpdateScheduler
import com.yubera.app.features.library.LibrarySyncScheduler
import com.yubera.app.features.notifications.EpisodeNotificationScheduler
import com.yubera.app.features.updates.UpdateCheckScheduler
import com.yubera.app.features.news.NewsUpdateScheduler
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class YuberaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initializeFirebaseIfConfigured()
        CatalogUpdateScheduler.schedule(this)
        UpdateCheckScheduler.schedule(this)
        EpisodeNotificationScheduler.schedule(this)
        LibrarySyncScheduler.schedule(this)
        NewsUpdateScheduler.schedule(this)
    }

    private fun initializeFirebaseIfConfigured() {
        if (BuildConfig.FIREBASE_APP_ID.isBlank() || BuildConfig.FIREBASE_API_KEY.isBlank() ||
            BuildConfig.FIREBASE_PROJECT_ID.isBlank() || BuildConfig.FIREBASE_SENDER_ID.isBlank()
        ) return
        if (FirebaseApp.getApps(this).any { it.name == FirebaseApp.DEFAULT_APP_NAME }) return
        runCatching {
            FirebaseApp.initializeApp(
                this,
                FirebaseOptions.Builder()
                    .setApplicationId(BuildConfig.FIREBASE_APP_ID)
                    .setApiKey(BuildConfig.FIREBASE_API_KEY)
                    .setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
                    .setGcmSenderId(BuildConfig.FIREBASE_SENDER_ID)
                    .build()
            )
        }.onFailure { error ->
            android.util.Log.e("YuberaFirebase", "Firebase Messaging configuration is invalid.", error)
        }
    }
}
