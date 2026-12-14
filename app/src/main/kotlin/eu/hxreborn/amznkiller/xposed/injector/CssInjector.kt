package eu.hxreborn.amznkiller.xposed.injector

import android.webkit.WebView
import eu.hxreborn.amznkiller.BuildConfig
import eu.hxreborn.amznkiller.util.Logger
import eu.hxreborn.amznkiller.xposed.hook.injectionEnabled
import eu.hxreborn.amznkiller.xposed.js.ScriptId
import eu.hxreborn.amznkiller.xposed.js.ScriptRepository
import eu.hxreborn.amznkiller.xposed.js.WebViewJsExecutor
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.WeakHashMap

object CssInjector {
    private data class InjectionKey(
        val url: String,
        val hash: Int,
    )

    private val lastInjectionByWebView = WeakHashMap<WebView, InjectionKey>()
    private var lastValidatedHash: Int = 0

    fun onNavigation(webView: WebView) {
        lastInjectionByWebView.remove(webView)
    }

    fun inject(
        webView: WebView,
        url: String,
    ) {
        if (!injectionEnabled) {
            Logger.debug { "css skip reason=disabled" }
            return
        }
        val sheet = HideCss.current()
        if (sheet == null) {
            Logger.debug { "css skip reason=empty-selectors" }
            return
        }

        val key = InjectionKey(url, sheet.hash)
        if (lastInjectionByWebView[webView] == key) {
            Logger.debug { "css skip reason=already-injected" }
            return
        }

        val shouldValidate = BuildConfig.DEBUG && lastValidatedHash != sheet.hash
        if (shouldValidate) lastValidatedHash = sheet.hash

        val args =
            JSONObject().apply {
                put("css", sheet.css)
                put("hash", sheet.hash)
                put("validate", shouldValidate)
                put("expectedRules", sheet.rules.size + HideCss.WHITELIST_RULE_COUNT)
                put("highlight", sheet.highlight)
                if (sheet.highlight) {
                    put("rules", JSONArray(sheet.rules))
                    put(
                        "label",
                        if (Locale.getDefault().language ==
                            "es"
                        ) {
                            "%d marcados"
                        } else {
                            "%d marked"
                        },
                    )
                }
            }
        val script = "${ScriptRepository.get(
            ScriptId.AD_BLOCK,
        )}\nwindow.AmznKiller.blockAds($args);"
        lastInjectionByWebView[webView] = key
        Logger.debug { "css inject rules=${sheet.rules.size}" }

        WebViewJsExecutor.evaluate(webView, script, "CssInjector") { result ->
            if (result == null || result == "null" || result.contains("\"ok\":true")) {
                return@evaluate
            }
            Logger.debug { "css validate result=$result" }
        }
    }
}
