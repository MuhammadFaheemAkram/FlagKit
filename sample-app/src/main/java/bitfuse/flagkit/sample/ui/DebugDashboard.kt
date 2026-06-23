package bitfuse.flagkit.sample.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import bitfuse.flagkit.sdk.FlagKit
import bitfuse.flagkit.sdk.model.FeatureFlag
import bitfuse.flagkit.sdk.model.RefreshState
import bitfuse.flagkit.sdk.model.TargetingRule
import java.text.DateFormat
import java.util.Date

@Composable
internal fun DebugDashboard() {
    val flags by FlagKit.flags.collectAsState()
    val cacheStatus by FlagKit.cacheStatus.collectAsState()
    val refreshState by FlagKit.refreshState.collectAsState()
    val isOnline by FlagKit.isOnline.collectAsState()
    val statistics by FlagKit.statistics.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("debug_dashboard"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Debug dashboard", style = MaterialTheme.typography.titleLarge)
            Text("Live SDK state, controls, rollout metadata, and targeting diagnostics.")
            DashboardRow("SDK", if (FlagKit.isInitialized()) "Initialized" else "Stopped")
            DashboardRow("Network", if (isOnline) "Online" else "Offline")
            DashboardRow("Flags", flags.size.toString())
            DashboardRow("Rollouts", flags.count { it.rolloutPercentage != null }.toString())
            DashboardRow("Target rules", flags.sumOf { it.targetingRules.size }.toString())
            DashboardRow("Cache", cacheStatus.name)
            DashboardRow("Refresh", refreshState.label())
            DashboardRow(
                "Last refresh",
                statistics.lastSuccessfulRefreshAt.formatTimestamp(),
            )
            DashboardRow("Evaluations", statistics.evaluationCount.toString())
            DashboardRow(
                "Refreshes",
                "${statistics.successfulRefreshCount} succeeded / " +
                    "${statistics.failedRefreshCount} failed",
            )
            DashboardRow("Cache clears", statistics.cacheClearCount.toString())

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = FlagKit::refresh,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("refresh_flags"),
                    enabled = isOnline && refreshState !is RefreshState.Refreshing,
                ) {
                    Text("Refresh")
                }
                OutlinedButton(
                    onClick = FlagKit::clearCache,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("clear_cache"),
                    enabled = flags.isNotEmpty(),
                ) {
                    Text("Clear cache")
                }
            }

            HorizontalDivider()
            Text("All flags", style = MaterialTheme.typography.titleMedium)

            if (flags.isEmpty()) {
                Text(
                    "No cached flags. Refresh while online to fetch configuration.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                flags.forEach { flag ->
                    FlagDetails(flag)
                }
            }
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
private fun FlagDetails(flag: FeatureFlag) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("flag_${flag.key}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(flag.key, style = MaterialTheme.typography.titleSmall)
            Text(
                "${flag.value} · ${flag.type.name}",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                "Source: ${flag.source.name} · Updated: ${flag.lastUpdated.formatTimestamp()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            flag.rolloutPercentage?.let { percentage ->
                Text(
                    "Rollout: $percentage%",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            flag.targetingRules.forEach { rule ->
                Text(
                    "Target: ${rule.label()}",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

private fun TargetingRule.label(): String =
    "${attribute.name} ${operator.name} $value"

private fun Long?.formatTimestamp(): String =
    this?.let { timestamp ->
        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM)
            .format(Date(timestamp))
    } ?: "Never"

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
