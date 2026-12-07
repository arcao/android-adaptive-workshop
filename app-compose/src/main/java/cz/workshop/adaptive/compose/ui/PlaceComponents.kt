package cz.workshop.adaptive.compose.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalMediaQueryApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.UiMediaScope
import androidx.compose.ui.mediaQuery
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.workshop.adaptive.compose.R
import cz.workshop.adaptive.compose.data.Place

@Composable
fun PlaceList(
    places: List<Place>,
    onPlaceClick: (Place) -> Unit,
    modifier: Modifier = Modifier,
    selectedId: Int? = null,
) {
    LazyColumn(modifier.fillMaxSize()) {
        items(places, key = { it.id }) { place ->
            ListItem(
                supportingContent = { Text(place.region) },
                leadingContent = {
                    Box(
                        Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(place.color),
                    )
                },
                colors = if (place.id == selectedId) {
                    ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                } else {
                    ListItemDefaults.colors()
                },
                modifier = Modifier.clickable { onPlaceClick(place) },
            ) {
                Text(place.name)
            }
        }
    }
}

@Composable
fun PlaceHero(place: Place, modifier: Modifier = Modifier) {
    Box(modifier.background(place.color), contentAlignment = Alignment.BottomStart) {
        Text(
            text = place.name,
            style = MaterialTheme.typography.displaySmall,
            color = Color.White,
            modifier = Modifier.padding(24.dp),
        )
    }
}

@Composable
fun PlaceText(place: Place, modifier: Modifier = Modifier) {
    Column(modifier.padding(24.dp)) {
        Text(place.region, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Text(place.description, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 12.dp))
    }
}

/**
 * Detail místa: nahoře barevný "obrázek", pod ním text.
 *
 * Krok 03: v postuře tabletop (foldable napůl složený, pant vodorovně) dáme obrázek
 * do horní poloviny a text do spodní, aby nic neleželo přes pant.
 * Android (na rozdíl od iOS) žádnou systémovou animaci přechodu nemá, takže změnu
 * animujeme sami: animateFloatAsState na podíl výšky obrázku.
 *
 * Krok 11: postura se čte přes mediaQuery místo currentWindowAdaptiveInfoV2().
 * Rekompozice proběhne jen při změně postury, ne při změně velikosti okna.
 * Přesnou polohu pantu mediaQuery NEdává (WindowFold má jen state + orientation),
 * na tu je dál potřeba currentWindowAdaptiveInfoV2().windowPosture.hingeList.
 */
@OptIn(ExperimentalMediaQueryApi::class)
@Composable
fun PlaceDetail(place: Place, modifier: Modifier = Modifier) {
    val tabletop = mediaQuery { windowPosture.isTabletop }
    // Na všech současných zařízeních je pant v tabletop režimu uprostřed okna, proto 0.5.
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
 * Krok 11: adaptace podle schopností zařízení, nejen podle velikosti okna.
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

@Composable
fun Placeholder(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.titleLarge)
    }
}
