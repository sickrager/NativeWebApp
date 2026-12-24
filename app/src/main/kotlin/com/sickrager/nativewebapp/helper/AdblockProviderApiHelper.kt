package com.sickrager.nativewebapp.helper

import com.sickrager.nativewebapp.model.AdblockConfig
import com.sickrager.nativewebapp.util.DateUtils
import io.github.edsuns.adfilter.AdFilter
import io.github.edsuns.adfilter.DownloadState
import io.github.edsuns.adfilter.Filter

internal class AdblockProviderApiHelper(private val adFilterProvider: AdFilter) {

    fun synchronizeAdblockProviderWithSettings(settings: List<AdblockConfig>, forceUpdate: Boolean = false) {
        val map = transformToMapWithUrlKey(adFilterProvider.viewModel.filters.value ?: emptyMap())
        for (config: AdblockConfig in settings) {
            var setFilter = map[config.value]
            val isNewFilter = setFilter == null
            if (setFilter == null) {
                setFilter = adFilterProvider.viewModel.addFilter(config.label, config.value)
            }
            if (shouldDownloadFilter(isNewFilter, forceUpdate, setFilter.updateTime)) {
                adFilterProvider.viewModel.download(setFilter.id)
            }
        }
        for ((_, filter) in map) {
            val existingConfig = settings.find { it.value == filter.url }
            if(existingConfig == null) {
                adFilterProvider.viewModel.removeFilter(filter.id)
            }
        }
    }

    private fun transformToMapWithUrlKey(originalMap: Map<String, Filter>): Map<String, Filter> {
        val urlBasedMap: HashMap<String, Filter> = HashMap()
        for ((_, value) in originalMap) {
            urlBasedMap[value.url] = value
        }
        return urlBasedMap
    }
}
internal fun shouldDownloadFilter(
    isNewFilter: Boolean,
    forceUpdate: Boolean,
    updateTime: Long,
    targetTime: Long = System.currentTimeMillis()
): Boolean {
    return isNewFilter || forceUpdate ||
        DateUtils.isOlderThanDays(updateTime, FILTER_UPDATE_INTERVAL_DAYS, targetTime)
}

internal enum class AdblockUpdateState {
    RUNNING,
    SUCCESS,
    FAILED
}

internal fun evaluateAdblockUpdate(
    filters: Collection<Filter>,
    previousUpdateTimes: Map<String, Long>
): AdblockUpdateState {
    val relevantFilters = filters.filter { previousUpdateTimes.containsKey(it.url) }
    val failed = relevantFilters.any {
        it.downloadState == DownloadState.FAILED || it.downloadState == DownloadState.CANCELLED
    }
    val complete = relevantFilters.size == previousUpdateTimes.size
    val allUpdated = complete && relevantFilters.all { filter ->
        val previousUpdateTime = previousUpdateTimes.getValue(filter.url)
        filter.hasDownloaded() && filter.updateTime > previousUpdateTime
    }
    return when {
        failed -> AdblockUpdateState.FAILED
        allUpdated -> AdblockUpdateState.SUCCESS
        else -> AdblockUpdateState.RUNNING
    }
}

private const val FILTER_UPDATE_INTERVAL_DAYS = 10
