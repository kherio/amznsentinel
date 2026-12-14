package eu.hxreborn.amznkiller.prefs

/**
 * Amazon store whose price history is charted. AUTO follows the store of the open page.
 * A null id or locale means that the tracker does not cover the store.
 */
enum class PriceChartStore(
    val domain: String?,
    val keepaId: Int?,
    val camelLocale: String?,
) {
    AUTO(null, null, null),
    ES("amazon.es", 9, "es"),
    DE("amazon.de", 3, "de"),
    FR("amazon.fr", 4, "fr"),
    IT("amazon.it", 8, "it"),
    UK("amazon.co.uk", 2, "uk"),
    US("amazon.com", 1, "us"),
    CA("amazon.ca", 6, "ca"),
    MX("amazon.com.mx", 11, null),
    BR("amazon.com.br", 12, null),
    JP("amazon.co.jp", 5, "jp"),
    IN("amazon.in", 10, null),
    AU("amazon.com.au", 13, "au"),
    ;

    val prefValue: String
        get() = name.lowercase()

    /** The store to chart for a page on [pageDomain], or null if no tracker covers it. */
    fun resolve(pageDomain: String): PriceChartStore? =
        if (this == AUTO) entries.firstOrNull { it.domain == pageDomain } else this

    companion object {
        fun fromPrefValue(value: String): PriceChartStore =
            entries.firstOrNull { it.prefValue == value } ?: AUTO
    }
}
