package earth.project7.mira.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentPrincipalRegistryTest {
    @Test
    fun providerPrincipalsRemainDistinct() {
        val agents = AgentPrincipalRegistry.current().filter { it.kind == PrincipalKind.AI_AGENT }
        assertEquals(setOf("agent.mira-grok", "agent.gemini", "agent.chatgpt"), agents.map { it.id }.toSet())
        assertEquals(3, agents.map { it.provider }.distinct().size)
    }

    @Test
    fun noProviderIsClaimedConnectedOrAttestedWithoutAdapterEvidence() {
        AgentPrincipalRegistry.current()
            .filter { it.kind == PrincipalKind.AI_AGENT }
            .forEach {
                assertEquals(PrincipalConnectionState.NOT_CONFIGURED, it.connection)
                assertEquals(IdentityAssurance.UNVERIFIED, it.assurance)
                assertTrue(it.capabilities.isEmpty())
                assertFalse(it.privateContextSharedByDefault)
            }
    }

    @Test(expected = IllegalArgumentException::class)
    fun disconnectedAgentCannotAdvertiseActiveCapabilities() {
        AgentPrincipal(
            id = "agent.test",
            displayName = "Test",
            provider = "Test provider",
            kind = PrincipalKind.AI_AGENT,
            assurance = IdentityAssurance.UNVERIFIED,
            connection = PrincipalConnectionState.DISCONNECTED,
            capabilities = setOf(AgentCapability.TASK_REQUEST),
            detail = "Invalid disconnected capability claim"
        )
    }
}
