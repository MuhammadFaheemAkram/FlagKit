package dev.flagkit.sdk.internal.network

import dev.flagkit.sdk.model.FlagType
import java.io.IOException
import kotlinx.coroutines.delay

internal class FakeRemoteConfigApi(
    private val delayMillis: Long = DEFAULT_DELAY_MILLIS,
    private val shouldThrowError: Boolean = SHOULD_THROW_ERROR,
    private val flags: List<FlagDto> = DEFAULT_FLAGS,
) : RemoteConfigApi {
    init {
        require(delayMillis >= 0) { "delayMillis must not be negative" }
    }

    override suspend fun fetchFlags(): List<FlagDto> {
        delay(delayMillis)
        if (shouldThrowError) {
            throw IOException("Simulated remote configuration failure")
        }
        return flags.toList()
    }

    private companion object {
        const val DEFAULT_DELAY_MILLIS: Long = 400
        const val SHOULD_THROW_ERROR: Boolean = false

        val DEFAULT_FLAGS: List<FlagDto> = listOf(
            FlagDto("new_home_screen", "true", FlagType.BOOLEAN),
            FlagDto("new_checkout", "false", FlagType.BOOLEAN),
            FlagDto("home_theme", "modern", FlagType.STRING),
            FlagDto("feed_page_size", "30", FlagType.INT),
            FlagDto("discount_percentage", "15.5", FlagType.DOUBLE),
            FlagDto(
                key = "home_config",
                value = "{\"welcomeMessage\":\"Welcome to FlagKit\"}",
                type = FlagType.JSON,
            ),
        )
    }
}
