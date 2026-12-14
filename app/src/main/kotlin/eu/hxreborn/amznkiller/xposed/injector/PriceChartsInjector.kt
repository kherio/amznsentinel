package eu.hxreborn.amznkiller.xposed.injector

import android.webkit.WebView
import eu.hxreborn.amznkiller.util.Logger
import eu.hxreborn.amznkiller.xposed.hook.forceDarkWebview
import eu.hxreborn.amznkiller.xposed.hook.priceChartCamel
import eu.hxreborn.amznkiller.xposed.hook.priceChartKeepa
import eu.hxreborn.amznkiller.xposed.hook.priceChartStore
import eu.hxreborn.amznkiller.xposed.js.ScriptId
import eu.hxreborn.amznkiller.xposed.js.ScriptRepository
import eu.hxreborn.amznkiller.xposed.js.WebViewJsExecutor
import eu.hxreborn.amznkiller.xposed.runtime.AmazonUrlInfo
import org.json.JSONObject
import java.util.Locale

object PriceChartsInjector {
    fun inject(
        webView: WebView,
        amazon: AmazonUrlInfo,
    ) {
        if (!priceChartKeepa && !priceChartCamel) return
        if (!amazon.isProductPage) return
        val asin = amazon.asin ?: return
        val domain = amazon.domain ?: return
        val store = priceChartStore.resolve(domain) ?: return
        val showKeepa = priceChartKeepa && store.keepaId != null
        val showCamel = priceChartCamel && store.camelLocale != null
        if (!showKeepa && !showCamel) return

        Logger.debug {
            "charts inject asin=$asin store=${store.domain} keepa=$showKeepa camel=$showCamel"
        }
        val args =
            JSONObject().apply {
                put("asin", asin)
                put("keepaId", store.keepaId)
                put("camelLocale", store.camelLocale)
                put("dark", forceDarkWebview)
                put("keepa", showKeepa)
                put("camel", showCamel)
                put(
                    "title",
                    if (Locale.getDefault().language ==
                        "es"
                    ) {
                        "Historial de precios"
                    } else {
                        "Price History"
                    },
                )
            }
        val script =
            ScriptRepository.get(ScriptId.CHARTS) + "\n" + "window.AmznKiller.injectCharts($args);"
        WebViewJsExecutor.evaluate(webView, script, "PriceChartsInjector") {
            Logger.debug { "charts result=$it" }
        }
    }
}
