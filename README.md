# Android Adaptive Workshop

Ukázkový projekt ke školení **Vývoj pro skládací telefony, tablety a různé velikosti obrazovek**.
Navazuje na obdobné školení pro iOS.

Jedna aplikace (modul `app`). Po spuštění se otevře **rozcestník** a každá ukázka je samostatná
Activity v **koncovém stavu** implementace. Pořadí odpovídá slidům.

| # | Ukázka | Activity / soubory | Co ukazuje |
|---|---|---|---|
| | **Compose** | | |
| 1 | NavigationSuiteScaffold | `compose/navigationsuite/NavigationSuiteActivity.kt` | `currentWindowAdaptiveInfoV2()`, window size classes, bar / rail podle šířky, vlastní výběr typu (rail i na expanded), `rememberSaveable`. |
| 2 | ListDetailPaneScaffold | `compose/listdetail/ListDetailActivity.kt` | `NavigableListDetailPaneScaffold`. **Past:** na medium šířce (600–840dp) výchozí direktiva ukáže jen jeden panel → `calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth`. |
| 3 | SupportingPaneScaffold | `compose/supportingpane/SupportingPaneActivity.kt` | `NavigableSupportingPaneScaffold`: detail místa + „V okolí“. Na úzkém okně se doplňkový panel otevírá tlačítkem. |
| 4 | Postura (adaptive info) | `compose/posture/PostureActivity.kt` | Tabletop přes `currentWindowAdaptiveInfoV2().windowPosture.isTabletop`, vlastní animace přechodu, `android:configChanges` v manifestu. |
| 5 | mediaQuery | `compose/mediaquery/MediaQueryActivity.kt`, `MediaQueryPreviews.kt`, `WorkshopApplication.kt` | **`mediaQuery`** (Compose UI 1.11+, experimentální), vlastní layout bez Material scaffoldů: bar / rail a jeden / dva panely přes `derivedMediaQuery { windowWidth >= … }`, tabletop přes `mediaQuery { windowPosture.isTabletop }`, tlačítka podle `pointerPrecision`, `hasCamera` / `hasMicrophone`. Flag `ComposeUiFlags.isMediaQueryIntegrationEnabled` ve `WorkshopApplication`. Preview s podvrženým `LocalUiMediaScope`. |
| | **Views** | | |
| 6 | Resource qualifiers | `views/resources/ResourceQualifiersActivity.kt`, `layout(-w600dp)/activity_resource_qualifiers.xml`, `values-w600dp`, `values-w840dp` | `BottomNavigationView` vs. `NavigationRailView` jen výběrem layoutu, napojení na Navigation 2 přes `setupWithNavController`, počet sloupců gridu přes `WindowSizeClass` (`WindowMetricsCalculator`). |
| 7 | AbstractListDetailFragment | `views/listdetail/`, `navigation/list_detail_graph.xml`, `navigation/detail_graph.xml` | `SlidingPaneLayout` + vnořený `NavHostFragment` pro detail. List-detail pro Navigation 2 s fragmenty. |
| 8 | FoldingFeature | `views/folding/FoldingFeatureActivity.kt`, `layout/place_detail.xml` | `WindowInfoTracker` + `FoldingFeature`: tabletop, guideline přesně na pantu, animace přes `TransitionManager`. |
| 9 | Activity Embedding | `views/embedding/`, `xml/split_config.xml` | `SettingsActivity` a `SettingsDetailActivity` vedle sebe jen pomocí pravidel (+ placeholder). Pro aplikace „Activity per screen“. |
| 10 | Compose ve fragmentu | `views/hybrid/`, `navigation/hybrid_graph.xml` | Navigation 2 s fragmenty, destinace má obsah v Compose s `ListDetailPaneScaffold`. |
| | **Multi-window** | | |
| 11 | Otevřít do okna vedle | `multiwindow/MultiWindowActivity.kt`, `PlaceWindowActivity.kt` | Web v prohlížeči vedle (`ACTION_VIEW` + `FLAG_ACTIVITY_LAUNCH_ADJACENT`, na 12L+ přepne do split screen), Partial Custom Tab jako side sheet (`setInitialActivityWidthPx`, `setActivitySideSheetBreakpointDp`, Chrome 120+), vlastní Activity jako nové okno (`NEW_TASK` + `MULTIPLE_TASK` + `LAUNCH_ADJACENT`) a varianta podle velikosti displeje (`computeMaximumWindowMetrics` ≥ 600dp, tedy i rozložený foldable → nové okno vedle, jinak normálně v tasku). |

Sdílené věci bez adaptivní logiky: `data/Place.kt`, `compose/PlaceComponents.kt`, `views/PlaceAdapter.kt`.
Žádná Activity nezamyká orientaci ani `resizeableActivity` (od Androidu 16 / 17 se to na sw ≥ 600dp stejně ignoruje).

> Historie: dřívější branche `00-start` … `11-compose-media-query` (výchozí stav + jedna změna) jsou nahrazené touto aplikací a nejsou udržované.

## Varianty implementace (shrnutí)

**Compose**
- `NavigationSuiteScaffold` – navigace podle window size class.
- `ListDetailPaneScaffold` / `NavigableListDetailPaneScaffold` – list-detail.
- `SupportingPaneScaffold` – hlavní obsah + doplňkový panel.
- `currentWindowAdaptiveInfoV2().windowPosture` – tabletop / book postura (včetně přesné polohy pantu). Původní `currentWindowAdaptiveInfo()` je v material3-adaptive 1.3 deprecated, i když ji dokumentace pořád používá.
- `mediaQuery { … }` / `derivedMediaQuery { … }` (`androidx.compose.ui`, experimentální) – velikost okna, postura, typ ukazatele, klávesnice, kamera / mikrofon, vzdálenost od obrazovky. Pro vlastní layout bez Material scaffoldů. Testovatelné přes `LocalUiMediaScope`.

**Views**
- Resource qualifiers (`w600dp`, `w840dp`) – nejjednodušší, bez kódu, ale Activity se při změně velikosti recreatuje.
- `SlidingPaneLayout` / `AbstractListDetailFragment` – list-detail ve fragmentech.
- `WindowInfoTracker` + `FoldingFeature` – reakce na pant a posturu.
- Activity Embedding – dvě Activity vedle sebe bez přepisu kódu, jen pravidla.
- Compose ve fragmentu – postupná migrace, adaptivní obrazovku napíšete rovnou v Compose.

## Jak zkoušet

- **Resizable emulator** (Android Studio → Device Manager → *Resizable (Experimental)*) – přepínání telefon / foldable / tablet za běhu.
- Emulátor *Pixel Fold* / *Pixel 9 Pro Fold* – v Extended Controls → *Virtual sensors* → *Posture* lze nastavit tabletop (half-open).
- Multi-window / free-form okna na tabletu nebo desktopu.

Odkazy: [Adaptive app quality guidelines](https://developer.android.com/docs/quality-guidelines/adaptive-app-quality)

## Verze

AGP 9.5.2 (vestavěná podpora Kotlinu, bez pluginu `kotlin-android`), Gradle 9.9.2, Kotlin 2.4.21,
Compose BOM 2026.11.01 (Compose UI 1.13.0), `material3-adaptive` 1.3.0, `androidx.window` 1.5.1, Navigation 2.10.2, `androidx.browser` 1.10.0. `compileSdk` 37.2, `targetSdk` 37.

Projekt se překládá (`./gradlew assembleDebug`, ověřeno 8. 12. 2026). Chování na zařízení / emulátoru je potřeba projít ručně.
