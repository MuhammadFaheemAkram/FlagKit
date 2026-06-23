package bitfuse.flagkit.sdk.internal.scheduler

import bitfuse.flagkit.sdk.internal.monitor.NetworkMonitor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

internal class AutoRefreshScheduler(
    private val scope: CoroutineScope,
    private val networkMonitor: NetworkMonitor,
    private val intervalMillis: Long,
    private val onOnline: suspend () -> Unit,
    private val onInterval: suspend () -> Unit,
) {
    init {
        require(intervalMillis > 0) { "intervalMillis must be greater than zero" }
    }

    private var job: Job? = null

    fun start() {
        if (job != null) return
        job = scope.launch {
            networkMonitor.isOnline
                .distinctUntilChanged()
                .collectLatest { isOnline ->
                    if (!isOnline) return@collectLatest

                    onOnline()
                    while (isActive) {
                        delay(intervalMillis)
                        onInterval()
                    }
                }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }
}
