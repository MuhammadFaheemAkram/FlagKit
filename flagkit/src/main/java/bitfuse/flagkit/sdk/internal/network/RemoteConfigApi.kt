package bitfuse.flagkit.sdk.internal.network

internal fun interface RemoteConfigApi {
    suspend fun fetchFlags(): List<FlagDto>
}
