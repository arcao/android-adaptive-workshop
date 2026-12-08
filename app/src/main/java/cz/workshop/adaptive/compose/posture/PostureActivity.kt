package cz.workshop.adaptive.compose.posture

import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Box
import cz.workshop.adaptive.compose.DemoBackButton
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import cz.workshop.adaptive.compose.PlaceHero
import cz.workshop.adaptive.compose.PlaceText
import cz.workshop.adaptive.compose.WorkshopTheme
import cz.workshop.adaptive.data.Place
import cz.workshop.adaptive.data.PlaceRepository

/**
 * Ukázka 4: postura přes currentWindowAdaptiveInfoV2().
 * V manifestu má android:configChanges, aby se Activity při rozložení nerecreatovala
 * a změnu layoutu šlo animovat.
 */
class PostureActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkshopTheme {
                // Šipka zpět plave nad obrázkem: top bar by posunul layout a hero by v tabletop nesedělo na pant.
                Box {
                    PlaceDetail(PlaceRepository.places.first())
                    DemoBackButton(Modifier.statusBarsPadding().padding(4.dp))
                }
            }
        }
    }
}

/**
 * Detail místa: nahoře barevný "obrázek", pod ním text.
 *
 * V postuře tabletop (foldable napůl složený, pant vodorovně) dáme obrázek
 * do horní poloviny a text do spodní, aby nic neleželo přes pant.
 * Android (na rozdíl od iOS) žádnou systémovou animaci přechodu nemá, takže změnu
 * animujeme sami: animateFloatAsState na podíl výšky obrázku.
 */
@Composable
private fun PlaceDetail(place: Place) {
    val tabletop = currentWindowAdaptiveInfoV2().windowPosture.isTabletop
    // Na všech současných zařízeních je pant v tabletop režimu uprostřed okna, proto 0.5.
    // Přesná poloha pantu: windowPosture.hingeList[n].bounds (v souřadnicích okna).
    val heroFraction by animateFloatAsState(
        targetValue = if (tabletop) 0.5f else 0.35f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "heroFraction",
    )

    Column(Modifier.fillMaxSize()) {
        PlaceHero(place, Modifier.fillMaxWidth().fillMaxHeight(heroFraction))
        PlaceText(place, Modifier.weight(1f).verticalScroll(rememberScrollState()))
    }
}
