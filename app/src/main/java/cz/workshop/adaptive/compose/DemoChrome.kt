package cz.workshop.adaptive.compose

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import cz.workshop.adaptive.R

/*
 * Jen "obal" ukázek (šipka zpět do rozcestníku), se samotným adaptivním layoutem nesouvisí.
 * Šipka volá OnBackPressedDispatcher, chová se tedy stejně jako systémové zpět:
 * v list-detail nejdřív zavře detail, teprve pak Activity.
 */

/** Šipka zpět, stejná akce jako systémové tlačítko / gesto zpět. */
@Composable
fun DemoBackButton(modifier: Modifier = Modifier) {
    val dispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    IconButton(onClick = { dispatcher?.onBackPressed() }, modifier = modifier) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoTopBar(title: String) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = { DemoBackButton() },
    )
}

/** Top bar se šipkou zpět + obsah. Modifier pro obsah už má odečtené insety. */
@Composable
fun DemoScaffold(title: String, content: @Composable (Modifier) -> Unit) {
    Scaffold(
        topBar = { DemoTopBar(title) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { padding ->
        content(Modifier.padding(padding).consumeWindowInsets(padding))
    }
}
