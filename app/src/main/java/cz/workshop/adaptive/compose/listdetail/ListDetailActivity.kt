package cz.workshop.adaptive.compose.listdetail

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.workshop.adaptive.R
import cz.workshop.adaptive.compose.PlaceHero
import cz.workshop.adaptive.compose.PlaceList
import cz.workshop.adaptive.compose.PlaceText
import cz.workshop.adaptive.compose.Placeholder
import cz.workshop.adaptive.compose.WorkshopTheme
import cz.workshop.adaptive.data.PlaceRepository
import kotlinx.coroutines.launch

/** Ukázka 2: canonical layout list-detail. */
class ListDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkshopTheme {
                ListDetailDemo(Modifier.windowInsetsPadding(WindowInsets.safeDrawing))
            }
        }
    }
}

/**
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
private fun ListDetailDemo(modifier: Modifier = Modifier) {
    val directive = calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth(currentWindowAdaptiveInfoV2())
    val navigator = rememberListDetailPaneScaffoldNavigator<Int>(scaffoldDirective = directive)
    val scope = rememberCoroutineScope()
    val selectedId = navigator.currentDestination?.contentKey

    NavigableListDetailPaneScaffold(
        navigator = navigator,
        modifier = modifier,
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
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        // Šipku zpět ukazujeme jen když je vidět samotný detail (jeden panel).
                        if (navigator.canNavigateBack()) {
                            IconButton(onClick = { scope.launch { navigator.navigateBack() } }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                            }
                        }
                        PlaceHero(place, Modifier.fillMaxWidth().height(240.dp))
                        PlaceText(place)
                    }
                }
            }
        },
    )
}
