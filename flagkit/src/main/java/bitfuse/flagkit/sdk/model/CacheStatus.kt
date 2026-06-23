package bitfuse.flagkit.sdk.model

/** Describes whether locally persisted flags should be refreshed or discarded. */
public enum class CacheStatus {
    FRESH,
    STALE,
    EXPIRED,
    EMPTY,
}
