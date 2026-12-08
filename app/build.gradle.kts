plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "cz.workshop.adaptive"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "cz.workshop.adaptive"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        viewBinding = true
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Compose (ukázky 1–5, rozcestník, Compose ve fragmentu v ukázce 10)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    // window size classes, postura, NavigationSuiteScaffold
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.material3.navigation.suite)
    // ListDetailPaneScaffold, SupportingPaneScaffold
    implementation(libs.androidx.compose.material3.adaptive.layout)
    implementation(libs.androidx.compose.material3.adaptive.navigation)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Views (ukázky 6–10)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.navigation.fragment)
    implementation(libs.androidx.navigation.ui)
    implementation(libs.material)
    // WindowSizeClass, WindowMetricsCalculator, WindowInfoTracker, Activity Embedding
    implementation(libs.androidx.window)
    implementation(libs.androidx.window.core)
    // AbstractListDetailFragment staví na SlidingPaneLayout
    implementation(libs.androidx.slidingpanelayout)
    // animace změny layoutu při tabletop postuře
    implementation(libs.androidx.transition)
    // pravidla Activity Embedding se načtou přes androidx.startup
    implementation(libs.androidx.startup)
    // Compose obsah ve fragmentu
    implementation(libs.androidx.fragment.compose)

    // Custom Tabs (ukázka 11)
    implementation(libs.androidx.browser)
}
