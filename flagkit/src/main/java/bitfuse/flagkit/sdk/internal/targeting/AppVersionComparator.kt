package bitfuse.flagkit.sdk.internal.targeting

internal object AppVersionComparator {
    fun isGreaterThanOrEqual(actual: String, required: String): Boolean {
        val actualParts = parse(actual) ?: return false
        val requiredParts = parse(required) ?: return false
        val size = maxOf(actualParts.size, requiredParts.size)

        for (index in 0 until size) {
            val actualPart = actualParts.getOrElse(index) { 0 }
            val requiredPart = requiredParts.getOrElse(index) { 0 }
            if (actualPart != requiredPart) return actualPart > requiredPart
        }
        return true
    }

    private fun parse(version: String): List<Int>? {
        if (version.isBlank()) return null
        return version.split('.').map { part ->
            if (part.isEmpty() || part.any { !it.isDigit() }) return null
            part.toIntOrNull() ?: return null
        }
    }
}
