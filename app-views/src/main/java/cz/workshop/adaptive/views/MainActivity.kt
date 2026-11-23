package cz.workshop.adaptive.views

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.navigation.NavigationBarView
import cz.workshop.adaptive.views.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navController = (supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment).navController
        val appBarConfiguration = AppBarConfiguration(setOf(R.id.places, R.id.favorites, R.id.profile))

        binding.toolbar.setupWithNavController(navController, appBarConfiguration)

        // Krok 07: Nastavení jsou samostatné Activity, na velkém okně vedle sebe (Activity Embedding).
        binding.toolbar.inflateMenu(R.menu.main_toolbar)
        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.settings) {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            } else {
                false
            }
        }
        // nav_view je BottomNavigationView (layout/) nebo NavigationRailView (layout-w600dp/),
        // obojí je NavigationBarView.
        findViewById<NavigationBarView>(R.id.nav_view).setupWithNavController(navController)
    }
}
