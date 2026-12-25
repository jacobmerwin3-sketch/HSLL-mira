package earth.project7.mira.sdk

data class MiraRequest(val conversationId: String, val messages: List<MiraMessage>, val modelId: String, val maxOutputTokens: Int = 1024)
data class MiraMessage(val role: Role, val content: String) { enum class Role { SYSTEM, USER, ASSISTANT } }
data class MiraResponse(val content: String, val providerId: String, val modelId: String, val usage: TokenUsage? = null)
data class TokenUsage(val input: Int, val output: Int)

interface MiraBackend {
    val providerId: String
    fun complete(request: MiraRequest): MiraResponse
}

enum class AgeEvidence { VERIFIED_ADULT, VERIFIED_MINOR, UNKNOWN }
enum class MiraEnvironment { ADULT, EDU }
data class MiraPrincipal(val subject: String, val ageEvidence: AgeEvidence)
data class MiraGrant(
    val grantId: String,
    val subject: String,
    val toolId: String,
    val scope: String,
    val purpose: String,
    val expiresAtEpochSeconds: Long,
    val issuerKeyId: String,
    val signatureBase64: String
)
data class MiraToolCall(val toolId: String, val payload: Map<String, String>, val grant: MiraGrant)

interface MiraTool {
    val id: String
    val requiredScope: String
    val requiredPurpose: String
    val adultOnly: Boolean
    fun execute(payload: Map<String, String>): Map<String, String>
}

interface MiraPolicy {
    fun authorizeEnvironment(principal: MiraPrincipal, environment: MiraEnvironment): Boolean
    fun authorizeTool(principal: MiraPrincipal, environment: MiraEnvironment, tool: MiraTool): Boolean
}

/** Implement with the trusted HSLL/HSE grant verifier; never trust caller-supplied scope strings. */
fun interface MiraGrantVerifier {
    fun verify(grant: MiraGrant, principal: MiraPrincipal, environment: MiraEnvironment, tool: MiraTool): Boolean
}

object DenyAllMiraGrantVerifier : MiraGrantVerifier {
    override fun verify(grant: MiraGrant, principal: MiraPrincipal, environment: MiraEnvironment, tool: MiraTool) = false
}

/** Default-deny: unknown age is never treated as adult. */
object DefaultMiraPolicy : MiraPolicy {
    override fun authorizeEnvironment(principal: MiraPrincipal, environment: MiraEnvironment): Boolean =
        when (environment) {
            MiraEnvironment.ADULT -> principal.ageEvidence == AgeEvidence.VERIFIED_ADULT
            MiraEnvironment.EDU -> principal.ageEvidence != AgeEvidence.VERIFIED_ADULT
        }

    override fun authorizeTool(principal: MiraPrincipal, environment: MiraEnvironment, tool: MiraTool): Boolean {
        if (!authorizeEnvironment(principal, environment)) return false
        if (tool.adultOnly && (environment != MiraEnvironment.ADULT || principal.ageEvidence != AgeEvidence.VERIFIED_ADULT)) return false
        return true
    }
}

class MiraAccessDenied(message: String) : SecurityException(message)

/** Provider-neutral host SDK. No bundled inference, telemetry, persistence, or implicit tool execution. */
class MiraClient(
    private val backend: MiraBackend,
    private val policy: MiraPolicy = DefaultMiraPolicy,
    private val grantVerifier: MiraGrantVerifier = DenyAllMiraGrantVerifier,
    tools: List<MiraTool> = emptyList(),
    private val epochSeconds: () -> Long = { java.time.Instant.now().epochSecond }
) {
    private val toolsById = tools.associateBy { it.id }.also { require(it.size == tools.size) { "Tool IDs must be unique" } }

    fun authorizeEnvironment(principal: MiraPrincipal, environment: MiraEnvironment) {
        if (!policy.authorizeEnvironment(principal, environment)) throw MiraAccessDenied("Principal is not authorized for $environment")
    }

    fun chat(principal: MiraPrincipal, environment: MiraEnvironment, request: MiraRequest): MiraResponse {
        authorizeEnvironment(principal, environment)
        require(request.conversationId.isNotBlank()) { "conversationId is required" }
        require(request.modelId.isNotBlank()) { "modelId is required" }
        require(request.messages.isNotEmpty()) { "At least one message is required" }
        require(request.maxOutputTokens in 1..32768) { "maxOutputTokens is outside the supported range" }
        val response = backend.complete(request)
        require(response.providerId == backend.providerId) { "Backend identity mismatch" }
        require(response.modelId == request.modelId) { "Backend returned a different model than requested" }
        require(response.content.isNotBlank()) { "Backend returned an empty response" }
        return response
    }

    /** Explicit host-mediated invocation; requires a trusted verifier-issued grant. */
    fun invokeTool(principal: MiraPrincipal, environment: MiraEnvironment, call: MiraToolCall): Map<String, String> {
        val tool = toolsById[call.toolId] ?: throw MiraAccessDenied("Unknown tool")
        if (call.grant.subject != principal.subject || call.grant.toolId != tool.id ||
            call.grant.scope != tool.requiredScope || call.grant.purpose != tool.requiredPurpose) {
            throw MiraAccessDenied("Grant binding mismatch")
        }
        if (call.grant.expiresAtEpochSeconds <= epochSeconds() ||
            call.grant.issuerKeyId.isBlank() || call.grant.signatureBase64.isBlank()) {
            throw MiraAccessDenied("Grant is expired or missing issuer/signature evidence")
        }
        if (!policy.authorizeTool(principal, environment, tool) ||
            !grantVerifier.verify(call.grant, principal, environment, tool)) {
            throw MiraAccessDenied("Tool invocation denied by Mira policy or grant verifier")
        }
        return tool.execute(call.payload)
    }
}
