package com.jsworld.android.correspondent.data.local

import android.content.Context
import com.jsworld.android.correspondent.domain.model.RegionInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import jakarta.inject.Singleton
import org.json.JSONArray

@Singleton
class RegionLocalDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var cachedRegions: List<RegionInfo>? = null

    fun getRegions(): List<RegionInfo> {
        cachedRegions?.let { return it }

        val jsonString = context.assets
            .open("regions_flat_with_nx_ny.json")
            .bufferedReader()
            .use { it.readText() }

        val jsonArray = JSONArray(jsonString)
        val regions = buildList {
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)

                add(
                    RegionInfo(
                        id = obj.getString("id"),
                        level1 = obj.getString("level1"),
                        level2 = obj.getString("level2"),
                        displayName = obj.getString("displayName"),
                        nx = obj.getInt("nx"),
                        ny = obj.getInt("ny")
                    )
                )
            }
        }

        cachedRegions = regions
        return regions
    }
}