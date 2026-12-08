package cz.workshop.adaptive.multiwindow

import cz.workshop.adaptive.compose.DemoScaffold
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cz.workshop.adaptive.compose.PlaceHero
import cz.workshop.adaptive.compose.PlaceText
import cz.workshop.adaptive.compose.WorkshopTheme
import cz.workshop.adaptive.data.PlaceRepository

/**
 * Ukázka 11: obsah "nového okna". Každé otevření s MULTIPLE_TASK vytvoří novou instanci
 * v novém tasku, takže jich může být víc vedle sebe (split screen, desktop okna).
 * Musí být resizable (výchozí od targetSdk 24) a nesmí spoléhat na sdílený stav jiné instance.
 */
class PlaceWindowActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val place = PlaceRepository.byId(intent.getIntExtra(EXTRA_PLACE_ID, 1)) ?: PlaceRepository.places.first()
        title = place.name
        setContent {
            WorkshopTheme {
                DemoScaffold(place.name) { modifier ->
                Column(modifier.verticalScroll(rememberScrollState())) {
                    PlaceHero(place, Modifier.fillMaxWidth().height(240.dp))
                    PlaceText(place)
                }
                }
            }
        }
    }

    companion object {
        const val EXTRA_PLACE_ID = "placeId"
    }
}
