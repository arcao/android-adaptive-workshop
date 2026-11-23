# Android Adaptive Workshop

Ukázkový projekt ke školení **Vývoj pro skládací telefony, tablety a různé velikosti obrazovek**.
Navazuje na obdobné školení pro iOS.

Projekt má dva moduly se stejnou aplikací (seznam míst → detail):

| Modul | Technologie | Pro koho |
|---|---|---|
| `app-compose` | čistý Jetpack Compose | nové / migrované aplikace |
| `app-views` | Views, Navigation 2 s fragmenty, ViewBinding | aplikace, které ještě nejsou v Compose |

## Jak s repem pracovat

Každá ukázka je samostatná **branch** odvozená od `00-start` (výchozí stav) a přidává
**právě jednu věc**. V Android Studiu: *Git → Compare with Branch… → `00-start`* ukáže jen tu změnu
(výchozí a koncový stav, bez postupného psaní naživo).

`main` obsahuje všechny ukázky dohromady.

| Branch | Modul | Co ukazuje |
|---|---|---|
| `00-start` | oba | **Výchozí stav všech ukázek**, aplikace „jen pro telefon“: zamčená orientace (od Androidu 16 se na sw ≥ 600dp ignoruje), bottom navigation i na tabletu, list → detail přes celou šířku, stav v `remember` (ztratí se při otočení). |
| `01-compose-navigation-suite` | compose | `currentWindowAdaptiveInfoV2()`, window size classes (včetně large / extra-large), `NavigationSuiteScaffold` (bar / rail podle šířky, vlastní výběr typu), `rememberSaveable`. |
| `02-compose-list-detail` | compose | `NavigableListDetailPaneScaffold`. **Past:** na medium šířce (600–840dp) výchozí direktiva ukáže jen jeden panel → `calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth`. |
| `03-compose-posture-animation` | compose | Tabletop postura (`currentWindowAdaptiveInfoV2().windowPosture.isTabletop`), animovaný přechod layoutu při ohnutí, `android:configChanges`, aby se Activity při rozložení nerecreatovala a šlo animovat. |
| `04-views-resource-qualifiers` | views | `layout-w600dp` s `NavigationRailView`, `values-w600dp` / `values-w840dp` dimenze, `WindowSizeClass` přes `WindowMetricsCalculator` (počet sloupců gridu). |
| `05-views-list-detail` | views | `AbstractListDetailFragment` = `SlidingPaneLayout` + vnořený `NavHostFragment` pro detail. List-detail pro Navigation 2 s fragmenty. |
| `06-views-folding-feature` | views | `WindowInfoTracker` + `FoldingFeature`: tabletop v detailu (guideline přesně na pantu), animace přes `TransitionManager`. |
| `07-views-activity-embedding` | views | Activity Embedding: `SettingsActivity` a `SettingsDetailActivity` vedle sebe jen pomocí pravidel v `res/xml/split_config.xml` (+ placeholder). Pro aplikace „Activity per screen“. |
| `08-views-hybrid-compose` | views | Hybrid: Navigation 2 s fragmenty, záložka *Oblíbené* je fragment s Compose obsahem a `ListDetailPaneScaffold` jako jedna destinace. |
| `11-compose-media-query` | compose | **`mediaQuery`** (Compose UI 1.11+, experimentální), vlastní layout bez Material scaffoldů: tabletop postura přes `mediaQuery { windowPosture.isTabletop }`, vlastní přepínání NavigationBar / NavigationRail přes `derivedMediaQuery { windowWidth >= … }`, tlačítka podle `pointerPrecision` (myš vs. dotyk) a `hasCamera` / `hasMicrophone`. Zapíná se flagem `ComposeUiFlags.isMediaQueryIntegrationEnabled` ve `WorkshopApplication`. Preview s podvrženým `LocalUiMediaScope` (tabletop, Chromebook s myší) v `MediaQueryPreviews.kt`. |
| `main` | oba | Všechny ukázky dohromady (kroky 01–08 a 11 na sobě). |

## Varianty implementace (shrnutí)

**Compose**
- `NavigationSuiteScaffold` – navigace podle window size class.
- `ListDetailPaneScaffold` / `NavigableListDetailPaneScaffold` – list-detail.
- `SupportingPaneScaffold` – hlavní obsah + doplňkový panel (v kódu není, jen ve slidech).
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
Compose BOM 2026.11.01 (Compose UI 1.13.0), `material3-adaptive` 1.3.0, `androidx.window` 1.5.1, Navigation 2.10.2. `compileSdk` 37.2, `targetSdk` 37.

Všechny branche se překládají (`./gradlew assembleDebug`, ověřeno 7. 12. 2026). Chování na zařízení / emulátoru je potřeba projít ručně.
