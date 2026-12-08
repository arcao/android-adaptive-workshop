package cz.workshop.adaptive.compose.supportingpane

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.NavigableSupportingPaneScaffold
import androidx.compose.material3.adaptive.navigation.rememberSupportingPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.workshop.adaptive.R
import cz.workshop.adaptive.compose.PlaceHero
import cz.workshop.adaptive.compose.PlaceList
import cz.workshop.adaptive.compose.PlaceText
import cz.workshop.adaptive.compose.WorkshopTheme
import cz.workshop.adaptive.data.PlaceRepository
import kotlinx.coroutines.launch

/** Ukázka 3: hlavní obsah + doplňkový panel. */
class SupportingPaneActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkshopTheme {
                SupportingPaneDemo(Modifier.windowInsetsPadding(WindowInsets.safeDrawing))
            }
        }
    }
}

/**
 * SupportingPaneScaffold: hlavní panel (detail místa) + doplňkový panel (místa v okolí).
 *
 * - expanded: oba panely vedle sebe, doplňkový je užší
 * - compact / medium: jen hlavní panel, doplňkový otevřeme sami přes navigator
 *   (`navigateTo(SupportingPaneScaffoldRole.Supporting)`), zpět ho zavře scaffold.
 *
 * Rozdíl proti list-detail: doplňkový panel nikdy nenahrazuje hlavní obsah jako "další
 * obrazovka", je to jen kontext navíc. Na úzkém okně ho proto schováme za tlačítko.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun SupportingPaneDemo(modifier: Modifier = Modifier) {
    val navigator = rememberSupportingPaneScaffoldNavigator()
    val scope = rememberCoroutineScope()
    val place = PlaceRepository.places.first()
    val supportingHidden = navigator.scaffoldValue[SupportingPaneScaffoldRole.Supporting] == PaneAdaptedValue.Hidden

    NavigableSupportingPaneScaffold(
        navigator = navigator,
        modifier = modifier,
        mainPane = {
            AnimatedPane {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    PlaceHero(place, Modifier.fillMaxWidth().height(240.dp))
                    PlaceText(place)
                    // Tlačítko jen když doplňkový panel není vidět vedle hlavního.
                    if (supportingHidden) {
                        Button(
                            onClick = { scope.launch { navigator.navigateTo(SupportingPaneScaffoldRole.Supporting) } },
                            modifier = Modifier.padding(horizontal = 24.dp),
                        ) {
                            Text(stringResource(R.string.show_nearby))
                        }
                    }
                }
            }
        },
        supportingPane = {
            AnimatedPane {
                Column {
                    Text(
                        stringResource(R.string.nearby),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(16.dp),
                    )
                    PlaceList(places = PlaceRepository.places.drop(1), onPlaceClick = {})
                }
            }
        },
    )
}
