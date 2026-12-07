package cz.workshop.adaptive.compose.ui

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
import androidx.compose.ui.ExperimentalMediaQueryApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.derivedMediaQuery
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import cz.workshop.adaptive.compose.R

enum class Destination(val label: Int, val icon: ImageVector) {
    PLACES(R.string.tab_places, Icons.Filled.Place),
    FAVORITES(R.string.tab_favorites, Icons.Filled.Favorite),
    PROFILE(R.string.tab_profile, Icons.Filled.Person),
}

/**
 * Krok 01: NavigationSuiteScaffold sám vybere podle window size class
 * NavigationBar (compact), NavigationRail (medium / expanded) nebo NavigationDrawer.
 *
 * - `currentWindowAdaptiveInfoV2()` vrací WindowSizeClass + postury (fold) aktuálního okna,
 *   ne celého displeje. Nikdy nerozhodujte podle typu zařízení ("isTablet")!
 * - stav je v `rememberSaveable`, takže přežije otočení i rozložení foldable.
 *
 * Krok 11: vlastní breakpoint přes `derivedMediaQuery`. Šířka okna se při resize mění
 * každý frame, derivedMediaQuery (= derivedStateOf) ale rekomponuje jen při změně
 * výsledku podmínky. Breakpointy bereme dál z WindowSizeClass, mediaQuery je jen
 * "jak se zeptat", ne "kde jsou hranice".
 */
@OptIn(ExperimentalMediaQueryApi::class)
@Composable
fun PlacesApp() {
    var current by rememberSaveable { mutableStateOf(Destination.PLACES) }

    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    val expandedWidth by derivedMediaQuery {
        windowWidth >= WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND.dp
    }
    // Výchozí chování: compact -> bar, jinak rail. Ukázka, jak si výběr přizpůsobit:
    // na expanded šířce (>= 840dp) nechceme drawer, ale pořád rail.
    val layoutType = if (expandedWidth) {
        NavigationSuiteType.NavigationRail
    } else {
        NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptiveInfo)
    }

    NavigationSuiteScaffold(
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
                Destination.PLACES -> PlacesScreen()
                else -> Placeholder(stringResource(R.string.placeholder, stringResource(current.label)))
            }
        }
    }
}
