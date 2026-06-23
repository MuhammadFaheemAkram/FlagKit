package bitfuse.flagkit.sdk.internal.repository

import bitfuse.flagkit.sdk.model.CacheStatus
import bitfuse.flagkit.sdk.model.FeatureFlag
import bitfuse.flagkit.sdk.model.RefreshState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/** Boundary implemented by the offline-first repository in Phase 3. */
internal interface FlagRepository {
    val flags: Flow<List<FeatureFlag>>
    val cacheStatus: Flow<CacheStatus>
    val refreshState: StateFlow<RefreshState>

    suspend fun getFlag(key: String): FeatureFlag?
    suspend fun getCacheStatus(): CacheStatus
    suspend fun refresh(): Result<Unit>
    suspend fun clearCache()
}
