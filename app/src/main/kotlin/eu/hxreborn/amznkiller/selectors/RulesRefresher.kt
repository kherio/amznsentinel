package eu.hxreborn.amznkiller.selectors

import eu.hxreborn.amznkiller.prefs.Prefs
import eu.hxreborn.amznkiller.prefs.PrefsRepository

sealed interface RefreshResult {
    data class Updated(
        val added: Int,
        val removed: Int,
    ) : RefreshResult

    data object FetchFailed : RefreshResult

    data object NoRules : RefreshResult
}

/** Downloads the rule list and stores it. Used by the app screen and by the background job. */
object RulesRefresher {
    fun refresh(repository: PrefsRepository): RefreshResult {
        val oldSelectors = repository.currentSelectors.toSet()
        val result = SelectorUpdater.fetchMerged(repository.selectorUrl)
        if (result.selectors.isEmpty()) return RefreshResult.NoRules

        val merged = result.selectors.sorted().joinToString("\n")
        return when (result) {
            is MergeResult.Partial -> {
                // bundled rules only seed an empty cache, never replace downloaded ones
                if (oldSelectors.isEmpty()) repository.save(Prefs.CACHED_SELECTORS, merged)
                RefreshResult.FetchFailed
            }

            is MergeResult.Success -> {
                repository.save(Prefs.CACHED_SELECTORS, merged)
                repository.save(Prefs.LAST_FETCHED, System.currentTimeMillis())
                repository.save(Prefs.LAST_REFRESH_FAILED, false)
                RefreshResult.Updated(
                    added = (result.selectors - oldSelectors).size,
                    removed = (oldSelectors - result.selectors).size,
                )
            }
        }
    }
}
