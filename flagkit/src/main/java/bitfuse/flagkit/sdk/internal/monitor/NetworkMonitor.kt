package bitfuse.flagkit.sdk.internal.monitor

import kotlinx.coroutines.flow.Flow

internal interface NetworkMonitor {
    val isOnline: Flow<Boolean>
}
