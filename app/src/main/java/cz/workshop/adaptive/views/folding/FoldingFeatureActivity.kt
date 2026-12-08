package cz.workshop.adaptive.views.folding

import cz.workshop.adaptive.views.showBackArrow
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.transition.ChangeBounds
import androidx.transition.TransitionManager
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import androidx.window.layout.WindowLayoutInfo
import cz.workshop.adaptive.R
import cz.workshop.adaptive.data.PlaceRepository
import cz.workshop.adaptive.databinding.ActivityFoldingBinding
import cz.workshop.adaptive.databinding.PlaceDetailBinding
import kotlinx.coroutines.launch

/**
 * Ukázka 8: reakce na fold ve Views přes Jetpack WindowManager.
 *
 * WindowInfoTracker.windowLayoutInfo() je Flow, který emituje při každé změně postury
 * (složení / rozložení / tabletop). Přechod do tabletop NEmění velikost okna, takže
 * Activity se nerecreatuje a změnu můžeme animovat (TransitionManager).
 */
class FoldingFeatureActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val binding = ActivityFoldingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val place = PlaceRepository.places.first()
        binding.toolbar.title = place.name
        showBackArrow(binding.toolbar)
        val detail = binding.detail
        detail.hero.setBackgroundColor(place.color)
        detail.region.text = place.region
        detail.description.text = place.description

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                WindowInfoTracker.getOrCreate(this@FoldingFeatureActivity)
                    .windowLayoutInfo(this@FoldingFeatureActivity)
                    .collect { info -> applyPosture(detail, info) }
            }
        }
    }

    private fun applyPosture(binding: PlaceDetailBinding, info: WindowLayoutInfo) {
        val fold = info.displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull()
        val isTabletop = fold != null &&
            fold.state == FoldingFeature.State.HALF_OPENED &&
            fold.orientation == FoldingFeature.Orientation.HORIZONTAL

        val guideBegin = if (isTabletop) {
            // fold.bounds je v souřadnicích OKNA → přepočet do souřadnic našeho layoutu
            // (layout začíná až pod toolbarem, ve fragmentu může být jen v pravém panelu apod.).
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
