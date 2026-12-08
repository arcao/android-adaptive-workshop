package cz.workshop.adaptive.multiwindow

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.window.layout.WindowMetricsCalculator
import cz.workshop.adaptive.R
import cz.workshop.adaptive.compose.WorkshopTheme
import cz.workshop.adaptive.data.PlaceRepository

private const val URL = "https://developer.android.com/develop/ui/views/layout/support-multi-window-mode"

/**
 * Ukázka 11: otevření obsahu do dalšího okna.
 *
 * Tři varianty od "nejvíc systémové" po "nejvíc naše":
 * 1. Prohlížeč vedle: běžný ACTION_VIEW + FLAG_ACTIVITY_LAUNCH_ADJACENT. Prohlížeč běží ve vlastním
 *    tasku, takže ho systém může dát do druhé poloviny split screen.
 * 2. Partial Custom Tab: zůstává v NAŠEM tasku (nejde dát "vedle" jako samostatné okno), ale na
 *    široké obrazovce se zobrazí jako side sheet vedle našeho obsahu, na úzké jako bottom sheet.
 * 3. Vlastní Activity v novém okně: NEW_TASK + MULTIPLE_TASK = nová instance v novém tasku,
 *    LAUNCH_ADJACENT = pokud to jde, vedle. Jako "Otevřít v novém okně" v Chrome nebo Gmailu.
 *
 * LAUNCH_ADJACENT je jen přání: systém ho splní "best effort". Na Androidu 12L+ přepne aplikaci
 * na celé obrazovce do split screen, na telefonu nebo bez podpory se aktivita otevře normálně.
 */
class MultiWindowActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkshopTheme {
                MultiWindowDemo()
            }
        }
    }
}

/** Varianta 1: web v prohlížeči v okně vedle. */
fun Context.openUrlInAdjacentWindow(url: String) {
    startActivity(
        Intent(Intent.ACTION_VIEW, Uri.parse(url))
            .addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or Intent.FLAG_ACTIVITY_NEW_TASK),
    )
}

/**
 * Varianta 2: Partial Custom Tab (Chrome 107+, side sheet od Chrome 120).
 * Šířka side sheetu je v px, tady 40 % šířky OKNA (ne displeje). Pod breakpointem
 * (výchozí 840dp, minimum 600dp) se místo side sheetu použije výška = bottom sheet.
 * Partial tab potřebuje CustomTabsSession nebo spuštění "for result", jinak je přes celé okno.
 */
fun Activity.partialCustomTabIntent(url: String): Intent {
    val windowWidthPx = WindowMetricsCalculator.getOrCreate().computeCurrentWindowMetrics(this).bounds.width()
    val windowHeightPx = WindowMetricsCalculator.getOrCreate().computeCurrentWindowMetrics(this).bounds.height()
    val customTabsIntent = CustomTabsIntent.Builder()
        .setInitialActivityWidthPx((windowWidthPx * 0.4f).toInt())
        .setInitialActivityHeightPx((windowHeightPx * 0.7f).toInt())
        // Side sheet už od 600dp, tedy i na rozloženém foldable na výšku.
        .setActivitySideSheetBreakpointDp(600)
        .build()
    return customTabsIntent.intent.setData(Uri.parse(url))
}

/** Varianta 3: naše Activity jako nové okno (nová instance v novém tasku). */
fun Context.openPlaceInNewWindow(placeId: Int) {
    startActivity(
        Intent(this, PlaceWindowActivity::class.java)
            .putExtra(PlaceWindowActivity.EXTRA_PLACE_ID, placeId)
            .addFlags(
                Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_MULTIPLE_TASK,
            ),
    )
}

@Composable
private fun MultiWindowDemo() {
    val activity = LocalActivity.current!!
    val customTab = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {}
    // Activity se při vstupu do / výstupu z multi-window vytvoří znovu, hodnota je tedy vždy aktuální.
    val inMultiWindow = activity.isInMultiWindowMode

    Column(
        Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.mw_title), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.mw_in_multiwindow, stringResource(if (inMultiWindow) R.string.yes else R.string.no)))

        Option(R.string.mw_browser_adjacent, R.string.mw_browser_adjacent_desc) { activity.openUrlInAdjacentWindow(URL) }
        Option(R.string.mw_custom_tab, R.string.mw_custom_tab_desc) { customTab.launch(activity.partialCustomTabIntent(URL)) }
        Option(R.string.mw_place_window, R.string.mw_place_window_desc) { activity.openPlaceInNewWindow(PlaceRepository.places.first().id) }
    }
}

@Composable
private fun Option(@StringRes title: Int, @StringRes description: Int, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(description), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
        }
    }
}
