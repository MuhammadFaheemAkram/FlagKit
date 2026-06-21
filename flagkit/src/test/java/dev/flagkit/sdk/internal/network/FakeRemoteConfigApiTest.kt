package dev.flagkit.sdk.internal.network

import dev.flagkit.sdk.model.FlagType
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class FakeRemoteConfigApiTest {
    @Test
    fun `returns representative hardcoded flags`() = runTest {
        val flags = FakeRemoteConfigApi(delayMillis = 0).fetchFlags()

        assertEquals(6, flags.size)
        assertEquals(
            FlagDto("new_home_screen", "true", FlagType.BOOLEAN),
            flags.first(),
        )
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
