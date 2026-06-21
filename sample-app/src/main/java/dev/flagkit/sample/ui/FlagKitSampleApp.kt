package dev.flagkit.sample.ui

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.flagkit.sample.ui.theme.FlagKitSampleTheme

private data class ShowcaseItem(
    val title: String,
    val description: String,
    val phase: String,
)

private val showcaseItems = listOf(
    ShowcaseItem("Home experience", "Boolean flag switches the home screen.", "Phase 3"),
    ShowcaseItem("Checkout", "Runtime flags select a checkout experience.", "Phase 3"),
    ShowcaseItem("Theme demo", "String flags choose an application theme.", "Phase 3"),
    ShowcaseItem("Discount demo", "Numeric flags tune a discount safely.", "Phase 3"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlagKitSampleApp() {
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
                        "The SDK foundation is connected. Live flag experiences arrive in later phases.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(showcaseItems) { item ->
                ShowcaseCard(item)
            }
            item {
                DebugDashboardPlaceholder()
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
