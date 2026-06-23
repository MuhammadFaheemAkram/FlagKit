package bitfuse.flagkit.sdk.internal.cache

import bitfuse.flagkit.sdk.model.CacheStatus
import bitfuse.flagkit.sdk.model.FeatureFlag
import kotlinx.coroutines.flow.Flow

internal interface FlagCache {
    val flags: Flow<List<FeatureFlag>>
    val status: Flow<CacheStatus>

    suspend fun getFlag(key: String): FeatureFlag?
    suspend fun getFlags(): List<FeatureFlag>
    suspend fun getStatus(): CacheStatus
    suspend fun replaceAll(flags: List<FeatureFlag>)
    suspend fun clear()
}
