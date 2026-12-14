package eu.hxreborn.amznkiller.xposed.injector

import eu.hxreborn.amznkiller.xposed.hook.highlightMode
import eu.hxreborn.amznkiller.xposed.hook.selectors

/** The stylesheet for the current rules and mode, rebuilt only when either changes. */
object HideCss {
    const val WHITELIST_RULE_COUNT = 1

    private const val HIDE = "{display:none!important;}"
    private const val HIGHLIGHT =
        "{outline:3px solid #ff2d55!important;outline-offset:-3px!important;}"
    private const val WHITELIST =
        "#amznkiller-charts,#amznkiller-charts *,#amznkiller-badge" +
            "{display:block!important;visibility:visible!important;opacity:1!important;}"

    data class Sheet(
        val rules: List<String>,
        val highlight: Boolean,
        val css: String,
        val hash: Int,
    )

    @Volatile private var cached: Sheet? = null

    fun current(): Sheet? {
        val rules = selectors
        val highlight = highlightMode
        if (rules.isEmpty()) return null
        cached?.let { if (it.rules === rules && it.highlight == highlight) return it }
        val body = if (highlight) HIGHLIGHT else HIDE
        val css = rules.joinToString("") { it + body } + WHITELIST
        return Sheet(rules, highlight, css, css.hashCode()).also { cached = it }
    }
}
