package bitfuse.flagkit.sdk.model

/** Observable state of the most recent remote configuration refresh. */
public sealed interface RefreshState {
    public data object Idle : RefreshState

    public data object Refreshing : RefreshState

    public data class Succeeded(
        val flagCount: Int,
        val completedAt: Long,
    ) : RefreshState

    public data class Failed(
        val message: String,
        val hasCachedFlags: Boolean,
    ) : RefreshState
}
