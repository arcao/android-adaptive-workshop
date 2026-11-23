plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "cz.workshop.adaptive.views"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "cz.workshop.adaptive.views"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.navigation.fragment)
    implementation(libs.androidx.navigation.ui)
    implementation(libs.material)
    // Krok 04: WindowSizeClass + WindowMetricsCalculator
    implementation(libs.androidx.window)
    implementation(libs.androidx.window.core)
    // Krok 05: AbstractListDetailFragment (navigation-fragment) staví na SlidingPaneLayout
    implementation(libs.androidx.slidingpanelayout)
    // Krok 06: animace změny layoutu
    implementation(libs.androidx.transition)
    // Krok 07: Activity Embedding (pravidla se načtou přes androidx.startup)
    implementation(libs.androidx.startup)
}
