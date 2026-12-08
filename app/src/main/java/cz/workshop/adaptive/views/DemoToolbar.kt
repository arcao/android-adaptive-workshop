package cz.workshop.adaptive.views

import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.window.embedding.ActivityEmbeddingController
import com.google.android.material.appbar.MaterialToolbar
import cz.workshop.adaptive.R

/*
 * Jen "obal" ukázek (šipka zpět do rozcestníku), se samotným adaptivním layoutem nesouvisí.
 * Šipka volá OnBackPressedDispatcher, chová se tedy stejně jako systémové zpět.
 */

/** Šipka zpět v toolbaru. */
fun AppCompatActivity.showBackArrow(toolbar: MaterialToolbar) {
    toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
    toolbar.setNavigationContentDescription(R.string.back)
    toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
}

/**
 * Totéž pro toolbar napojený na Navigation 2: setupWithNavController šipku na top-level
 * destinacích schová, proto ji po každé změně destinace vrátíme (listener běží až po něm).
 */
fun AppCompatActivity.showBackArrow(toolbar: MaterialToolbar, navController: NavController) {
    navController.addOnDestinationChangedListener { _, _, _ -> showBackArrow(toolbar) }
}

/** Activity Embedding: v rozděleném okně je detail vpravo vedle seznamu, tam šipka nedává smysl. */
fun AppCompatActivity.showBackArrowIfNotEmbedded(toolbar: MaterialToolbar) {
    if (!ActivityEmbeddingController.getInstance(this).isActivityEmbedded(this)) showBackArrow(toolbar)
}
