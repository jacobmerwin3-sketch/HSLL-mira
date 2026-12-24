package earth.project7.mira.domain

/**
 * Governance boundary for automatic infrastructure tuning.
 *
 * This evaluates measured benchmark proposals; it does not generate or deploy
 * code. Promotion is restricted to operational parameters and always requires
 * regression, privacy, and security gates to pass.
 */
enum class OptimizationSurface {
    ROUTING,
    CACHING,
    SCHEDULING,
    RESOURCE_ALLOCATION,
    MODEL_SELECTION,
    IDENTITY_POLICY,
    CONSENT_POLICY,
    CRYPTOGRAPHIC_TRUST,
    REVOCATION_POLICY,
    AUTHORIZATION_BOUNDARY
}

enum class OptimizationGate {
    FUNCTIONAL_REGRESSION,
    SECURITY_REGRESSION,
    PRIVACY_REGRESSION,
    COMPATIBILITY,
    RESOURCE_LIMITS,
    HUMAN_RELEASE_APPROVAL
}

enum class OptimizationDecision { REJECT, REQUIRE_REVIEW, ELIGIBLE_FOR_STAGED_ROLLOUT }

data class OptimizationMetrics(
    val latencyP95Millis: Double,
    val errorRate: Double,
    val cpuMillisPerOperation: Double,
    val memoryBytesPerOperation: Double
) {
    init {
        require(latencyP95Millis.isFinite() && latencyP95Millis >= 0.0)
        require(errorRate.isFinite() && errorRate in 0.0..1.0)
        require(cpuMillisPerOperation.isFinite() && cpuMillisPerOperation >= 0.0)
        require(memoryBytesPerOperation.isFinite() && memoryBytesPerOperation >= 0.0)
    }
}

data class OptimizationProposal(
    val proposalId: String,
    val surface: OptimizationSurface,
    val baseline: OptimizationMetrics,
    val candidate: OptimizationMetrics,
    val passedGates: Set<OptimizationGate>,
    val rollbackPlanVerified: Boolean,
    val evaluationSamples: Int
) {
    init {
        require(proposalId.isNotBlank())
        require(evaluationSamples >= 0)
    }
}

data class OptimizationAssessment(
    val decision: OptimizationDecision,
    val reasons: List<String>
)

object AdaptiveOptimizationGate {
    private val protectedSurfaces = setOf(
        OptimizationSurface.IDENTITY_POLICY,
        OptimizationSurface.CONSENT_POLICY,
        OptimizationSurface.CRYPTOGRAPHIC_TRUST,
        OptimizationSurface.REVOCATION_POLICY,
        OptimizationSurface.AUTHORIZATION_BOUNDARY
    )

    private val requiredGates = OptimizationGate.entries.toSet()
    private const val MIN_EVALUATION_SAMPLES = 100

    fun assess(proposal: OptimizationProposal): OptimizationAssessment {
        val reasons = mutableListOf<String>()

        if (proposal.surface in protectedSurfaces) {
            return OptimizationAssessment(
                OptimizationDecision.REJECT,
                listOf("Protected trust and authority surfaces cannot be autonomously optimized")
            )
        }

        if (proposal.evaluationSamples < MIN_EVALUATION_SAMPLES) {
            reasons += "Insufficient evaluation samples: require at least $MIN_EVALUATION_SAMPLES"
        }

        val missingGates = requiredGates - proposal.passedGates
        if (missingGates.isNotEmpty()) {
            reasons += "Required gates have not passed: ${missingGates.sortedBy { it.name }.joinToString()}"
        }

        if (!proposal.rollbackPlanVerified) {
            reasons += "A verified rollback plan is required"
        }

        val before = proposal.baseline
        val after = proposal.candidate
        if (after.errorRate > before.errorRate) reasons += "Candidate increases error rate"
        if (after.latencyP95Millis > before.latencyP95Millis * 1.05) {
            reasons += "Candidate regresses p95 latency by more than 5%"
        }
        if (after.cpuMillisPerOperation > before.cpuMillisPerOperation * 1.10) {
            reasons += "Candidate increases CPU cost by more than 10%"
        }
        if (after.memoryBytesPerOperation > before.memoryBytesPerOperation * 1.10) {
            reasons += "Candidate increases memory cost by more than 10%"
        }

        if (reasons.isNotEmpty()) {
            return OptimizationAssessment(OptimizationDecision.REJECT, reasons)
        }

        return OptimizationAssessment(
            OptimizationDecision.ELIGIBLE_FOR_STAGED_ROLLOUT,
            listOf("All measured gates passed; staged rollout and live monitoring are still required")
        )
    }
}
