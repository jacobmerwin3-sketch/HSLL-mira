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

    @Test fun verifiedAdultCanEnterAdultEnvironment() {
        MiraClient(backend).authorizeEnvironment(adult, MiraEnvironment.ADULT)
    }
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
    @Test fun toolRequiresExplicitScopeAndAdultEligibility() {
        val tool = object : MiraTool {
            override val id = "export"
            override val requiredScope = "artifact:export"
            override val adultOnly = true
            override fun execute(payload: Map<String, String>) = mapOf("status" to "exported")
        }
        val client = MiraClient(backend, tools = listOf(tool))
        assertThrows(MiraAccessDenied::class.java) {
            client.invokeTool(adult, MiraEnvironment.ADULT, MiraToolCall("export", emptyMap(), emptySet()))
        }
        assertEquals("exported", client.invokeTool(adult, MiraEnvironment.ADULT, MiraToolCall("export", emptyMap(), setOf("artifact:export")))["status"])
        assertThrows(MiraAccessDenied::class.java) {
            client.invokeTool(minor, MiraEnvironment.EDU, MiraToolCall("export", emptyMap(), setOf("artifact:export")))
        }
    }
}
