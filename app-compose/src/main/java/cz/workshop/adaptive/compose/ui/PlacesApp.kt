package cz.workshop.adaptive.compose.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import cz.workshop.adaptive.compose.R
import cz.workshop.adaptive.compose.data.PlaceRepository

enum class Destination(val label: Int, val icon: ImageVector) {
    PLACES(R.string.tab_places, Icons.Filled.Place),
    FAVORITES(R.string.tab_favorites, Icons.Filled.Favorite),
    PROFILE(R.string.tab_profile, Icons.Filled.Person),
}

/**
 * Krok 00: aplikace navržená jen pro telefon.
 * - NavigationBar dole i na tabletu (na šířce >= 600dp patří spíš NavigationRail)
 * - list -> detail jako dvě samostatné obrazovky, na tabletu je detail roztažený přes celou šířku
 * - stav v `remember`, takže se při změně konfigurace (otočení, rozložení) ztratí
 */
@Composable
fun PlacesApp() {
    var current by remember { mutableStateOf(Destination.PLACES) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Destination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = destination == current,
                        onClick = { current = destination },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(stringResource(destination.label)) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (current) {
                Destination.PLACES -> PlacesScreen()
                else -> Placeholder(stringResource(R.string.placeholder, stringResource(current.label)))
            }
        }
    }
}

@Composable
fun PlacesScreen() {
    var selectedId by remember { mutableStateOf<Int?>(null) }
    val selected = selectedId?.let(PlaceRepository::byId)

    if (selected == null) {
        PlaceList(PlaceRepository.places, onPlaceClick = { selectedId = it.id })
    } else {
        BackHandler { selectedId = null }
        PlaceDetail(selected)
    }
}
