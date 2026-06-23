package bitfuse.flagkit.sdk.internal.monitor

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class FakeNetworkMonitor(
    initialIsOnline: Boolean = true,
) : NetworkMonitor {
    private val mutableIsOnline = MutableStateFlow(initialIsOnline)
    override val isOnline: StateFlow<Boolean> = mutableIsOnline.asStateFlow()

    fun setOnline(isOnline: Boolean) {
        mutableIsOnline.value = isOnline
    }
}
