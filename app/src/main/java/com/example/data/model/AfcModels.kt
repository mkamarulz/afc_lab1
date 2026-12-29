package com.example.data.model

enum class AfcNodeId(val shortCode: String) {
  FARE_MEDIA("FM"),
  FARE_GATE("AG"),
  TVM("TVM"),
  STATION_COMPUTER("SC"),
  CENTRAL_SYSTEM("CS"),
}

enum class AfcScenario(val label: String, val summary: String) {
  ALL(
    label = "All Flows",
    summary = "Full schematic view showing passenger-facing transactions (solid lines) and policy/sync feeds (dashed lines).",
  ),
  TAP_IN(
    label = "Tap In",
    summary = "Passenger taps at an entry gate. The gate validates the card locally, writes an entry stamp, opens the barrier, and logs the event to the Station Computer.",
  ),
  TAP_OUT(
    label = "Tap Out",
    summary = "Exit gate reads the entry stamp, looks up the distance-based fare table, deducts the fare (or captures a token), and queues the clearing record upward.",
  ),
  TOP_UP(
    label = "TVM / Top Up",
    summary = "Rider purchases a single-journey token or adds stored value at the Ticket Vending Machine. The TVM writes the encrypted credit and logs cash/digital receipts to SC.",
  ),
  SYNC_CLEARING(
    label = "Sync & Clearing",
    summary = "Station Computer aggregates transactions to the Central System for revenue clearing, while CS pushes updated fare tables, hotlists, and time sync back down.",
  ),
}

data class AfcNode(
  val id: AfcNodeId,
  val shortCode: String,
  val title: String,
  val subtitle: String,
  val layerLabel: String,
  val roleSummary: String,
  val keyResponsibilities: List<String>,
  val hardwareInterfaces: List<String>,
  val offlineBehavior: String,
  val samplePayload: String,
)

data class AfcDataFlow(
  val id: String,
  val fromNode: AfcNodeId,
  val toNode: AfcNodeId,
  val label: String,
  val detail: String,
  val protocolHint: String,
  val scenarios: Set<AfcScenario>,
  val isPolicyFeed: Boolean = false,
)

data class AfcGlossaryItem(
  val term: String,
  val acronym: String,
  val definition: String,
)
