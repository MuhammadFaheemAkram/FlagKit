package bitfuse.flagkit.sdk.internal.cache

import bitfuse.flagkit.sdk.internal.database.FlagDao
import bitfuse.flagkit.sdk.internal.mapper.toEntity
import bitfuse.flagkit.sdk.internal.mapper.toModel
import bitfuse.flagkit.sdk.internal.mapper.toTargetingRuleEntities
import bitfuse.flagkit.sdk.internal.util.SystemTimeProvider
import bitfuse.flagkit.sdk.internal.util.TimeProvider
import bitfuse.flagkit.sdk.model.CacheStatus
import bitfuse.flagkit.sdk.model.FeatureFlag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class RoomFlagCache(
    private val flagDao: FlagDao,
    private val cachePolicy: CachePolicy,
    private val timeProvider: TimeProvider = SystemTimeProvider,
) : FlagCache {
    private val entities = flagDao.observeAllWithRules()

    override val flags: Flow<List<FeatureFlag>> = entities
        .map { storedFlags -> storedFlags.map { it.toModel() } }
        .distinctUntilChanged()

    override val status: Flow<CacheStatus> = flags
        .map { cachedFlags ->
            cachePolicy.evaluate(cachedFlags, timeProvider.currentTimeMillis())
        }
        .distinctUntilChanged()

    override suspend fun getFlag(key: String): FeatureFlag? =
        flagDao.getByKeyWithRules(key)?.toModel()

    override suspend fun getFlags(): List<FeatureFlag> =
        flagDao.getAllWithRules().map { it.toModel() }

    override suspend fun getStatus(): CacheStatus =
        cachePolicy.evaluate(getFlags(), timeProvider.currentTimeMillis())

    override suspend fun replaceAll(flags: List<FeatureFlag>) {
        flagDao.replaceAll(
            flags = flags.map { it.toEntity() },
            rules = flags.flatMap { it.toTargetingRuleEntities() },
        )
    }

    override suspend fun clear() {
        flagDao.clear()
    }
}
