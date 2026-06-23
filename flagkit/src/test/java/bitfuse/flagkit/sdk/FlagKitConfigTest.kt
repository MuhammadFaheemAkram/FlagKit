package bitfuse.flagkit.sdk

import bitfuse.flagkit.sdk.api.FlagKitConfig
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

    @Test
    fun `rejects refresh interval longer than cache expiration`() {
        assertThrows(IllegalArgumentException::class.java) {
            FlagKitConfig(
                apiKey = "demo_key",
                refreshIntervalMinutes = 121,
                cacheExpirationHours = 2,
            )
        }
    }
}
