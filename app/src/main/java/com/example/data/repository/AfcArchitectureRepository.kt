package com.example.data.repository

import com.example.data.model.AfcDataFlow
import com.example.data.model.AfcGlossaryItem
import com.example.data.model.AfcNode
import com.example.data.model.AfcNodeId
import com.example.data.model.AfcScenario

class AfcArchitectureRepository {

  val nodes: List<AfcNode> = listOf(
    AfcNode(
      id = AfcNodeId.FARE_MEDIA,
      shortCode = "FM",
      title = "Fare Media",
      subtitle = "Cards, Tokens & Passes",
      layerLabel = "LAYER 1 · PASSENGER",
      roleSummary = "Physical contactless credential carried by the passenger. Stores encrypted journey state such as entry station, timestamp, purse balance, or single-trip validity.",
      keyResponsibilities = listOf(
        "Respond to 13.56 MHz NFC/RFID reader fields at gates and TVMs",
        "Hold encrypted entry/exit flags to prevent pass-back misuse",
        "Store token destination or remaining stored-value purse balance",
      ),
      hardwareInterfaces = listOf(
        "ISO/IEC 14443 contactless antenna coil",
        "Gate entry/exit reader pads & TVM card slot",
      ),
      offlineBehavior = "Self-contained credential: a gate can verify cryptographic keys and entry flags locally without waiting for a central server round-trip.",
      samplePayload = """{ "mediaId": "SIM-84F2", "type": "SVC", "entry": "PY01-SAMPLE", "purseSen": 2450 }""",
    ),
    AfcNode(
      id = AfcNodeId.FARE_GATE,
      shortCode = "AG",
      title = "Automatic Fare Gate",
      subtitle = "Entry / Exit Barriers",
      layerLabel = "LAYER 2 · CONCOURSE",
      roleSummary = "Enforces paid-area access in under a second per passenger. Authenticates fare media, applies local fare tables, opens paddles, and records every tap transaction.",
      keyResponsibilities = listOf(
        "Check card integrity, expiry, anti-passback flag, and hotlist status",
        "Compute exit fare from stored entry station code using local fare table",
        "Capture single-journey tokens in the internal recycling bin on exit",
      ),
      hardwareInterfaces = listOf(
        "Dual contactless readers + SAM (Secure Access Module)",
        "Optical beam sensors for tailgating & flap control",
        "Station LAN Ethernet link to Station Computer",
      ),
      offlineBehavior = "Buffers thousands of signed tap records in local flash memory and keeps opening gates using the last synced fare table and hotlist.",
      samplePayload = """{ "txType": "EXIT_OK", "gate": "AG-04", "entry": "PY01-SAMPLE", "fareSen": 230 }""",
    ),
    AfcNode(
      id = AfcNodeId.TVM,
      shortCode = "TVM",
      title = "Ticket Vending Machine",
      subtitle = "Issuance & Top-Up",
      layerLabel = "LAYER 2 · CONCOURSE",
      roleSummary = "Self-service kiosk where riders buy single-journey tokens, reload stored-value cards, and inspect remaining balances before entering the paid concourse.",
      keyResponsibilities = listOf(
        "Encode destination & validity onto outgoing single-journey tokens",
        "Write top-up credit directly onto contactless smart cards",
        "Track banknote/coin cassettes and digital payment settlement logs",
      ),
      hardwareInterfaces = listOf(
        "Token encoder & dispenser hopper",
        "NFC writer pad with SAM security slot",
        "Cash validator / EMV terminal + receipt printer",
      ),
      offlineBehavior = "Can still dispense pre-configured tokens for cash during short network drops; digital payment requests require online authorization.",
      samplePayload = """{ "txType": "TOPUP", "tvm": "TVM-02", "amountSen": 2000, "method": "SIM_CASH" }""",
    ),
    AfcNode(
      id = AfcNodeId.STATION_COMPUTER,
      shortCode = "SC",
      title = "Station Computer",
      subtitle = "Local AFC Aggregator",
      layerLabel = "LAYER 3 · STATION ROOM",
      roleSummary = "On-site controller managing all fare gates, TVMs, and service terminals in one station. Monitors equipment health, consolidates audit logs, and distributes parameter updates.",
      keyResponsibilities = listOf(
        "Collect near-real-time tap, token, and cash-box events from AG & TVM",
        "Broadcast updated fare tables, station modes, and blacklists locally",
        "Provide emergency release / degraded-mode monitoring for staff",
      ),
      hardwareInterfaces = listOf(
        "Redundant industrial server rack inside AFC room",
        "Isolated Station AFC LAN (VLAN)",
        "Secure WAN uplink to Central System",
      ),
      offlineBehavior = "Acts as a store-and-forward buffer for the entire station, retaining multi-day transaction logs until WAN connectivity returns.",
      samplePayload = """{ "batchId": "SC-PY-0092", "records": 412, "alarms": 0, "syncState": "QUEUED" }""",
    ),
    AfcNode(
      id = AfcNodeId.CENTRAL_SYSTEM,
      shortCode = "CS",
      title = "Central System",
      subtitle = "Back-Office & Clearing",
      layerLabel = "LAYER 4 · NETWORK CORE",
      roleSummary = "Line-wide brain (often paired with a Clearing House). Reconciles revenue across operators, maintains master fare matrices, manages card hotlists, and produces ridership analytics.",
      keyResponsibilities = listOf(
        "Ingest and deduplicate transaction batches from every Station Computer",
        "Publish versioned fare tables, concession rules, and hotlists",
        "Settle inter-line transfer revenue across transit operators",
      ),
      hardwareInterfaces = listOf(
        "High-availability data center cluster & audit database",
        "Encrypted WAN links to every station's SC pair",
        "Clearing House settlement interfaces",
      ),
      offlineBehavior = "Dual-site redundancy ensures settlement, parameter signing, and financial audit integrity across the entire rail network.",
      samplePayload = """{ "policyVer": "FARE-SIM-2026.4", "hotlistDelta": 18, "settledBatches": 41 }""",
    ),
  )

  val flows: List<AfcDataFlow> = listOf(
    AfcDataFlow(
      id = "fm_to_ag",
      fromNode = AfcNodeId.FARE_MEDIA,
      toNode = AfcNodeId.FARE_GATE,
      label = "NFC Tap Read",
      detail = "Card/token transmits encrypted ID, entry station flag, and balance to the gate reader.",
      protocolHint = "Contactless RF · 13.56 MHz",
      scenarios = setOf(AfcScenario.ALL, AfcScenario.TAP_IN, AfcScenario.TAP_OUT),
    ),
    AfcDataFlow(
      id = "ag_to_fm",
      fromNode = AfcNodeId.FARE_GATE,
      toNode = AfcNodeId.FARE_MEDIA,
      label = "Stamp / Deduct",
      detail = "Entry gate writes timestamp & station code; exit gate deducts fare and resets journey flag.",
      protocolHint = "Encrypted write-back · SAM signed",
      scenarios = setOf(AfcScenario.ALL, AfcScenario.TAP_IN, AfcScenario.TAP_OUT),
    ),
    AfcDataFlow(
      id = "fm_to_tvm",
      fromNode = AfcNodeId.FARE_MEDIA,
      toNode = AfcNodeId.TVM,
      label = "Read / Insert",
      detail = "Rider places a smart card on the reader pad to check balance or prepare a top-up.",
      protocolHint = "Contactless RF · Balance query",
      scenarios = setOf(AfcScenario.ALL, AfcScenario.TOP_UP),
    ),
    AfcDataFlow(
      id = "tvm_to_fm",
      fromNode = AfcNodeId.TVM,
      toNode = AfcNodeId.FARE_MEDIA,
      label = "Issue / Load Value",
      detail = "TVM encodes a fresh single-journey token or adds purchased credit onto the smart card.",
      protocolHint = "Encrypted credit write · SAM",
      scenarios = setOf(AfcScenario.ALL, AfcScenario.TOP_UP),
    ),
    AfcDataFlow(
      id = "ag_to_sc",
      fromNode = AfcNodeId.FARE_GATE,
      toNode = AfcNodeId.STATION_COMPUTER,
      label = "Tap Event Log",
      detail = "Signed entry/exit record, token capture count, and gate health status sent over station LAN.",
      protocolHint = "Station LAN · Transaction stream",
      scenarios = setOf(AfcScenario.ALL, AfcScenario.TAP_IN, AfcScenario.TAP_OUT, AfcScenario.SYNC_CLEARING),
    ),
    AfcDataFlow(
      id = "tvm_to_sc",
      fromNode = AfcNodeId.TVM,
      toNode = AfcNodeId.STATION_COMPUTER,
      label = "Sales & Cash Audit",
      detail = "Token sales, top-up totals, and dispenser status reported to the Station Computer.",
      protocolHint = "Station LAN · Audit telemetry",
      scenarios = setOf(AfcScenario.ALL, AfcScenario.TOP_UP, AfcScenario.SYNC_CLEARING),
    ),
    AfcDataFlow(
      id = "sc_to_edge",
      fromNode = AfcNodeId.STATION_COMPUTER,
      toNode = AfcNodeId.FARE_GATE,
      label = "Rules & Hotlist",
      detail = "Pushes local fare tables, clock sync, blocked card lists, and station mode commands to gates.",
      protocolHint = "Policy push · Dashed control feed",
      scenarios = setOf(AfcScenario.ALL, AfcScenario.SYNC_CLEARING),
      isPolicyFeed = true,
    ),
    AfcDataFlow(
      id = "sc_to_tvm_policy",
      fromNode = AfcNodeId.STATION_COMPUTER,
      toNode = AfcNodeId.TVM,
      label = "Tariff Table",
      detail = "Distributes destination fare pricing and active concession rules to vending kiosks.",
      protocolHint = "Policy push · Dashed control feed",
      scenarios = setOf(AfcScenario.ALL, AfcScenario.TOP_UP, AfcScenario.SYNC_CLEARING),
      isPolicyFeed = true,
    ),
    AfcDataFlow(
      id = "sc_to_cs",
      fromNode = AfcNodeId.STATION_COMPUTER,
      toNode = AfcNodeId.CENTRAL_SYSTEM,
      label = "Batch Upload",
      detail = "Compressed, signed transaction and revenue batches uploaded periodically for clearing.",
      protocolHint = "Encrypted WAN · Store-and-forward",
      scenarios = setOf(AfcScenario.ALL, AfcScenario.TAP_OUT, AfcScenario.SYNC_CLEARING),
    ),
    AfcDataFlow(
      id = "cs_to_sc",
      fromNode = AfcNodeId.CENTRAL_SYSTEM,
      toNode = AfcNodeId.STATION_COMPUTER,
      label = "Fare Matrix & Sync",
      detail = "Network-wide fare updates, master hotlists, and settlement acknowledgements sent back down.",
      protocolHint = "Signed WAN push · Policy feed",
      scenarios = setOf(AfcScenario.ALL, AfcScenario.SYNC_CLEARING),
      isPolicyFeed = true,
    ),
  )

  val glossary: List<AfcGlossaryItem> = listOf(
    AfcGlossaryItem(
      term = "Automatic Fare Collection",
      acronym = "AFC",
      definition = "Integrated system of cards/tokens, gates, vending kiosks, station servers, and central clearing software that automates ticketing and revenue control.",
    ),
    AfcGlossaryItem(
      term = "Secure Access Module",
      acronym = "SAM",
      definition = "Tamper-resistant security chip inside gates and TVMs holding cryptographic keys so fares can be validated safely offline.",
    ),
    AfcGlossaryItem(
      term = "Hotlist / Blacklist",
      acronym = "BL",
      definition = "Signed list of lost, stolen, or flagged card IDs distributed from Central System to Station Computers and gates.",
    ),
    AfcGlossaryItem(
      term = "Anti-Passback",
      acronym = "APB",
      definition = "Rule preventing the same card from tapping in twice consecutively without a matching exit event.",
    ),
    AfcGlossaryItem(
      term = "Store-and-Forward",
      acronym = "S&F",
      definition = "Resilience pattern where gates and Station Computers queue signed records locally during network outages and upload once reconnected.",
    ),
    AfcGlossaryItem(
      term = "Clearing House",
      acronym = "CCHS",
      definition = "Central settlement layer that allocates fare revenue fairly when one journey crosses multiple transit lines or operators.",
    ),
  )
}
