package cz.workshop.adaptive.compose.navigationsuite

import cz.workshop.adaptive.compose.DemoScaffold
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.window.core.layout.WindowSizeClass
import cz.workshop.adaptive.R
import cz.workshop.adaptive.compose.PlaceList
import cz.workshop.adaptive.compose.Placeholder
import cz.workshop.adaptive.compose.WorkshopTheme
import cz.workshop.adaptive.data.PlaceRepository

/** Ukázka 1: NavigationSuiteScaffold. */
class NavigationSuiteActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkshopTheme {
                DemoScaffold(stringResource(R.string.demo_navigation_suite)) { NavigationSuiteDemo(it) }
            }
        }
    }
}

private enum class Destination(val label: Int, val icon: ImageVector) {
    PLACES(R.string.tab_places, Icons.Filled.Place),
    FAVORITES(R.string.tab_favorites, Icons.Filled.Favorite),
    PROFILE(R.string.tab_profile, Icons.Filled.Person),
}

/**
 * NavigationSuiteScaffold sám vybere podle window size class
 * NavigationBar (compact), NavigationRail (medium / expanded) nebo NavigationDrawer.
 *
 * - `currentWindowAdaptiveInfoV2()` vrací WindowSizeClass + postury (fold) aktuálního okna,
 *   ne celého displeje. Nikdy nerozhodujte podle typu zařízení ("isTablet")!
 *   Původní `currentWindowAdaptiveInfo()` je v material3-adaptive 1.3 deprecated,
 *   i když ji dokumentace pořád používá. V2 zná i šířky large (1200dp) a extra-large (1600dp).
 * - stav je v `rememberSaveable`, takže přežije otočení i rozložení foldable.
 */
@Composable
private fun NavigationSuiteDemo(modifier: Modifier = Modifier) {
    var current by rememberSaveable { mutableStateOf(Destination.PLACES) }
    var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }

    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    // Výchozí chování si jde přizpůsobit: na expanded šířce (>= 840dp) chceme pořád rail.
    val layoutType = if (adaptiveInfo.windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)) {
        NavigationSuiteType.NavigationRail
    } else {
        NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptiveInfo)
    }

    NavigationSuiteScaffold(
        modifier = modifier,
        layoutType = layoutType,
        navigationSuiteItems = {
            Destination.entries.forEach { destination ->
                item(
                    selected = destination == current,
                    onClick = { current = destination },
                    icon = { Icon(destination.icon, contentDescription = null) },
                    label = { Text(stringResource(destination.label)) },
                )
            }
        },
    ) {
        Box(Modifier.statusBarsPadding()) {
            when (current) {
                Destination.PLACES -> PlaceList(
                    places = PlaceRepository.places,
                    selectedId = selectedId,
                    onPlaceClick = { selectedId = it.id },
                )
                else -> Placeholder(stringResource(R.string.placeholder_tab, stringResource(current.label)))
            }
        }
    }
}
