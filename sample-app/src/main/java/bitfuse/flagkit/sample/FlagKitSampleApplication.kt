package bitfuse.flagkit.sample

import android.app.Application
import bitfuse.flagkit.sdk.FlagKit
import bitfuse.flagkit.sdk.api.FlagKitConfig

class FlagKitSampleApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FlagKit.initialize(
            context = this,
            config = FlagKitConfig(apiKey = "demo_key", debugMode = true),
        )
    }
}
