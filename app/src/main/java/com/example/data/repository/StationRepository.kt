package com.example.data.repository

import android.content.Context
import com.example.data.model.StationDataset
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface StationRepository {
  suspend fun loadStationDataset(): StationDataset
}

class AssetStationRepository(
  private val context: Context,
  private val assetFileName: String = "stations.json",
) : StationRepository {

  private val moshi: Moshi = Moshi.Builder().build()
  private val adapter = moshi.adapter(StationDataset::class.java)

  override suspend fun loadStationDataset(): StationDataset = withContext(Dispatchers.IO) {
    val json = context.assets.open(assetFileName).bufferedReader().use { it.readText() }
    val parsed = adapter.fromJson(json)
      ?: throw IllegalStateException("Failed to parse $assetFileName into StationDataset")
    parsed.copy(stations = parsed.stations.sortedBy { it.order })
  }
}
