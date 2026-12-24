package earth.project7.mira.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveOptimizationTest {
    private val baseline = OptimizationMetrics(
        latencyP95Millis = 100.0,
        errorRate = 0.01,
        cpuMillisPerOperation = 20.0,
        memoryBytesPerOperation = 4096.0
    )

    private val allGates = OptimizationGate.entries.toSet()

    private fun proposal(
        surface: OptimizationSurface = OptimizationSurface.ROUTING,
        candidate: OptimizationMetrics = baseline,
        gates: Set<OptimizationGate> = allGates,
        rollback: Boolean = true,
        samples: Int = 500
    ) = OptimizationProposal(
        proposalId = "synthetic-proposal-1",
        surface = surface,
        baseline = baseline,
        candidate = candidate,
        passedGates = gates,
        rollbackPlanVerified = rollback,
        evaluationSamples = samples
    )

    @Test
    fun operationalImprovementCanBecomeEligibleForStagedRollout() {
        val result = AdaptiveOptimizationGate.assess(
            proposal(candidate = baseline.copy(latencyP95Millis = 92.0))
        )
        assertEquals(OptimizationDecision.ELIGIBLE_FOR_STAGED_ROLLOUT, result.decision)
    }

    @Test
    fun protectedTrustAndConsentSurfacesCannotBeSelfOptimized() {
        listOf(
            OptimizationSurface.IDENTITY_POLICY,
            OptimizationSurface.CONSENT_POLICY,
            OptimizationSurface.CRYPTOGRAPHIC_TRUST,
            OptimizationSurface.REVOCATION_POLICY,
            OptimizationSurface.AUTHORIZATION_BOUNDARY
        ).forEach { surface ->
            assertEquals(
                OptimizationDecision.REJECT,
                AdaptiveOptimizationGate.assess(proposal(surface = surface)).decision
            )
        }
    }

    @Test
    fun missingSecurityGateOrRollbackPlanRejectsProposal() {
        val missingGate = allGates - OptimizationGate.SECURITY_REGRESSION
        val result = AdaptiveOptimizationGate.assess(
            proposal(gates = missingGate, rollback = false)
        )
        assertEquals(OptimizationDecision.REJECT, result.decision)
        assertTrue(result.reasons.any { it.contains("SECURITY_REGRESSION") })
        assertTrue(result.reasons.any { it.contains("rollback") })
    }

    @Test
    fun performanceRegressionRejectsProposal() {
        val result = AdaptiveOptimizationGate.assess(
            proposal(candidate = baseline.copy(errorRate = 0.02))
        )
        assertEquals(OptimizationDecision.REJECT, result.decision)
        assertTrue(result.reasons.any { it.contains("error rate") })
    }

    @Test
    fun insufficientSamplesRejectProposal() {
        val result = AdaptiveOptimizationGate.assess(proposal(samples = 20))
        assertEquals(OptimizationDecision.REJECT, result.decision)
        assertTrue(result.reasons.any { it.contains("evaluation samples") })
    }
}
