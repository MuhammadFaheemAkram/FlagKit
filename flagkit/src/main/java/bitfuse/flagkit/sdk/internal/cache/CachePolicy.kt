package bitfuse.flagkit.sdk.internal.cache

import bitfuse.flagkit.sdk.api.FlagKitConfig
import bitfuse.flagkit.sdk.model.CacheStatus
import bitfuse.flagkit.sdk.model.FeatureFlag
import java.util.concurrent.TimeUnit

internal class CachePolicy(
    private val refreshAfterMillis: Long,
    private val expireAfterMillis: Long,
) {
    init {
        require(refreshAfterMillis > 0) { "refreshAfterMillis must be greater than zero" }
        require(expireAfterMillis >= refreshAfterMillis) {
            "expireAfterMillis must be greater than or equal to refreshAfterMillis"
        }
    }

    fun evaluate(flags: List<FeatureFlag>, nowMillis: Long): CacheStatus {
        if (flags.isEmpty()) return CacheStatus.EMPTY

        val oldestUpdate = flags.minOf(FeatureFlag::lastUpdated)
        val ageMillis = (nowMillis - oldestUpdate).coerceAtLeast(0)

        return when {
            ageMillis < refreshAfterMillis -> CacheStatus.FRESH
            ageMillis < expireAfterMillis -> CacheStatus.STALE
            else -> CacheStatus.EXPIRED
        }
    }

    companion object {
        fun from(config: FlagKitConfig): CachePolicy = CachePolicy(
            refreshAfterMillis = TimeUnit.MINUTES.toMillis(config.refreshIntervalMinutes),
            expireAfterMillis = TimeUnit.HOURS.toMillis(config.cacheExpirationHours),
        )
    }
}
