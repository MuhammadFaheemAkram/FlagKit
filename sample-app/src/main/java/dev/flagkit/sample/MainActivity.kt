package dev.flagkit.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.flagkit.sample.ui.FlagKitSampleApp
import dev.flagkit.sample.ui.theme.FlagKitSampleTheme
import dev.flagkit.sdk.FlagKit
import dev.flagkit.sdk.api.FlagKitConfig

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FlagKit.initialize(
            context = applicationContext,
            config = FlagKitConfig(apiKey = "demo_key", debugMode = true),
        )

        enableEdgeToEdge()
        setContent {
            FlagKitSampleTheme {
                FlagKitSampleApp()
            }
        }
    }

    override fun onDestroy() {
        FlagKit.shutdown()
        super.onDestroy()
    }
}
