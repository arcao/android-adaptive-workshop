package cz.workshop.adaptive.views

import android.os.Bundle
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.transition.ChangeBounds
import androidx.transition.TransitionManager
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import androidx.window.layout.WindowLayoutInfo
import cz.workshop.adaptive.views.data.PlaceRepository
import cz.workshop.adaptive.views.databinding.FragmentPlaceDetailBinding
import kotlinx.coroutines.launch

/**
 * Krok 06: reakce na fold ve Views přes Jetpack WindowManager.
 *
 * WindowInfoTracker.windowLayoutInfo() je Flow, který emituje při každé změně postury
 * (složení / rozložení / tabletop). Přechod do tabletop NEmění velikost okna, takže
 * Activity se nerecreatuje a změnu můžeme animovat (TransitionManager).
 */
class PlaceDetailFragment : Fragment(R.layout.fragment_place_detail) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentPlaceDetailBinding.bind(view)
        val place = PlaceRepository.byId(requireArguments().getInt("placeId")) ?: return
        binding.hero.setBackgroundColor(place.color)
        binding.region.text = place.region
        binding.description.text = place.description

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                WindowInfoTracker.getOrCreate(requireContext())
                    .windowLayoutInfo(requireActivity())
                    .collect { info -> applyPosture(binding, info) }
            }
        }
    }

    private fun applyPosture(binding: FragmentPlaceDetailBinding, info: WindowLayoutInfo) {
        val fold = info.displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull()
        val isTabletop = fold != null &&
            fold.state == FoldingFeature.State.HALF_OPENED &&
            fold.orientation == FoldingFeature.Orientation.HORIZONTAL

        val guideBegin = if (isTabletop) {
            // fold.bounds je v souřadnicích OKNA → přepočet do souřadnic našeho layoutu
            // (fragment může být jen v pravém panelu, pod toolbarem apod.).
            val location = IntArray(2)
            binding.root.getLocationInWindow(location)
            (fold.bounds.top - location[1]).coerceIn(0, binding.root.height)
        } else {
            resources.getDimensionPixelSize(R.dimen.hero_height)
        }

        val params = binding.hingeGuideline.layoutParams as ConstraintLayout.LayoutParams
        if (params.guideBegin == guideBegin) return

        // Android nemá systémovou animaci přechodu jako iOS – animujeme sami.
        TransitionManager.beginDelayedTransition(binding.root, ChangeBounds().setDuration(400))
        params.guideBegin = guideBegin
        binding.hingeGuideline.layoutParams = params
    }
}
