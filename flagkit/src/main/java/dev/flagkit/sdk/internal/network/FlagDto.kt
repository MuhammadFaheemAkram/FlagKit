package dev.flagkit.sdk.internal.network

import dev.flagkit.sdk.model.FlagType

/** Transport model kept separate so Retrofit can replace the fake API later. */
internal data class FlagDto(
    val key: String,
    val value: String,
    val type: FlagType,
)
