package bitfuse.flagkit.sdk.model

/** User and device attributes available during contextual flag evaluation. */
public data class EvaluationContext(
    val userId: String? = null,
    val country: String? = null,
    val appVersion: String? = null,
) {
    init {
        require(userId == null || userId.isNotBlank()) { "userId must not be blank" }
        require(country == null || country.isNotBlank()) { "country must not be blank" }
        require(appVersion == null || appVersion.isNotBlank()) { "appVersion must not be blank" }
    }
}
