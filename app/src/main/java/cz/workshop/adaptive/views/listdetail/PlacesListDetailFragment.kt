package cz.workshop.adaptive.views.listdetail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.NavOptions
import androidx.navigation.fragment.AbstractListDetailFragment
import androidx.navigation.fragment.NavHostFragment
import androidx.slidingpanelayout.widget.SlidingPaneLayout
import cz.workshop.adaptive.R
import cz.workshop.adaptive.data.PlaceRepository
import cz.workshop.adaptive.databinding.FragmentListPaneBinding
import cz.workshop.adaptive.views.PlaceAdapter

/**
 * Ukázka 7: list-detail pro Navigation 2 + fragmenty.
 *
 * AbstractListDetailFragment = SlidingPaneLayout (list vlevo, detail vpravo) + NavHostFragment
 * pro detail. Na úzkém okně se detail přesune přes list a systémové "zpět" ho zavře
 * (OnBackPressedCallback je součástí AbstractListDetailFragment).
 *
 * Alternativa bez Navigation: SlidingPaneLayout přímo v XML se dvěma FragmentContainerView.
 */
class PlacesListDetailFragment : AbstractListDetailFragment() {

    override fun onCreateListPaneView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View = inflater.inflate(R.layout.fragment_list_pane, container, false)

    override fun onCreateDetailPaneNavHostFragment(): NavHostFragment =
        NavHostFragment.create(R.navigation.detail_graph)

    override fun onListPaneViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onListPaneViewCreated(view, savedInstanceState)
        // Uživatel nemá panely přetahovat gestem – otevírá je jen výběr v seznamu / zpět.
        slidingPaneLayout.lockMode = SlidingPaneLayout.LOCK_MODE_LOCKED

        // Šířku list panelu určuje SlidingPaneLayout, ne okno → vždy jeden sloupec.
        val binding = FragmentListPaneBinding.bind(view)
        binding.list.adapter = PlaceAdapter(PlaceRepository.places) { place ->
            val detailNavController = detailPaneNavHostFragment.navController
            detailNavController.navigate(
                R.id.placeDetail,
                Bundle().apply { putInt("placeId", place.id) },
                NavOptions.Builder()
                    // Detail nahrazuje předchozí detail, back stack v panelu neroste.
                    .setPopUpTo(detailNavController.graph.startDestinationId, false)
                    .apply {
                        // Animace jen když jsou panely vedle sebe; jinak animuje SlidingPaneLayout.
                        if (slidingPaneLayout.isOpen) {
                            setEnterAnim(androidx.navigation.ui.R.animator.nav_default_enter_anim)
                            setExitAnim(androidx.navigation.ui.R.animator.nav_default_exit_anim)
                        }
                    }
                    .build(),
            )
            slidingPaneLayout.open()
        }
    }
}
