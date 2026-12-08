package cz.workshop.adaptive.views.listdetail

import cz.workshop.adaptive.views.showBackArrow
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.navigation.fragment.NavHostFragment
import cz.workshop.adaptive.R
import cz.workshop.adaptive.data.PlaceRepository
import cz.workshop.adaptive.databinding.ActivityFragmentHostBinding
import cz.workshop.adaptive.databinding.PlaceDetailBinding

/** Ukázka 7: Navigation 2, jediná destinace = PlacesListDetailFragment. */
class ListDetailFragmentActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val binding = ActivityFragmentHostBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.toolbar.setTitle(R.string.demo_sliding_pane)
        showBackArrow(binding.toolbar)

        if (savedInstanceState == null) {
            val host = NavHostFragment.create(R.navigation.list_detail_graph)
            supportFragmentManager.commit {
                replace(R.id.nav_host, host)
                setPrimaryNavigationFragment(host)
            }
        }
    }
}

/** Prázdný stav pravého panelu, než uživatel něco vybere. */
class SelectPlaceFragment : Fragment(R.layout.fragment_select_place)

/** Detail v pravém panelu. Nic adaptivního, o rozložení panelů rozhoduje SlidingPaneLayout. */
class PlaceDetailFragment : Fragment(R.layout.place_detail) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = PlaceDetailBinding.bind(view)
        val place = PlaceRepository.byId(requireArguments().getInt("placeId")) ?: return
        binding.hero.setBackgroundColor(place.color)
        binding.region.text = place.region
        binding.description.text = place.description
    }
}
