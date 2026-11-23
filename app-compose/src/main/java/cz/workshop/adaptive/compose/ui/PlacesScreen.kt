package cz.workshop.adaptive.compose.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth
import androidx.compose.material3.adaptive.navigation.NavigableListDetailPaneScaffold
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import cz.workshop.adaptive.compose.R
import cz.workshop.adaptive.compose.data.PlaceRepository
import kotlinx.coroutines.launch

/**
 * Krok 02: canonical layout list-detail.
 *
 * - compact: jeden panel, list -> detail s navigací zpět (systémové back gesto řeší scaffold)
 * - expanded: list a detail vedle sebe
 * - PAST: na medium šířce (600–840dp, např. rozložený foldable na výšku) výchozí
 *   `calculatePaneScaffoldDirective` ukáže jen JEDEN panel. Proto používáme
 *   `calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth`.
 *
 * Vybrané místo (contentKey) si navigator ukládá sám, přežije změnu konfigurace.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun PlacesScreen() {
    val directive = calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth(currentWindowAdaptiveInfoV2())
    val navigator = rememberListDetailPaneScaffoldNavigator<Int>(scaffoldDirective = directive)
    val scope = rememberCoroutineScope()
    val selectedId = navigator.currentDestination?.contentKey

    NavigableListDetailPaneScaffold(
        navigator = navigator,
        listPane = {
            AnimatedPane {
                PlaceList(
                    places = PlaceRepository.places,
                    selectedId = selectedId,
                    onPlaceClick = { place ->
                        scope.launch { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, place.id) }
                    },
                )
            }
        },
        detailPane = {
            AnimatedPane {
                val place = selectedId?.let(PlaceRepository::byId)
                if (place == null) {
                    Placeholder(stringResource(R.string.select_place))
                } else {
                    Column {
                        // Šipku zpět ukazujeme jen když je vidět samotný detail (jeden panel).
                        if (navigator.canNavigateBack()) {
                            IconButton(onClick = { scope.launch { navigator.navigateBack() } }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                            }
                        }
                        PlaceDetail(place)
                    }
                }
            }
        },
    )
}
