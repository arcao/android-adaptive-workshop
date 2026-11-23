package cz.workshop.adaptive.views

import android.content.Context
import androidx.startup.Initializer
import androidx.window.embedding.RuleController

/** Krok 07: načte pravidla z res/xml/split_config.xml ještě před první Activity. */
class SplitInitializer : Initializer<RuleController> {

    override fun create(context: Context): RuleController =
        RuleController.getInstance(context).apply {
            setRules(RuleController.parseRules(context, R.xml.split_config))
        }

    override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
