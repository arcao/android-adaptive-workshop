package cz.workshop.adaptive.compose.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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

/** Detail místa: nahoře barevný "obrázek", pod ním text. */
@Composable
fun PlaceDetail(place: Place, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        PlaceHero(place, Modifier.fillMaxWidth().height(240.dp))
        PlaceText(place)
    }
}

@Composable
fun Placeholder(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.titleLarge)
    }
}
