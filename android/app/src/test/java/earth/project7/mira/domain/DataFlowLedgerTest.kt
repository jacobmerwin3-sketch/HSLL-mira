package earth.project7.mira.domain

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DataFlowLedgerTest {
    private fun event(
        id: String,
        evidence: EvidenceClass = EvidenceClass.OBSERVED
    ) = DataFlowEvent(
        eventId = id,
        occurredAt = Instant.parse("2026-12-22T20:00:00Z"),
        actorPrincipalId = "pixel-device",
        source = "health-connect",
        destination = "local-vault",
        dataCategories = setOf(ObservationDomain.BIOLOGICAL),
        operation = DataFlowOperation.COLLECT,
        purpose = "owner-approved-health-summary",
        artifactIds = setOf("synthetic-artifact-1"),
        contentDigests = setOf("sha256:synthetic"),
        grantId = "synthetic-grant",
        policyVersion = "test-policy-v1",
        decision = DataFlowDecision.ALLOW,
        evidenceClass = evidence
    )

    @Test fun appendsEventsInOrderWithoutChangingPriorEntries() {
        val ledger = InMemoryAppendOnlyDataFlowLedger()
        val first = event("event-1")
        ledger.append(first)
        ledger.append(event("event-2"))
        assertEquals(listOf(first, event("event-2")), ledger.events())
    }

    @Test fun rejectsDuplicateEventIds() {
        val ledger = InMemoryAppendOnlyDataFlowLedger()
        ledger.append(event("event-1"))
        assertThrows(IllegalArgumentException::class.java) {
            ledger.append(event("event-1"))
        }
        assertEquals(1, ledger.events().size)
    }

    @Test fun returnedSnapshotCannotMutateLedgerState() {
        val ledger = InMemoryAppendOnlyDataFlowLedger()
        ledger.append(event("event-1"))
        val snapshot = ledger.events()
        assertThrows(UnsupportedOperationException::class.java) {
            (snapshot as MutableList<DataFlowEvent>).clear()
        }
        assertEquals(1, ledger.events().size)
    }

    @Test fun evidenceClassRemainsExplicitAndIsNotPromoted() {
        val ledger = InMemoryAppendOnlyDataFlowLedger()
        ledger.append(event("event-inferred", EvidenceClass.INFERRED))
        ledger.append(event("event-unknown", EvidenceClass.UNKNOWN))
        assertEquals(EvidenceClass.INFERRED, ledger.events()[0].evidenceClass)
        assertEquals(EvidenceClass.UNKNOWN, ledger.events()[1].evidenceClass)
    }
}
