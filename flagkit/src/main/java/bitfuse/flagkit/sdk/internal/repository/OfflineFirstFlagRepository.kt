package bitfuse.flagkit.sdk.internal.repository

import bitfuse.flagkit.sdk.internal.cache.FlagCache
import bitfuse.flagkit.sdk.internal.mapper.toFeatureFlag
import bitfuse.flagkit.sdk.internal.monitor.NetworkMonitor
import bitfuse.flagkit.sdk.internal.network.RemoteConfigApi
import bitfuse.flagkit.sdk.internal.util.SystemTimeProvider
import bitfuse.flagkit.sdk.internal.util.TimeProvider
import bitfuse.flagkit.sdk.model.CacheStatus
import bitfuse.flagkit.sdk.model.FeatureFlag
import bitfuse.flagkit.sdk.model.RefreshState
import java.util.concurrent.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class OfflineFirstFlagRepository(
    private val cache: FlagCache,
    private val remoteConfigApi: RemoteConfigApi,
    private val networkMonitor: NetworkMonitor,
    private val timeProvider: TimeProvider = SystemTimeProvider,
) : FlagRepository {
    override val flags: Flow<List<FeatureFlag>> = cache.flags
    override val cacheStatus: Flow<CacheStatus> = cache.status

    private val mutableRefreshState = MutableStateFlow<RefreshState>(RefreshState.Idle)
    override val refreshState: StateFlow<RefreshState> = mutableRefreshState.asStateFlow()

    private val refreshMutex = Mutex()

    override suspend fun getFlag(key: String): FeatureFlag? = cache.getFlag(key)

    override suspend fun getCacheStatus(): CacheStatus = cache.getStatus()

    override suspend fun refresh(): Result<Unit> = refreshMutex.withLock {
        mutableRefreshState.value = RefreshState.Refreshing

        try {
            if (!networkMonitor.isOnline.first()) {
                val hasCachedFlags = cache.getFlags().isNotEmpty()
                val error = IllegalStateException(OFFLINE_MESSAGE)
                mutableRefreshState.value = RefreshState.Failed(
                    message = OFFLINE_MESSAGE,
                    hasCachedFlags = hasCachedFlags,
                )
                return@withLock Result.failure(error)
            }
            val remoteFlags = remoteConfigApi.fetchFlags()
            val fetchedAt = timeProvider.currentTimeMillis()
            require(remoteFlags.map { it.key }.distinct().size == remoteFlags.size) {
                "Remote configuration contains duplicate flag keys"
            }
            val mappedFlags = remoteFlags.map { it.toFeatureFlag(lastUpdated = fetchedAt) }

            cache.replaceAll(mappedFlags)
            mutableRefreshState.value = RefreshState.Succeeded(
                flagCount = mappedFlags.size,
                completedAt = fetchedAt,
            )
            Result.success(Unit)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            val hasCachedFlags = cache.getFlags().isNotEmpty()
            mutableRefreshState.value = RefreshState.Failed(
                message = error.message ?: error::class.java.simpleName,
                hasCachedFlags = hasCachedFlags,
            )
            Result.failure(error)
        }
    }

    override suspend fun clearCache() {
        cache.clear()
    }

    private companion object {
        const val OFFLINE_MESSAGE: String = "Network is offline"
    }
}
