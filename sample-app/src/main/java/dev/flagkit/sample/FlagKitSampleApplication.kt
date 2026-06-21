package dev.flagkit.sample

import android.app.Application
import dev.flagkit.sdk.FlagKit
import dev.flagkit.sdk.api.FlagKitConfig

class FlagKitSampleApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FlagKit.initialize(
            context = this,
            config = FlagKitConfig(apiKey = "demo_key", debugMode = true),
        )
    }
}
