package earth.project7.mira.domain

import java.time.Instant

enum class DataFlowOperation {
    COLLECT, READ, DERIVE, DISCLOSE, EXPORT, DELETE, DENY, QUARANTINE
}

enum class DataFlowDecision { ALLOW, DENY, REQUIRE_APPROVAL, QUARANTINE_UNKNOWN }

enum class EvidenceClass {
    OBSERVED, PROVIDER_REPORTED, USER_REPORTED, INFERRED, UNKNOWN
}

/**
 * Metadata-only record of a data-flow decision or operation.
 * Do not put raw personal values, credentials, health details, or payloads here.
 */
data class DataFlowEvent(
    val eventId: String,
    val occurredAt: Instant,
    val actorPrincipalId: String,
    val source: String,
    val destination: String,
    val dataCategories: Set<ObservationDomain>,
    val operation: DataFlowOperation,
    val purpose: String,
    val artifactIds: Set<String>,
    val contentDigests: Set<String>,
    val grantId: String?,
    val policyVersion: String,
    val decision: DataFlowDecision,
    val evidenceClass: EvidenceClass,
    val evidenceReference: String? = null
) {
    init {
        require(eventId.isNotBlank())
        require(actorPrincipalId.isNotBlank())
        require(source.isNotBlank())
        require(destination.isNotBlank())
        require(purpose.isNotBlank())
        require(policyVersion.isNotBlank())
        require(artifactIds.none { it.isBlank() })
        require(contentDigests.none { it.isBlank() })
    }
}

/**
 * Append-only ledger contract. Implementations expose no update/delete operation.
 * This in-memory implementation is for deterministic tests and UI prototyping;
 * it is NOT durable or tamper-evident across process restarts.
 */
interface DataFlowLedger {
    fun append(event: DataFlowEvent)
    fun events(): List<DataFlowEvent>
}

class InMemoryAppendOnlyDataFlowLedger : DataFlowLedger {
    private val entries = mutableListOf<DataFlowEvent>()
    private val eventIds = mutableSetOf<String>()

    @Synchronized
    override fun append(event: DataFlowEvent) {
        require(eventIds.add(event.eventId)) { "Duplicate ledger event id" }
        entries.add(event)
    }

    @Synchronized
    override fun events(): List<DataFlowEvent> = java.util.Collections.unmodifiableList(entries.toList())
}
