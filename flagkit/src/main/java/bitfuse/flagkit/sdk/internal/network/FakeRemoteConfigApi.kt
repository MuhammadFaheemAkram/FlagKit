package bitfuse.flagkit.sdk.internal.network

import bitfuse.flagkit.sdk.model.FlagType
import bitfuse.flagkit.sdk.model.TargetAttribute
import bitfuse.flagkit.sdk.model.TargetingOperator
import bitfuse.flagkit.sdk.model.TargetingRule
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
            FlagDto(
                key = "new_checkout",
                value = "true",
                type = FlagType.BOOLEAN,
                rolloutPercentage = 25,
            ),
            FlagDto(
                key = "pk_home_banner",
                value = "true",
                type = FlagType.BOOLEAN,
                targetingRules = listOf(
                    TargetingRule(TargetAttribute.COUNTRY, TargetingOperator.EQUALS, "PK"),
                ),
            ),
            FlagDto(
                key = "version_two_feed",
                value = "true",
                type = FlagType.BOOLEAN,
                targetingRules = listOf(
                    TargetingRule(
                        TargetAttribute.APP_VERSION,
                        TargetingOperator.VERSION_GREATER_THAN_OR_EQUAL,
                        "2.0",
                    ),
                ),
            ),
            FlagDto(
                key = "suffix_experiment",
                value = "true",
                type = FlagType.BOOLEAN,
                targetingRules = listOf(
                    TargetingRule(TargetAttribute.USER_ID, TargetingOperator.ENDS_WITH, "5"),
                ),
            ),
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
