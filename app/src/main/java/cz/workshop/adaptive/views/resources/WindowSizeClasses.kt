package cz.workshop.adaptive.views.resources

import android.app.Activity
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.computeWindowSizeClass
import androidx.window.layout.WindowMetricsCalculator

/**
 * WindowSizeClass ve Views světě.
 * Počítá se z velikosti OKNA (ne displeje), takže funguje i v multi-window a na foldables.
 * Volat v onCreate / onConfigurationChanged / onViewCreated – po změně velikosti okna
 * se Activity (bez configChanges) stejně vytvoří znovu.
 */
fun Activity.computeWindowSizeClass(): WindowSizeClass {
    val metrics = WindowMetricsCalculator.getOrCreate().computeCurrentWindowMetrics(this)
    val density = resources.displayMetrics.density
    return WindowSizeClass.BREAKPOINTS_V1.computeWindowSizeClass(
        widthDp = metrics.bounds.width() / density,
        heightDp = metrics.bounds.height() / density,
    )
}
