package dev.flagkit.sample.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.flagkit.sdk.FlagKit
import dev.flagkit.sdk.model.RefreshState

/** Lightweight shell for the interactive SDK dashboard delivered in Phase 5. */
@Composable
internal fun DebugDashboardPlaceholder() {
    val flags by FlagKit.flags.collectAsState()
    val cacheStatus by FlagKit.cacheStatus.collectAsState()
    val refreshState by FlagKit.refreshState.collectAsState()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Debug dashboard", style = MaterialTheme.typography.titleLarge)
            Text("Interactive cache, refresh, and flag diagnostics arrive in Phase 5.")
            DashboardRow("SDK", if (FlagKit.isInitialized()) "Initialized" else "Stopped")
            DashboardRow("Flags", flags.size.toString())
            DashboardRow("Rollouts", flags.count { it.rolloutPercentage != null }.toString())
            DashboardRow("Target rules", flags.sumOf { it.targetingRules.size }.toString())
            DashboardRow("Cache", cacheStatus.name)
            DashboardRow("Refresh", refreshState.label())
        }
    }
}

private fun RefreshState.label(): String = when (this) {
    RefreshState.Idle -> "Idle"
    RefreshState.Refreshing -> "Refreshing"
    is RefreshState.Succeeded -> "Success ($flagCount)"
    is RefreshState.Failed -> "Failed"
}

@Composable
private fun DashboardRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
