package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class StationDataset(
  val datasetStatus: String,
  val teachingSimulation: Boolean,
  val disclaimer: String,
  val sourceToVerifyAgainst: String,
  val lastUpdated: String,
  val stations: List<Station>,
)

@JsonClass(generateAdapter = true)
data class Station(
  val order: Int,
  val code: String,
  val name: String,
  val interchanges: List<String>,
  val isSample: Boolean,
  val stationType: String,
  val zoneHint: String,
  val verificationNote: String,
  val afcTeachingSummary: String,
)

enum class FareMediaType(
  val displayName: String,
  val shortLabel: String,
  val mediaCode: String,
  val tapOutBehavior: String,
) {
  STORED_VALUE_CARD(
    displayName = "Stored-Value Card",
    shortLabel = "Card",
    mediaCode = "SVC-NFC",
    tapOutBehavior = "Deducts simulated distance fare from encrypted purse balance.",
  ),
  SINGLE_JOURNEY_TOKEN(
    displayName = "Single-Journey Token",
    shortLabel = "Token",
    mediaCode = "SJT-RFID",
    tapOutBehavior = "Retains token inside gate drop slot after validating destination.",
  ),
  CONCESSION_PASS(
    displayName = "Concession Pass",
    shortLabel = "Concession",
    mediaCode = "CON-NFC",
    tapOutBehavior = "Applies simulated concession rate and checks card validity window.",
  ),
}

data class GateSimulationResult(
  val stationCode: String,
  val stationName: String,
  val isTapIn: Boolean,
  val mediaType: FareMediaType,
  val steps: List<String>,
  val samplePacket: String,
  val outcome: String,
)
