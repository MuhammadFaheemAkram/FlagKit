package bitfuse.flagkit.sdk.api

import java.util.concurrent.TimeUnit

/** Configuration used to initialize the FlagKit SDK. */
public data class FlagKitConfig(
    val apiKey: String,
    val refreshIntervalMinutes: Long = 60,
    val cacheExpirationHours: Long = 24,
    val debugMode: Boolean = false,
) {
    init {
        require(apiKey.isNotBlank()) { "apiKey must not be blank" }
        require(refreshIntervalMinutes > 0) { "refreshIntervalMinutes must be greater than zero" }
        require(cacheExpirationHours > 0) { "cacheExpirationHours must be greater than zero" }
        require(refreshIntervalMinutes <= TimeUnit.HOURS.toMinutes(cacheExpirationHours)) {
            "refreshIntervalMinutes must not exceed cacheExpirationHours"
        }
    }
}
