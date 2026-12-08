package cz.workshop.adaptive.compose.mediaquery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ExperimentalMediaQueryApi
import androidx.compose.ui.LocalUiMediaScope
import androidx.compose.ui.UiMediaScope
import androidx.compose.ui.UiMediaScope.FoldOrientation
import androidx.compose.ui.UiMediaScope.FoldState
import androidx.compose.ui.UiMediaScope.KeyboardKind
import androidx.compose.ui.UiMediaScope.PointerPrecision
import androidx.compose.ui.UiMediaScope.ViewingDistance
import androidx.compose.ui.UiMediaScope.WindowFold
import androidx.compose.ui.UiMediaScope.WindowPosture
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cz.workshop.adaptive.compose.WorkshopTheme
import cz.workshop.adaptive.data.PlaceRepository

/**
 * mediaQuery čte vše z LocalUiMediaScope, takže "zařízení" jde v preview
 * i v testech podvrhnout: stačí vlastní implementace UiMediaScope v CompositionLocalProvider.
 * Žádný emulátor s pantem, myší ani klávesnicí není potřeba.
 *
 * (Vlastní třída místo `object : UiMediaScope by LocalUiMediaScope.current` z dokumentace:
 * nepotřebuje zapnutý ComposeUiFlags.isMediaQueryIntegrationEnabled.)
 */
@OptIn(ExperimentalMediaQueryApi::class)
class FakeUiMediaScope(
    override val windowPosture: WindowPosture = WindowPosture(emptyList()),
    override val windowWidth: Dp = 411.dp,
    override val windowHeight: Dp = 891.dp,
    override val pointerPrecision: PointerPrecision = PointerPrecision.Coarse,
    override val keyboardKind: KeyboardKind = KeyboardKind.None,
    override val hasMicrophone: Boolean = true,
    override val hasCamera: Boolean = true,
    override val viewingDistance: ViewingDistance = ViewingDistance.Near,
) : UiMediaScope

@OptIn(ExperimentalMediaQueryApi::class)
@Composable
private fun WithMediaScope(scope: UiMediaScope, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalUiMediaScope provides scope) {
        WorkshopTheme(content)
    }
}

@OptIn(ExperimentalMediaQueryApi::class)
@Preview(name = "Telefon (dotyk, kamera, mikrofon)", widthDp = 411, heightDp = 891)
@Composable
private fun PlaceDetailPhonePreview() {
    WithMediaScope(FakeUiMediaScope()) {
        PlaceDetail(PlaceRepository.places.first())
    }
}

@OptIn(ExperimentalMediaQueryApi::class)
@Preview(name = "Foldable v tabletop postuře", widthDp = 673, heightDp = 841)
@Composable
private fun PlaceDetailTabletopPreview() {
    val tabletop = WindowPosture(listOf(WindowFold(FoldState.HalfOpened, FoldOrientation.Horizontal)))
    WithMediaScope(FakeUiMediaScope(windowPosture = tabletop, windowWidth = 673.dp, windowHeight = 841.dp)) {
        PlaceDetail(PlaceRepository.places.first())
    }
}

@OptIn(ExperimentalMediaQueryApi::class)
@Preview(name = "Chromebook (myš, bez kamery)", widthDp = 1280, heightDp = 800)
@Composable
private fun PlaceDetailDesktopPreview() {
    WithMediaScope(
        FakeUiMediaScope(
            windowWidth = 1280.dp,
            windowHeight = 800.dp,
            pointerPrecision = PointerPrecision.Fine,
            keyboardKind = KeyboardKind.Physical,
            hasCamera = false,
        ),
    ) {
        PlaceDetail(PlaceRepository.places.first())
    }
}
