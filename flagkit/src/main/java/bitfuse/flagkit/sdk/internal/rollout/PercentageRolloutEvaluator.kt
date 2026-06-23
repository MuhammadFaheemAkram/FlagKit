package bitfuse.flagkit.sdk.internal.rollout

import java.nio.charset.StandardCharsets
import java.security.MessageDigest

internal class PercentageRolloutEvaluator {
    fun isIncluded(flagKey: String, userId: String, percentage: Int): Boolean {
        require(flagKey.isNotBlank()) { "flagKey must not be blank" }
        require(userId.isNotBlank()) { "userId must not be blank" }
        require(percentage in 0..100) { "percentage must be between 0 and 100" }

        return when (percentage) {
            0 -> false
            100 -> true
            else -> bucket(flagKey, userId) < percentage * BUCKETS_PER_PERCENT
        }
    }

    internal fun bucket(flagKey: String, userId: String): Int {
        val bytes = MessageDigest.getInstance(HASH_ALGORITHM)
            .digest("$flagKey:$userId".toByteArray(StandardCharsets.UTF_8))
        val unsignedPrefix =
            ((bytes[0].toLong() and 0xff) shl 24) or
                ((bytes[1].toLong() and 0xff) shl 16) or
                ((bytes[2].toLong() and 0xff) shl 8) or
                (bytes[3].toLong() and 0xff)
        return (unsignedPrefix % TOTAL_BUCKETS).toInt()
    }

    private companion object {
        const val HASH_ALGORITHM: String = "SHA-256"
        const val TOTAL_BUCKETS: Int = 10_000
        const val BUCKETS_PER_PERCENT: Int = 100
    }
}
