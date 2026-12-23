package earth.project7.mira.data

import earth.project7.mira.domain.SourceState

/** Honest capability registry. No adapter is marked connected until a real provider verifies it. */
data class SourceStatus(
    val id: String,
    val label: String,
    val state: SourceState,
    val detail: String
)

object SourceRegistry {
    fun current(): List<SourceStatus> = listOf(
        SourceStatus(
            id = "health-connect",
            label = "Health Connect",
            state = SourceState.NOT_CONFIGURED,
            detail = "Permission flow and provider adapter are not enabled yet."
        ),
        SourceStatus(
            id = "android-sensors",
            label = "Pixel sensors",
            state = SourceState.NOT_CONFIGURED,
            detail = "No sensor adapter is currently reading device data."
        ),
        SourceStatus(
            id = "hsll-network",
            label = "HSLL agent network",
            state = SourceState.DISCONNECTED,
            detail = "Native broker source exists; no deployed endpoint or agent credentials are configured."
        )
    )
}
