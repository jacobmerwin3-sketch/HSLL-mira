package earth.project7.mira.data

import earth.project7.mira.domain.SourceState

/** The seven owner-visible Bio-Envio discovery domains. */
enum class BioEnvioCategory(val label: String) {
    BATTERY("Battery"),
    STORAGE("Storage"),
    NETWORK("Network"),
    MOTION("Motion"),
    ENVIRONMENT("Environment"),
    HEALTH_CONNECT("Health Connect"),
    LOCATION("Location")
}

/**
 * Honest per-device capability result.
 *
 * NOT_CONFIGURED means the adapter has not yet performed a verified runtime
 * discovery/read. It must never be rendered as connected or as a live reading.
 */
data class SourceStatus(
    val id: String,
    val label: String,
    val state: SourceState,
    val detail: String,
    val category: BioEnvioCategory? = null
)

object SourceRegistry {
    fun current(): List<SourceStatus> = listOf(
        SourceStatus(
            id = "battery",
            label = BioEnvioCategory.BATTERY.label,
            category = BioEnvioCategory.BATTERY,
            state = SourceState.NOT_CONFIGURED,
            detail = "Public Android battery capability discovery is not wired yet; no reading is claimed."
        ),
        SourceStatus(
            id = "storage",
            label = BioEnvioCategory.STORAGE.label,
            category = BioEnvioCategory.STORAGE,
            state = SourceState.NOT_CONFIGURED,
            detail = "Storage capability discovery is not wired yet; no device inventory is collected."
        ),
        SourceStatus(
            id = "network",
            label = BioEnvioCategory.NETWORK.label,
            category = BioEnvioCategory.NETWORK,
            state = SourceState.NOT_CONFIGURED,
            detail = "Connectivity capability discovery is not wired yet; network traffic is not inspected."
        ),
        SourceStatus(
            id = "motion",
            label = BioEnvioCategory.MOTION.label,
            category = BioEnvioCategory.MOTION,
            state = SourceState.NOT_CONFIGURED,
            detail = "Motion sensor discovery is not wired yet; no movement samples are collected."
        ),
        SourceStatus(
            id = "environment",
            label = BioEnvioCategory.ENVIRONMENT.label,
            category = BioEnvioCategory.ENVIRONMENT,
            state = SourceState.NOT_CONFIGURED,
            detail = "Environmental provider discovery is not wired yet; no conditions are inferred."
        ),
        SourceStatus(
            id = "health-connect",
            label = BioEnvioCategory.HEALTH_CONNECT.label,
            category = BioEnvioCategory.HEALTH_CONNECT,
            state = SourceState.NOT_CONFIGURED,
            detail = "Health Connect availability and user-granted record permissions have not been checked."
        ),
        SourceStatus(
            id = "location",
            label = BioEnvioCategory.LOCATION.label,
            category = BioEnvioCategory.LOCATION,
            state = SourceState.NOT_CONFIGURED,
            detail = "Location capability discovery is not wired yet; location permission is not requested."
        ),
        SourceStatus(
            id = "hsll-network",
            label = "HSLL agent network",
            state = SourceState.DISCONNECTED,
            detail = "Native broker source exists; no deployed endpoint or agent credentials are configured."
        )
    )
}
