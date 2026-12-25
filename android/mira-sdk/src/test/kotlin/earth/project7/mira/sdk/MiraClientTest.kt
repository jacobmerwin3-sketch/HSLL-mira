package earth.project7.mira.sdk

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MiraClientTest {
    private val adult = MiraPrincipal("test-adult", AgeEvidence.VERIFIED_ADULT)
    private val minor = MiraPrincipal("test-minor", AgeEvidence.VERIFIED_MINOR)
    private val unknown = MiraPrincipal("test-unknown", AgeEvidence.UNKNOWN)
    private val backend = object : MiraBackend {
        override val providerId = "test-local"
        override fun complete(request: MiraRequest) = MiraResponse("synthetic response", providerId, request.modelId)
    }
    private val request = MiraRequest("conversation-1", listOf(MiraMessage(MiraMessage.Role.USER, "hello")), "synthetic-model")

    @Test fun verifiedAdultCanEnterAdultEnvironment() { MiraClient(backend).authorizeEnvironment(adult, MiraEnvironment.ADULT) }
    @Test fun minorAndUnknownAreDeniedFromAdultEnvironment() {
        val client = MiraClient(backend)
        assertThrows(MiraAccessDenied::class.java) { client.authorizeEnvironment(minor, MiraEnvironment.ADULT) }
        assertThrows(MiraAccessDenied::class.java) { client.authorizeEnvironment(unknown, MiraEnvironment.ADULT) }
    }
    @Test fun minorAndUnknownCanUseEduEnvironment() {
        val client = MiraClient(backend)
        client.authorizeEnvironment(minor, MiraEnvironment.EDU)
        client.authorizeEnvironment(unknown, MiraEnvironment.EDU)
    }
    @Test fun adultCannotBeRoutedIntoEduEnvironment() {
        assertThrows(MiraAccessDenied::class.java) { MiraClient(backend).authorizeEnvironment(adult, MiraEnvironment.EDU) }
    }
    @Test fun chatUsesConfiguredBackendAndReturnsItsIdentity() {
        val result = MiraClient(backend).chat(adult, MiraEnvironment.ADULT, request)
        assertEquals("test-local", result.providerId)
        assertEquals("synthetic response", result.content)
    }
    @Test fun toolRequiresVerifierIssuedBoundGrantAndAdultEligibility() {
        val tool = object : MiraTool {
            override val id = "export"
            override val requiredScope = "artifact:export"
            override val requiredPurpose = "user-export"
            override val adultOnly = true
            override fun execute(payload: Map<String, String>) = mapOf("status" to "exported")
        }
        val grant = MiraGrant("g1", adult.subject, "export", "artifact:export", "user-export", 9999999999, "test-key", "c2ln")
        val verifier = MiraGrantVerifier { candidate, principal, _, _ -> candidate == grant && principal == adult }
        val client = MiraClient(backend, grantVerifier = verifier, tools = listOf(tool))
        assertThrows(MiraAccessDenied::class.java) {
            MiraClient(backend, tools = listOf(tool)).invokeTool(adult, MiraEnvironment.ADULT, MiraToolCall("export", emptyMap(), grant))
        }
        assertEquals("exported", client.invokeTool(adult, MiraEnvironment.ADULT, MiraToolCall("export", emptyMap(), grant))["status"])
        val expiredClient = MiraClient(backend, grantVerifier = verifier, tools = listOf(tool), epochSeconds = { 10_000_000_000 })
        assertThrows(MiraAccessDenied::class.java) {
            expiredClient.invokeTool(adult, MiraEnvironment.ADULT, MiraToolCall("export", emptyMap(), grant))
        }
        assertThrows(MiraAccessDenied::class.java) {
            client.invokeTool(minor, MiraEnvironment.EDU, MiraToolCall("export", emptyMap(), grant.copy(subject = minor.subject)))
        }
        assertThrows(MiraAccessDenied::class.java) {
            client.invokeTool(adult, MiraEnvironment.ADULT, MiraToolCall("export", emptyMap(), grant.copy(scope = "admin")))
        }
    }
}
