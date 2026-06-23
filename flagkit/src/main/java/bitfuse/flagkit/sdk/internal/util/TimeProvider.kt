package bitfuse.flagkit.sdk.internal.util

internal fun interface TimeProvider {
    fun currentTimeMillis(): Long
}

internal object SystemTimeProvider : TimeProvider {
    override fun currentTimeMillis(): Long = System.currentTimeMillis()
}
