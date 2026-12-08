package cz.workshop.adaptive.views.resources

import cz.workshop.adaptive.views.showBackArrow
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.window.core.layout.WindowSizeClass
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationBarView
import cz.workshop.adaptive.R
import cz.workshop.adaptive.data.PlaceRepository
import cz.workshop.adaptive.databinding.FragmentPlaceGridBinding
import cz.workshop.adaptive.views.PlaceAdapter

/**
 * Ukázka 6: resource qualifiers.
 *
 * - layout/activity_resource_qualifiers.xml: BottomNavigationView (compact)
 * - layout-w600dp/activity_resource_qualifiers.xml: NavigationRailView (medium a širší)
 * - values-w600dp / values-w840dp: větší okraje
 *
 * Kód Activity je pro oba layouty stejný: BottomNavigationView i NavigationRailView
 * jsou NavigationBarView a Navigation 2 je napojí přes setupWithNavController.
 * Systém vybere layout sám, při změně šířky okna Activity vytvoří znovu.
 */
class ResourceQualifiersActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_resource_qualifiers)

        val navController = (supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment).navController
        val appBarConfiguration = AppBarConfiguration(setOf(R.id.places, R.id.favorites, R.id.profile))
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setupWithNavController(navController, appBarConfiguration)
        showBackArrow(toolbar, navController)
        // nav_view je BottomNavigationView (layout/) nebo NavigationRailView (layout-w600dp/).
        findViewById<NavigationBarView>(R.id.nav_view).setupWithNavController(navController)
    }
}

/** Grid míst: počet sloupců podle WindowSizeClass, okraje z values-wXXXdp. */
class PlaceGridFragment : Fragment(R.layout.fragment_place_grid) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentPlaceGridBinding.bind(view)
        val sizeClass = requireActivity().computeWindowSizeClass()
        val columns = when {
            sizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> 3
            sizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> 2
            else -> 1
        }
        binding.list.layoutManager = GridLayoutManager(requireContext(), columns)
        binding.list.adapter = PlaceAdapter(PlaceRepository.places) {}
    }
}
