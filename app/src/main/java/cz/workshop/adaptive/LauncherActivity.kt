package cz.workshop.adaptive

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.workshop.adaptive.compose.WorkshopTheme
import cz.workshop.adaptive.compose.listdetail.ListDetailActivity
import cz.workshop.adaptive.compose.mediaquery.MediaQueryActivity
import cz.workshop.adaptive.compose.navigationsuite.NavigationSuiteActivity
import cz.workshop.adaptive.compose.posture.PostureActivity
import cz.workshop.adaptive.compose.supportingpane.SupportingPaneActivity
import cz.workshop.adaptive.multiwindow.MultiWindowActivity
import cz.workshop.adaptive.views.embedding.SettingsActivity
import cz.workshop.adaptive.views.folding.FoldingFeatureActivity
import cz.workshop.adaptive.views.hybrid.HybridActivity
import cz.workshop.adaptive.views.listdetail.ListDetailFragmentActivity
import cz.workshop.adaptive.views.resources.ResourceQualifiersActivity

/** Jedna ukázka = jedna Activity v koncovém stavu. Pořadí odpovídá slidům. */
private class Demo(
    val number: Int,
    @StringRes val title: Int,
    @StringRes val description: Int,
    val activity: Class<out Activity>,
)

private val composeDemos = listOf(
    Demo(1, R.string.demo_navigation_suite, R.string.demo_navigation_suite_desc, NavigationSuiteActivity::class.java),
    Demo(2, R.string.demo_list_detail, R.string.demo_list_detail_desc, ListDetailActivity::class.java),
    Demo(3, R.string.demo_supporting_pane, R.string.demo_supporting_pane_desc, SupportingPaneActivity::class.java),
    Demo(4, R.string.demo_posture, R.string.demo_posture_desc, PostureActivity::class.java),
    Demo(5, R.string.demo_media_query, R.string.demo_media_query_desc, MediaQueryActivity::class.java),
)

private val viewsDemos = listOf(
    Demo(6, R.string.demo_resource_qualifiers, R.string.demo_resource_qualifiers_desc, ResourceQualifiersActivity::class.java),
    Demo(7, R.string.demo_sliding_pane, R.string.demo_sliding_pane_desc, ListDetailFragmentActivity::class.java),
    Demo(8, R.string.demo_folding_feature, R.string.demo_folding_feature_desc, FoldingFeatureActivity::class.java),
    Demo(9, R.string.demo_activity_embedding, R.string.demo_activity_embedding_desc, SettingsActivity::class.java),
    Demo(10, R.string.demo_hybrid, R.string.demo_hybrid_desc, HybridActivity::class.java),
)

private val multiWindowDemos = listOf(
    Demo(11, R.string.demo_multi_window, R.string.demo_multi_window_desc, MultiWindowActivity::class.java),
)

class LauncherActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkshopTheme {
                Launcher()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Launcher() {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.launcher_title)) }) },
    ) { padding ->
        // I rozcestník je adaptivní: sloupců je tolik, kolik se jich vejde (min. 320dp).
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 320.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(padding),
        ) {
            section(R.string.launcher_compose, composeDemos)
            section(R.string.launcher_views, viewsDemos)
            section(R.string.launcher_multiwindow, multiWindowDemos)
        }
    }
}

private fun androidx.compose.foundation.lazy.grid.LazyGridScope.section(@StringRes title: Int, demos: List<Demo>) {
    item(span = { GridItemSpan(maxLineSpan) }) {
        Text(
            stringResource(title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 8.dp, start = 4.dp),
        )
    }
    items(demos, key = { it.number }) { demo -> DemoCard(demo) }
}

@Composable
private fun DemoCard(demo: Demo) {
    val context = LocalContext.current
    Card(onClick = { context.startActivity(Intent(context, demo.activity)) }) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            leadingContent = { Text("${demo.number}", style = MaterialTheme.typography.headlineSmall) },
            supportingContent = { Text(stringResource(demo.description)) },
        ) {
            Text(stringResource(demo.title))
        }
    }
}
