package cz.workshop.adaptive.compose.mediaquery

import cz.workshop.adaptive.compose.DemoTopBar
import cz.workshop.adaptive.compose.DemoBackButton
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalMediaQueryApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.UiMediaScope
import androidx.compose.ui.derivedMediaQuery
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.mediaQuery
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import cz.workshop.adaptive.R
import cz.workshop.adaptive.compose.PlaceHero
import cz.workshop.adaptive.compose.PlaceList
import cz.workshop.adaptive.compose.PlaceText
import cz.workshop.adaptive.compose.Placeholder
import cz.workshop.adaptive.compose.WorkshopTheme
import cz.workshop.adaptive.data.Place
import cz.workshop.adaptive.data.PlaceRepository

/**
 * Ukázka 5: mediaQuery (Compose UI 1.11+, experimentální).
 *
 * Vlastní layout BEZ Material scaffoldů: o navigaci (bar / rail), počtu panelů,
 * postuře i vstupních zařízeních rozhodují dotazy na LocalUiMediaScope.
 * Flag ComposeUiFlags.isMediaQueryIntegrationEnabled se zapíná ve WorkshopApplication.
 * Preview s podvrženým zařízením: MediaQueryPreviews.kt.
 */
class MediaQueryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkshopTheme {
                MediaQueryDemo()
            }
        }
    }
}

private enum class Tab(val label: Int, val icon: ImageVector) {
    PLACES(R.string.tab_places, Icons.Filled.Place),
    FAVORITES(R.string.tab_favorites, Icons.Filled.Favorite),
}

/**
 * Vlastní breakpoint přes `derivedMediaQuery`. Šířka okna se při resize mění
 * každý frame, derivedMediaQuery (= derivedStateOf) ale rekomponuje jen při změně
 * výsledku podmínky. Breakpointy bereme dál z WindowSizeClass, mediaQuery je jen
 * "jak se zeptat", ne "kde jsou hranice".
 */
@OptIn(ExperimentalMediaQueryApi::class)
@Composable
private fun MediaQueryDemo() {
    var tab by rememberSaveable { mutableStateOf(Tab.PLACES) }
    val medium by derivedMediaQuery { windowWidth >= WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND.dp }

    if (medium) {
        // medium a širší: rail vlevo
        Row(Modifier.fillMaxSize()) {
            NavigationRail(Modifier.windowInsetsPadding(WindowInsets.safeDrawing), header = { DemoBackButton() }) {
                Tab.entries.forEach { item ->
                    NavigationRailItem(
                        selected = item == tab,
                        onClick = { tab = item },
                        icon = { Icon(item.icon, contentDescription = null) },
                        label = { Text(stringResource(item.label)) },
                    )
                }
            }
            TabContent(tab, Modifier.weight(1f))
        }
    } else {
        // compact: bar dole
        Column(Modifier.fillMaxSize()) {
            DemoTopBar(stringResource(R.string.demo_media_query))
            TabContent(tab, Modifier.weight(1f))
            NavigationBar {
                Tab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = item == tab,
                        onClick = { tab = item },
                        icon = { Icon(item.icon, contentDescription = null) },
                        label = { Text(stringResource(item.label)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TabContent(tab: Tab, modifier: Modifier = Modifier) {
    Box(modifier) {
        when (tab) {
            Tab.PLACES -> PlacesListDetail()
            Tab.FAVORITES -> Placeholder(stringResource(R.string.placeholder_tab, stringResource(tab.label)))
        }
    }
}

/** Na expanded šířce list a detail vedle sebe, jinak list -> detail. Vlastní Row, žádný scaffold. */
@OptIn(ExperimentalMediaQueryApi::class)
@Composable
private fun PlacesListDetail() {
    var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }
    val selected = selectedId?.let(PlaceRepository::byId)
    val twoPanes by derivedMediaQuery { windowWidth >= WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND.dp }

    if (twoPanes) {
        Row(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            PlaceList(PlaceRepository.places, onPlaceClick = { selectedId = it.id }, selectedId = selectedId, modifier = Modifier.weight(0.4f))
            VerticalDivider()
            Box(Modifier.weight(0.6f)) {
                if (selected == null) Placeholder(stringResource(R.string.select_place)) else PlaceDetail(selected)
            }
        }
    } else if (selected == null) {
        PlaceList(PlaceRepository.places, onPlaceClick = { selectedId = it.id })
    } else {
        BackHandler { selectedId = null }
        PlaceDetail(selected)
    }
}

/**
 * Postura přes mediaQuery místo currentWindowAdaptiveInfoV2() (srovnej s ukázkou 4).
 * Rekompozice proběhne jen při změně postury, ne při změně velikosti okna.
 * Přesnou polohu pantu mediaQuery NEdává (WindowFold má jen state + orientation),
 * na tu je dál potřeba currentWindowAdaptiveInfoV2().windowPosture.hingeList.
 */
@OptIn(ExperimentalMediaQueryApi::class)
@Composable
fun PlaceDetail(place: Place, modifier: Modifier = Modifier) {
    val tabletop = mediaQuery { windowPosture.isTabletop }
    val heroFraction by animateFloatAsState(
        targetValue = if (tabletop) 0.5f else 0.35f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "heroFraction",
    )

    Column(modifier.fillMaxSize()) {
        PlaceHero(place, Modifier.fillMaxWidth().fillMaxHeight(heroFraction))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            PlaceActions()
            PlaceText(place)
        }
    }
}

/**
 * Adaptace podle schopností zařízení, nejen podle velikosti okna.
 *
 * - `pointerPrecision == Fine` (myš, touchpad, stylus) → kompaktnější tlačítka,
 *   na dotyku (`Coarse`) zůstává 48dp cíl.
 * - `hasCamera` / `hasMicrophone` → akce ukážeme jen tam, kde dávají smysl
 *   (Chromebook bez kamery, TV, auto…).
 *
 * mediaQuery je generické (`mediaQuery<T>`), nemusí vracet jen Boolean.
 */
@OptIn(ExperimentalMediaQueryApi::class)
@Composable
fun PlaceActions(modifier: Modifier = Modifier) {
    val finePointer = mediaQuery { pointerPrecision == UiMediaScope.PointerPrecision.Fine }
    val hasCamera = mediaQuery { hasCamera }
    val hasMicrophone = mediaQuery { hasMicrophone }

    val buttonModifier = Modifier.height(if (finePointer) 32.dp else 48.dp)
    val padding = if (finePointer) PaddingValues(horizontal = 12.dp) else ButtonDefaults.ContentPadding

    Row(
        modifier = modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(onClick = {}, modifier = buttonModifier, contentPadding = padding) {
            Text(stringResource(R.string.action_navigate))
        }
        if (hasCamera) {
            OutlinedButton(onClick = {}, modifier = buttonModifier, contentPadding = padding) {
                Text(stringResource(R.string.action_photo))
            }
        }
        if (hasMicrophone) {
            OutlinedButton(onClick = {}, modifier = buttonModifier, contentPadding = padding) {
                Text(stringResource(R.string.action_dictate))
            }
        }
    }
}
