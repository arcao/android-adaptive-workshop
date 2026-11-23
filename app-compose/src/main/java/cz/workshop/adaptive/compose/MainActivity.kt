package cz.workshop.adaptive.compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cz.workshop.adaptive.compose.ui.PlacesApp
import cz.workshop.adaptive.compose.ui.WorkshopTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkshopTheme {
                PlacesApp()
            }
        }
    }
}
