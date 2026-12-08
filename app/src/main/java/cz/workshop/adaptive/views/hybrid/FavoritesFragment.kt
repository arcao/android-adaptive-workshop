package cz.workshop.adaptive.views.hybrid

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth
import androidx.compose.material3.adaptive.navigation.NavigableListDetailPaneScaffold
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.fragment.compose.content
import cz.workshop.adaptive.R
import cz.workshop.adaptive.data.Place
import cz.workshop.adaptive.data.PlaceRepository
import kotlinx.coroutines.launch

/**
 * Ukázka 10: hybrid – Navigation 2 s fragmenty, obsah fragmentu je v Compose.
 *
 * Celý list-detail je JEDNA destinace v nav_graph.xml. Uvnitř ComposeView řeší
 * rozložení panelů ListDetailPaneScaffold, takže v Compose máme stejnou podporu
 * jako v čisté Compose aplikaci (ukázka 2). Back gesto: BackHandler scaffoldu se
 * registruje do OnBackPressedDispatcher Activity později než NavController,
 * má tedy přednost – nejdřív zavře detail, pak teprve opustí destinaci.
 *
 * Kdy co použít:
 * - list i detail jsou ve Views → AbstractListDetailFragment (ukázka 7)
 * - obrazovka je (nebo bude) v Compose → ListDetailPaneScaffold ve fragmentu (tato ukázka)
 */
class FavoritesFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        content {
            MaterialTheme {
                FavoritesListDetail(PlaceRepository.places.take(4))
            }
        }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun FavoritesListDetail(places: List<Place>) {
    val directive = calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth(currentWindowAdaptiveInfoV2())
    val navigator = rememberListDetailPaneScaffoldNavigator<Int>(scaffoldDirective = directive)
    val scope = rememberCoroutineScope()
    val selected = navigator.currentDestination?.contentKey?.let(PlaceRepository::byId)

    NavigableListDetailPaneScaffold(
        navigator = navigator,
        listPane = {
            AnimatedPane {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(places, key = { it.id }) { place ->
                        ListItem(
                            supportingContent = { Text(place.region) },
                            leadingContent = { Box(Modifier.size(48.dp).background(Color(place.color))) },
                            modifier = Modifier.clickable {
                                scope.launch { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, place.id) }
                            },
                        ) {
                            Text(place.name)
                        }
                    }
                }
            }
        },
        detailPane = {
            AnimatedPane {
                if (selected == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.select_place), style = MaterialTheme.typography.titleLarge)
                    }
                } else {
                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.fillMaxWidth().height(240.dp).background(Color(selected.color)))
                        Text(selected.name, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(24.dp))
                        Text(selected.description, modifier = Modifier.padding(horizontal = 24.dp))
                    }
                }
            }
        },
    )
}
