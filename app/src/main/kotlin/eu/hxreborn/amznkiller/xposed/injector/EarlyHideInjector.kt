package eu.hxreborn.amznkiller.xposed.injector

import android.webkit.WebView
import androidx.webkit.ScriptHandler
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import eu.hxreborn.amznkiller.util.Logger
import eu.hxreborn.amznkiller.xposed.hook.injectionEnabled
import eu.hxreborn.amznkiller.xposed.js.ScriptId
import eu.hxreborn.amznkiller.xposed.js.ScriptRepository
import org.json.JSONObject
import java.util.WeakHashMap

/**
 * Registers the hiding rules to run before a page paints, so ads do not flash. It only covers
 * navigations that start after the registration, [CssInjector] still handles the rest.
 */
object EarlyHideInjector {
    private class Registration(
        val hash: Int,
        val handler: ScriptHandler,
    )

    private val registrations = WeakHashMap<WebView, Registration>()

    fun sync(webView: WebView) {
        runCatching {
            if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) return
            val sheet = if (injectionEnabled) HideCss.current() else null
            val previous = registrations[webView]
            if (previous?.hash == sheet?.hash) return

            previous?.handler?.remove()
            registrations.remove(webView)
            if (sheet == null) return

            val args =
                JSONObject().apply {
                    put("css", sheet.css)
                    put("hash", sheet.hash)
                }
            val script = "${ScriptRepository.get(ScriptId.EARLY_HIDE)}($args);"
            // the script checks the host itself, origin rules cannot express every Amazon domain
            val handler = WebViewCompat.addDocumentStartJavaScript(webView, script, setOf("*"))
            registrations[webView] = Registration(sheet.hash, handler)
        }.onFailure { Logger.debug { "early hide failed: ${it.message}" } }
    }
}
