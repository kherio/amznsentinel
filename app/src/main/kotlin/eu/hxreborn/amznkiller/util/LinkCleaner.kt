package eu.hxreborn.amznkiller.util

import java.net.URI

/**
 * Shortens Amazon links found in shared or copied text. Product links become /dp/ASIN,
 * other Amazon links only lose their tracking parameters.
 */
object LinkCleaner {
    private val URL = Regex("""https?://[^\s<>"']+""", RegexOption.IGNORE_CASE)
    private val AMAZON_HOST = Regex("""^(?:[a-z0-9-]+\.)*amazon\.(?:com?\.)?[a-z]{2,3}$""")
    private val SHORT_HOSTS = setOf("amzn.to", "amzn.eu", "amzn.asia", "a.co")
    private val PRODUCT_PATH =
        Regex("""/(?:dp|gp/product|gp/aw/d)/([A-Z0-9]{10})(?=/|$)""", RegexOption.IGNORE_CASE)
    private val TRACKING_PARAMS =
        setOf(
            "_encoding",
            "ascsubtag",
            "camp",
            "content-id",
            "creative",
            "creativeasin",
            "crid",
            "dib",
            "dib_tag",
            "linkcode",
            "linkid",
            "qid",
            "ref",
            "ref_",
            "skiptwisterog",
            "smid",
            "social_share",
            "sprefix",
            "sr",
            "starsleft",
            "tag",
        )
    private val TRACKING_PREFIXES = listOf("pd_rd_", "pf_rd_", "cv_ct_", "sc_")
    private const val TRAILING_PUNCTUATION = ".,;:!?)]}"

    fun clean(text: String): String =
        URL.replace(text) { match ->
            val url = match.value.trimEnd { it in TRAILING_PUNCTUATION }
            cleanUrl(url) + match.value.substring(url.length)
        }

    private fun cleanUrl(url: String): String {
        val uri = runCatching { URI(url) }.getOrNull() ?: return url
        val host = uri.host?.lowercase() ?: return url
        val path = uri.rawPath.orEmpty()
        if (host in SHORT_HOSTS) return "https://$host$path"
        if (!AMAZON_HOST.matches(host)) return url

        PRODUCT_PATH.find(path)?.let {
            return "https://$host/dp/${it.groupValues[1].uppercase()}"
        }

        val query =
            uri.rawQuery
                ?.split('&')
                ?.filterNot { isTracking(it.substringBefore('=').lowercase()) }
                ?.joinToString("&")
                .orEmpty()
        val cleanPath = path.substringBefore("/ref=")
        return "https://$host$cleanPath" + if (query.isEmpty()) "" else "?$query"
    }

    private fun isTracking(name: String): Boolean =
        name in TRACKING_PARAMS || TRACKING_PREFIXES.any(name::startsWith)
}
