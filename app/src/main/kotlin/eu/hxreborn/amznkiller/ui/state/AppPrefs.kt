package eu.hxreborn.amznkiller.ui.state

import eu.hxreborn.amznkiller.prefs.ForceDarkMode
import eu.hxreborn.amznkiller.prefs.Prefs
import eu.hxreborn.amznkiller.prefs.PriceChartStore
import eu.hxreborn.amznkiller.ui.theme.DarkThemeConfig

data class AppPrefs(
    val selectorCount: Int = 0,
    val selectorUrl: String = Prefs.SELECTOR_URL.default,
    val lastFetched: Long = 0L,
    val debugLogs: Boolean = Prefs.DEBUG_LOGS.default,
    val injectionEnabled: Boolean = Prefs.INJECTION_ENABLED.default,
    val webviewDebugging: Boolean = Prefs.WEBVIEW_DEBUGGING.default,
    val forceDarkMode: ForceDarkMode = ForceDarkMode.OFF,
    val priceChartKeepa: Boolean = Prefs.PRICE_CHART_KEEPA.default,
    val priceChartCamel: Boolean = Prefs.PRICE_CHART_CAMEL.default,
    val priceChartStore: PriceChartStore = PriceChartStore.AUTO,
    val disableVideoAutoplay: Boolean = Prefs.DISABLE_VIDEO_AUTOPLAY.default,
    val hideRufus: Boolean = Prefs.HIDE_RUFUS.default,
    val autoUpdate: Boolean = Prefs.AUTO_UPDATE.default,
    val isStale: Boolean = true,
    val darkThemeConfig: DarkThemeConfig = DarkThemeConfig.FOLLOW_SYSTEM,
    val useDynamicColor: Boolean = Prefs.USE_DYNAMIC_COLOR.default,
    val isRefreshFailed: Boolean = false,
    val showLaunchMessage: Boolean = Prefs.SHOW_LAUNCH_MESSAGE.default,
    val cleanShareLinks: Boolean = Prefs.CLEAN_SHARE_LINKS.default,
    val highlightMode: Boolean = Prefs.HIGHLIGHT_MODE.default,
    val customRules: String = Prefs.CUSTOM_RULES.default,
)
