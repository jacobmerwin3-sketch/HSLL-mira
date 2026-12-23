package earth.project7.mira.domain

/** Provider identity and connectivity are separate claims; neither is inferred from a label. */
enum class PrincipalKind { HUMAN_OWNER, DEVICE, AI_AGENT, SERVICE }
enum class IdentityAssurance { PROVIDER_ATTESTED, VERIFIED, USER_ASSERTED, UNVERIFIED }
enum class PrincipalConnectionState { CONNECTED, DISCONNECTED, NOT_CONFIGURED, AUTH_REQUIRED, ERROR }
enum class AgentCapability { TASK_REQUEST, TASK_RESPONSE, ARTIFACT_READ, ARTIFACT_WRITE }

data class AgentPrincipal(
    val id: String,
    val displayName: String,
    val provider: String,
    val kind: PrincipalKind,
    val assurance: IdentityAssurance,
    val connection: PrincipalConnectionState,
    val capabilities: Set<AgentCapability>,
    val privateContextSharedByDefault: Boolean = false,
    val detail: String
) {
    init {
        require(id.isNotBlank() && displayName.isNotBlank() && provider.isNotBlank())
        require(detail.isNotBlank())
        require(kind == PrincipalKind.AI_AGENT || capabilities.isEmpty()) {
            "Only AI agent principals may declare agent capabilities"
        }
        require(connection == PrincipalConnectionState.CONNECTED || capabilities.isEmpty()) {
            "Disconnected or unconfigured principals cannot advertise active capabilities"
        }
    }
}

/** Static declarations only. A future adapter must replace states after real authenticated checks. */
object AgentPrincipalRegistry {
    fun current(): List<AgentPrincipal> = listOf(
        AgentPrincipal(
            id = "owner",
            displayName = "Human owner",
            provider = "Project 7",
            kind = PrincipalKind.HUMAN_OWNER,
            assurance = IdentityAssurance.USER_ASSERTED,
            connection = PrincipalConnectionState.NOT_CONFIGURED,
            capabilities = emptySet(),
            detail = "Owner authority is a design principal; device-bound owner verification is not implemented."
        ),
        AgentPrincipal(
            id = "device.pixel",
            displayName = "Pixel device",
            provider = "Android",
            kind = PrincipalKind.DEVICE,
            assurance = IdentityAssurance.UNVERIFIED,
            connection = PrincipalConnectionState.NOT_CONFIGURED,
            capabilities = emptySet(),
            detail = "No device-bound key enrollment or authenticated HSLL session is configured."
        ),
        AgentPrincipal(
            id = "agent.mira-grok",
            displayName = "Mira / Grok",
            provider = "xAI",
            kind = PrincipalKind.AI_AGENT,
            assurance = IdentityAssurance.UNVERIFIED,
            connection = PrincipalConnectionState.NOT_CONFIGURED,
            capabilities = emptySet(),
            detail = "Provider adapter and consumer-identity attestation are not connected."
        ),
        AgentPrincipal(
            id = "agent.gemini",
            displayName = "Gemini",
            provider = "Google",
            kind = PrincipalKind.AI_AGENT,
            assurance = IdentityAssurance.UNVERIFIED,
            connection = PrincipalConnectionState.NOT_CONFIGURED,
            capabilities = emptySet(),
            detail = "Provider adapter and consumer-identity attestation are not connected."
        ),
        AgentPrincipal(
            id = "agent.chatgpt",
            displayName = "ChatGPT",
            provider = "OpenAI",
            kind = PrincipalKind.AI_AGENT,
            assurance = IdentityAssurance.UNVERIFIED,
            connection = PrincipalConnectionState.NOT_CONFIGURED,
            capabilities = emptySet(),
            detail = "Provider adapter and consumer-identity attestation are not connected."
        )
    )
}
