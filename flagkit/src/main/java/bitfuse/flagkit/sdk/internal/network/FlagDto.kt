package bitfuse.flagkit.sdk.internal.network

import bitfuse.flagkit.sdk.model.FlagType
import bitfuse.flagkit.sdk.model.TargetingRule

/** Transport model kept separate so Retrofit can replace the fake API later. */
internal data class FlagDto(
    val key: String,
    val value: String,
    val type: FlagType,
    val rolloutPercentage: Int? = null,
    val targetingRules: List<TargetingRule> = emptyList(),
) {
    init {
        require(rolloutPercentage == null || rolloutPercentage in 0..100) {
            "rolloutPercentage must be between 0 and 100"
        }
    }
}
