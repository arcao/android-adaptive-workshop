package cz.workshop.adaptive.views.hybrid

import cz.workshop.adaptive.views.showBackArrow
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import androidx.navigation.fragment.NavHostFragment
import cz.workshop.adaptive.R
import cz.workshop.adaptive.databinding.ActivityFragmentHostBinding

/**
 * Ukázka 10: Activity a navigace zůstávají ve Views (Navigation 2, hybrid_graph.xml),
 * destinace FavoritesFragment má obsah v Compose.
 */
class HybridActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val binding = ActivityFragmentHostBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.toolbar.setTitle(R.string.demo_hybrid)
        showBackArrow(binding.toolbar)

        if (savedInstanceState == null) {
            val host = NavHostFragment.create(R.navigation.hybrid_graph)
            supportFragmentManager.commit {
                replace(R.id.nav_host, host)
                setPrimaryNavigationFragment(host)
            }
        }
    }
}
