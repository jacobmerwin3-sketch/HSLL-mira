package earth.project7.mira.data

import earth.project7.mira.domain.SourceState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BioEnvioCapabilityRegistryTest {
    @Test fun exposesExactlyTheSevenBioEnvioDomains() {
        val bioEnvio = SourceRegistry.current().filter { it.category != null }

        assertEquals(BioEnvioCategory.values().toSet(), bioEnvio.mapNotNull { it.category }.toSet())
        assertEquals(7, bioEnvio.size)
        assertEquals(7, bioEnvio.map { it.id }.toSet().size)
    }

    @Test fun unimplementedAdaptersAreNeverReportedAsLive() {
        val bioEnvio = SourceRegistry.current().filter { it.category != null }

        assertTrue(bioEnvio.all { it.state == SourceState.NOT_CONFIGURED })
        assertFalse(bioEnvio.any { it.state == SourceState.CONNECTED })
    }

    @Test fun eachDomainHasAnExplicitHonestStatusMessage() {
        val bioEnvio = SourceRegistry.current().filter { it.category != null }

        assertTrue(bioEnvio.all { it.label.isNotBlank() && it.detail.isNotBlank() })
    }
}
