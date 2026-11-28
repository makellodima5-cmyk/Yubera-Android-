package com.yubera.app.features.news

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yubera.app.core.news.NewsRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CancellationException

@EntryPoint
@InstallIn(SingletonComponent::class)
interface NewsUpdateWorkerEntryPoint {
    fun newsRepository(): NewsRepository
}

class NewsUpdateWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val entry = EntryPointAccessors.fromApplication(
            applicationContext,
            NewsUpdateWorkerEntryPoint::class.java
        )
        return try {
            entry.newsRepository().refresh(force = false)
            Result.success()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
