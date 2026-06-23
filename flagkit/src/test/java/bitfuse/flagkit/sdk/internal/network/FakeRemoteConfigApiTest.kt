package bitfuse.flagkit.sdk.internal.network

import bitfuse.flagkit.sdk.model.FlagType
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class FakeRemoteConfigApiTest {
    @Test
    fun `returns representative hardcoded flags`() = runTest {
        val flags = FakeRemoteConfigApi(delayMillis = 0).fetchFlags()

        assertEquals(9, flags.size)
        assertEquals(
            FlagDto("new_home_screen", "true", FlagType.BOOLEAN),
            flags.first(),
        )
        assertEquals(25, flags.first { it.key == "new_checkout" }.rolloutPercentage)
        assertEquals(1, flags.first { it.key == "pk_home_banner" }.targetingRules.size)
        assertEquals(FlagType.JSON, flags.last().type)
    }

    @Test
    fun `can simulate a remote failure`() {
        val api = FakeRemoteConfigApi(delayMillis = 0, shouldThrowError = true)

        assertThrows(IOException::class.java) {
            runTest { api.fetchFlags() }
        }
    }
}
