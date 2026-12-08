package cz.workshop.adaptive.views.embedding

import cz.workshop.adaptive.views.showBackArrowIfNotEmbedded
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import cz.workshop.adaptive.R
import cz.workshop.adaptive.databinding.ActivitySimpleBinding

/**
 * Ukázka 9: klasická "Activity per screen" navigace. Kód Activity o splitu nic neví –
 * vše řídí pravidla v split_config.xml. Na telefonu se SettingsDetailActivity otevře
 * normálně přes celou obrazovku, na tabletu / rozloženém foldable vedle SettingsActivity.
 */
class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val binding = ActivitySimpleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.toolbar.setTitle(R.string.settings)
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.setNavigationOnClickListener { finish() }

        resources.getStringArray(R.array.settings_items).forEach { title ->
            binding.content.addView(
                MaterialButton(this, null, androidx.appcompat.R.attr.borderlessButtonStyle).apply {
                    text = title
                    setOnClickListener {
                        startActivity(
                            Intent(this@SettingsActivity, SettingsDetailActivity::class.java)
                                .putExtra(SettingsDetailActivity.EXTRA_TITLE, title),
                        )
                    }
                },
            )
        }
    }
}

class SettingsDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val binding = ActivitySimpleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        binding.toolbar.title = title
        showBackArrowIfNotEmbedded(binding.toolbar)
        binding.content.addView(TextView(this).apply { text = getString(R.string.settings_detail, title) })
    }

    companion object {
        const val EXTRA_TITLE = "title"
    }
}

class SettingsPlaceholderActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val binding = ActivitySimpleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.content.addView(TextView(this).apply { setText(R.string.settings_select) })
    }
}
