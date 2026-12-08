package cz.workshop.adaptive

import android.app.Application
import androidx.compose.ui.ComposeUiFlags
import androidx.compose.ui.ExperimentalComposeUiApi

class WorkshopApplication : Application() {
    @OptIn(ExperimentalComposeUiApi::class)
    override fun onCreate() {
        // Ukázka 5: mediaQuery je v Compose 1.11+ experimentální a navíc vypnuté globálním flagem.
        // Bez něj LocalUiMediaScope není k dispozici a první mediaQuery { } spadne
        // ("CompositionLocal LocalUiMediaScope not present"). Nastavit před super.onCreate().
        ComposeUiFlags.isMediaQueryIntegrationEnabled = true
        super.onCreate()
    }
}
