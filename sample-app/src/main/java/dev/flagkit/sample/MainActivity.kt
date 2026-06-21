package dev.flagkit.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.flagkit.sample.ui.FlagKitSampleApp
import dev.flagkit.sample.ui.theme.FlagKitSampleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FlagKitSampleTheme {
                FlagKitSampleApp()
            }
        }
    }
}
