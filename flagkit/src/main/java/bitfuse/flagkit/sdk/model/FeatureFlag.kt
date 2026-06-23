package bitfuse.flagkit.sdk.model

/** Immutable value exposed by the public SDK API. */
public data class FeatureFlag(
    val key: String,
    val value: String,
    val type: FlagType,
    val source: FlagSource,
    val lastUpdated: Long,
    val rolloutPercentage: Int? = null,
    val targetingRules: List<TargetingRule> = emptyList(),
) {
    init {
        require(rolloutPercentage == null || rolloutPercentage in 0..100) {
            "rolloutPercentage must be between 0 and 100"
        }
    }
}
