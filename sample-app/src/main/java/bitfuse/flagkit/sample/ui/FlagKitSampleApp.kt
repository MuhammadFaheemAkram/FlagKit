package bitfuse.flagkit.sample.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import bitfuse.flagkit.sample.ui.theme.FlagKitSampleTheme
import bitfuse.flagkit.sdk.FlagKit
import bitfuse.flagkit.sdk.model.EvaluationContext

private data class ShowcaseItem(
    val title: String,
    val description: String,
    val phase: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlagKitSampleApp() {
    val flags by FlagKit.flags.collectAsState()
    val demoContext = EvaluationContext(
        userId = "sample-user-5",
        country = "PK",
        appVersion = "2.1",
    )
    val showcaseItems = listOf(
        ShowcaseItem(
            title = "Home experience",
            description = if (FlagKit.isEnabled("new_home_screen")) {
                "New home enabled"
            } else {
                "Classic home"
            },
            phase = "Boolean flag",
        ),
        ShowcaseItem(
            title = "Checkout",
            description = if (FlagKit.isEnabled("new_checkout", demoContext)) {
                "New checkout for ${demoContext.userId}"
            } else {
                "Classic checkout for ${demoContext.userId}"
            },
            phase = "25% stable rollout",
        ),
        ShowcaseItem(
            title = "Pakistan home banner",
            description = if (FlagKit.isEnabled("pk_home_banner", demoContext)) {
                "Target matched"
            } else {
                "Target not matched"
            },
            phase = "Country = PK",
        ),
        ShowcaseItem(
            title = "Version 2 feed",
            description = if (FlagKit.isEnabled("version_two_feed", demoContext)) {
                "Enabled on ${demoContext.appVersion}"
            } else {
                "Requires app version 2.0"
            },
            phase = "AppVersion >= 2.0",
        ),
        ShowcaseItem(
            title = "Theme demo",
            description = FlagKit.getString("home_theme", defaultValue = "classic"),
            phase = "String flag",
        ),
        ShowcaseItem(
            title = "Feed page size",
            description = "${FlagKit.getInt("feed_page_size", defaultValue = 20)} items",
            phase = "Integer flag",
        ),
        ShowcaseItem(
            title = "Discount demo",
            description = "${FlagKit.getDouble("discount_percentage", defaultValue = 0.0)}%",
            phase = "Double flag",
        ),
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("FlagKit Sample") }) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Feature showcase", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${flags.size} live flags from the offline-first SDK pipeline.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(showcaseItems) { item ->
                ShowcaseCard(item)
            }
            item {
                DebugDashboard()
            }
        }
    }
}

@Composable
private fun ShowcaseCard(item: ShowcaseItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(item.title, style = MaterialTheme.typography.titleMedium)
            Text(item.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(item.phase, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FlagKitSamplePreview() {
    FlagKitSampleTheme { FlagKitSampleApp() }
}
