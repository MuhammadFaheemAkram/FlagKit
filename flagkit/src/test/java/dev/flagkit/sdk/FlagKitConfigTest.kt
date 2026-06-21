package dev.flagkit.sdk

import dev.flagkit.sdk.api.FlagKitConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class FlagKitConfigTest {
    @Test
    fun `uses production-friendly defaults`() {
        val config = FlagKitConfig(apiKey = "demo_key")

        assertEquals(60, config.refreshIntervalMinutes)
        assertEquals(24, config.cacheExpirationHours)
        assertEquals(false, config.debugMode)
    }

    @Test
    fun `rejects a blank api key`() {
        assertThrows(IllegalArgumentException::class.java) {
            FlagKitConfig(apiKey = " ")
        }
    }
}
