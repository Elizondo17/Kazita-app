package com.example.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.model.KazitaRole
import com.example.data.repository.KazitaFirestoreRepository
import com.example.data.repository.KazitaLocalSandboxStore
import java.util.concurrent.TimeUnit

class KazitaExpiryCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val localStore = KazitaLocalSandboxStore(applicationContext)
        val (savedEmail, savedRoleRaw, savedStoreId) = localStore.loadLastNotificationSession()
        val role = KazitaRole.entries.firstOrNull { it.name == savedRoleRaw } ?: return Result.success()
        if (role == KazitaRole.SELLER) return Result.success()

        val isSuperuser = role == KazitaRole.SUPERUSER
        val stores = if (localStore.isLastNotificationSessionCloud() && savedEmail.isNotBlank()) {
            val cloudRepo = KazitaFirestoreRepository(applicationContext)
            val remote = if (cloudRepo.isFirebaseAvailable() && cloudRepo.currentFirebaseUser() != null) {
                cloudRepo.fetchAuthorizedStoresOnce(isSuperuser = isSuperuser, userEmail = savedEmail)
            } else emptyList()
            remote.ifEmpty { localStore.loadSnapshot().stores }
        } else {
            localStore.loadSnapshot().stores
        }

        val warnings = KazitaNotificationHelper.collectExpiryWarningsForSession(
            stores = stores,
            role = role,
            activeStoreId = savedStoreId,
            nowMs = System.currentTimeMillis()
        )
        KazitaNotificationHelper.dispatchExpiryWarnings(
            context = applicationContext,
            localStore = localStore,
            warnings = warnings,
            isSuperuser = isSuperuser
        )
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "kazita_store_expiry_check_periodic"

        fun schedule(context: Context) {
            runCatching {
                val appCtx = context.applicationContext
                if (!WorkManager.isInitialized()) {
                    WorkManager.initialize(
                        appCtx,
                        androidx.work.Configuration.Builder().build()
                    )
                }
                val request = PeriodicWorkRequestBuilder<KazitaExpiryCheckWorker>(
                    repeatInterval = 6,
                    repeatIntervalTimeUnit = TimeUnit.HOURS
                ).build()
                WorkManager.getInstance(appCtx).enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
            }
        }
    }
}
