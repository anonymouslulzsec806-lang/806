package com.example.model

import androidx.compose.ui.graphics.Color

enum class ShowgirlTab(val label: String) {
    STAGE("Stage"),
    SETLIST("Setlist"),
    ATELIER("Atelier"),
    QUIZ("Showgirl Test"),
    TERMINAL("Terminal 2"),
}

enum class CuePhase(
    val title: String,
    val badge: String,
    val guidance: String,
    val defaultMinutes: Int,
) {
    HALF_HOUR(
        title = "Half-Hour Call",
        badge = "30m to Curtain",
        guidance = "Steam the vocal cords, set pin curls, and claim a quiet breath before the corridor buzzes.",
        defaultMinutes = 30,
    ),
    FIFTEEN_MIN(
        title = "15-Min Vanity",
        badge = "15m to Curtain",
        guidance = "Marquee bulbs glowing. Set stage-proof lashes, contour for amber gels, and rosin the heels.",
        defaultMinutes = 15,
    ),
    FIVE_MIN(
        title = "Places Call",
        badge = "5m to Curtain",
        guidance = "Feather harness locked, ear-pack tested, zero idle chatter in the wings. Listen for the overture.",
        defaultMinutes = 5,
    ),
    CURTAIN_UP(
        title = "Curtain Up",
        badge = "Live on Stage",
        guidance = "Hit the center-apron mark. Chin high, collarbone open, smile out to the upper balcony.",
        defaultMinutes = 0,
    ),
    ENCORE(
        title = "Curtain Call",
        badge = "Finale Bow",
        guidance = "Hold two full beats in the emerald-and-tangerine wash before taking the ensemble bow.",
        defaultMinutes = 0,
    ),
}

data class ChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val category: String,
    val isDone: Boolean = false,
)

enum class ActFilter(val label: String) {
    ALL("All Acts"),
    ACT_I("Act I"),
    ACT_II("Act II"),
    ENCORE("Encore"),
}

enum class SpotlightGel(
    val label: String,
    val color: Color,
    val moodNote: String,
) {
    AMBER("Tangerine Amber", Color(0xFFF47B2A), "Warms gold sequins and throws honeyed fire across feathers."),
    EMERALD("Emerald Mint", Color(0xFF6AE0BE), "Turns crystal fringe electric and frames dramatic silhouettes."),
    RUBY("Cabaret Ruby", Color(0xFFE05263), "Deepens velvet shadows for sultry solo spotlights."),
    CHAMPAGNE("Champagne Gold", Color(0xFFF5C451), "Crisp marquee brilliance for full-stage kicklines."),
}

data class SetlistNumber(
    val id: String,
    val order: Int,
    val title: String,
    val act: ActFilter,
    val bpm: Int,
    val durationLabel: String,
    val gel: SpotlightGel,
    val costumeTag: String,
    val choreographyCue: String,
    val blockingNote: String,
    val backstageWhisper: String,
)

data class CostumeLook(
    val id: String,
    val title: String,
    val eraSubtitle: String,
    val crystalCount: String,
    val plumeWeight: String,
    val quickChangeTargetSec: Int,
    val signatureDetail: String,
    val backstageNote: String,
    val gelReactions: Map<SpotlightGel, String>,
)

data class QuickChangeStep(
    val stepIndex: Int,
    val actionLabel: String,
    val dresserCue: String,
)

data class QuizQuestion(
    val id: String,
    val category: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val insiderLore: String,
    val points: Int,
)

enum class ShowgirlRank(
    val title: String,
    val subtitle: String,
) {
    UNDERSTUDY(
        title = "Chorus Hopeful",
        subtitle = "You've got the sparkle—now learn the backstage grit that keeps the curtain rising.",
    ),
    VELVET_VIXEN(
        title = "Velvet Vixen",
        subtitle = "You hold your mark under pressure and know your rosin from your rhinestones.",
    ),
    MARQUEE_HEADLINER(
        title = "Marquee Headliner",
        subtitle = "Sharp instincts, fast quick-changes, and true spotlight poise.",
    ),
    IMMORTAL_SHOWGIRL(
        title = "Immortal Showgirl",
        subtitle = "Every bulb on Broadway knows your name. You live and breathe the life of a showgirl.",
    ),
}

enum class BreathPhase(val label: String, val seconds: Int, val prompt: String) {
    INHALE("Inhale Slowly", 4, "Lift the ribs, keep shoulders velvet-calm."),
    HOLD("Hold Poise", 4, "Steady heart rate before the downbeat."),
    EXHALE("Release & Shine", 6, "Soften the jaw, open the throat for the first note."),
}

data class NetworkInterfaceInfo(
    val name: String,
    val isUp: Boolean,
    val mtu: Int,
    val addresses: List<String>,
)

data class WirelessStatus(
    val isWifiEnabled: Boolean = false,
    val isWifiConnected: Boolean = false,
    val isCellularConnected: Boolean = false,
    val isAirplaneMode: Boolean = false,
    val activeTransportSummary: String = "Inspecting interfaces...",
    val interfaces: List<NetworkInterfaceInfo> = emptyList(),
)

enum class TerminalLineKind {
    PROMPT,
    OUTPUT,
    SUCCESS,
    WARNING,
    ERROR,
}

data class TerminalLine(
    val id: Long,
    val text: String,
    val kind: TerminalLineKind,
)

data class TerminalSession(
    val id: Int,
    val name: String,
    val workingDir: String,
    val lines: List<TerminalLine>,
    val commandHistory: List<String> = emptyList(),
)

