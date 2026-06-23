package bitfuse.flagkit.sdk.model

/** A single targeting predicate. All rules on a flag must match. */
public data class TargetingRule(
    val attribute: TargetAttribute,
    val operator: TargetingOperator,
    val value: String,
) {
    init {
        require(value.isNotBlank()) { "Targeting rule value must not be blank" }
        require(
            operator != TargetingOperator.VERSION_GREATER_THAN_OR_EQUAL ||
                attribute == TargetAttribute.APP_VERSION,
        ) { "VERSION_GREATER_THAN_OR_EQUAL requires APP_VERSION" }
        require(
            operator != TargetingOperator.ENDS_WITH || attribute == TargetAttribute.USER_ID,
        ) { "ENDS_WITH requires USER_ID" }
    }
}
