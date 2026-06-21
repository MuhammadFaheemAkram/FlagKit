package dev.flagkit.sdk.internal.runtime

import android.content.Context
import dev.flagkit.sdk.api.FlagKitConfig
import dev.flagkit.sdk.internal.cache.CachePolicy
import dev.flagkit.sdk.internal.cache.RoomFlagCache
import dev.flagkit.sdk.internal.database.FlagDatabase
import dev.flagkit.sdk.internal.network.FakeRemoteConfigApi
import dev.flagkit.sdk.internal.repository.FlagRepository
import dev.flagkit.sdk.internal.repository.OfflineFirstFlagRepository
import dev.flagkit.sdk.model.CacheStatus
import dev.flagkit.sdk.model.FeatureFlag
import dev.flagkit.sdk.model.RefreshState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

internal class FlagKitRuntime private constructor(
    val applicationContext: Context,
    val config: FlagKitConfig,
    private val database: FlagDatabase,
    private val repository: FlagRepository,
    private val scope: CoroutineScope,
) {
    fun start(
        onFlags: (List<FeatureFlag>) -> Unit,
        onCacheStatus: (CacheStatus) -> Unit,
        onRefreshState: (RefreshState) -> Unit,
    ) {
        scope.launch { repository.flags.collect(onFlags) }
        scope.launch { repository.cacheStatus.collect(onCacheStatus) }
        scope.launch { repository.refreshState.collect(onRefreshState) }
        scope.launch {
            if (repository.getCacheStatus() != CacheStatus.FRESH) {
                repository.refresh()
            }
        }
    }

    fun refresh() {
        scope.launch { repository.refresh() }
    }

    fun clearCache() {
        scope.launch { repository.clearCache() }
    }

    fun shutdown() {
        scope.cancel()
        database.close()
    }

    companion object {
        fun create(context: Context, config: FlagKitConfig): FlagKitRuntime {
            val applicationContext = context.applicationContext
            val database = FlagDatabase.create(applicationContext)
            val cache = RoomFlagCache(
                flagDao = database.flagDao(),
                cachePolicy = CachePolicy.from(config),
            )
            val repository = OfflineFirstFlagRepository(
                cache = cache,
                remoteConfigApi = FakeRemoteConfigApi(),
            )
            return FlagKitRuntime(
                applicationContext = applicationContext,
                config = config,
                database = database,
                repository = repository,
                scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
            )
        }
    }
}
