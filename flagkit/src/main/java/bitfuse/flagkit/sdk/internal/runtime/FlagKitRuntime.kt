package bitfuse.flagkit.sdk.internal.runtime

import android.content.Context
import bitfuse.flagkit.sdk.api.FlagKitConfig
import bitfuse.flagkit.sdk.internal.cache.CachePolicy
import bitfuse.flagkit.sdk.internal.cache.RoomFlagCache
import bitfuse.flagkit.sdk.internal.database.FlagDatabase
import bitfuse.flagkit.sdk.internal.monitor.FakeNetworkMonitor
import bitfuse.flagkit.sdk.internal.monitor.NetworkMonitor
import bitfuse.flagkit.sdk.internal.network.FakeRemoteConfigApi
import bitfuse.flagkit.sdk.internal.repository.FlagRepository
import bitfuse.flagkit.sdk.internal.repository.OfflineFirstFlagRepository
import bitfuse.flagkit.sdk.internal.scheduler.AutoRefreshScheduler
import bitfuse.flagkit.sdk.model.CacheStatus
import bitfuse.flagkit.sdk.model.FeatureFlag
import bitfuse.flagkit.sdk.model.RefreshState
import java.util.concurrent.TimeUnit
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
    private val networkMonitor: NetworkMonitor,
    private val scope: CoroutineScope,
    private val autoRefreshScheduler: AutoRefreshScheduler,
) {
    fun start(
        onFlags: (List<FeatureFlag>) -> Unit,
        onCacheStatus: (CacheStatus) -> Unit,
        onRefreshState: (RefreshState) -> Unit,
        onNetworkStatus: (Boolean) -> Unit,
    ) {
        scope.launch { repository.flags.collect(onFlags) }
        scope.launch { repository.cacheStatus.collect(onCacheStatus) }
        scope.launch { repository.refreshState.collect(onRefreshState) }
        scope.launch { networkMonitor.isOnline.collect(onNetworkStatus) }
        autoRefreshScheduler.start()
    }

    fun refresh() {
        scope.launch { repository.refresh() }
    }

    fun clearCache() {
        scope.launch { repository.clearCache() }
    }

    fun shutdown() {
        autoRefreshScheduler.stop()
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
            val networkMonitor = FakeNetworkMonitor(initialIsOnline = true)
            val repository = OfflineFirstFlagRepository(
                cache = cache,
                remoteConfigApi = FakeRemoteConfigApi(),
                networkMonitor = networkMonitor,
            )
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            val autoRefreshScheduler = AutoRefreshScheduler(
                scope = scope,
                networkMonitor = networkMonitor,
                intervalMillis = TimeUnit.MINUTES.toMillis(config.refreshIntervalMinutes),
                onOnline = {
                    if (repository.getCacheStatus() != CacheStatus.FRESH) {
                        repository.refresh()
                    }
                },
                onInterval = { repository.refresh() },
            )
            return FlagKitRuntime(
                applicationContext = applicationContext,
                config = config,
                database = database,
                repository = repository,
                networkMonitor = networkMonitor,
                scope = scope,
                autoRefreshScheduler = autoRefreshScheduler,
            )
        }
    }
}
