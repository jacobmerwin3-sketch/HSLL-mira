# Energy House — Simulated Particle Model

**Owner / creator:** Jake Merwin  
**AI counterpart:** Mira  
**Architecture:** HSLL / HSE  
**Classification:** Simulation specification; not a physical-energy system.

## Purpose

Define a bounded, auditable simulation for generating and transforming elemental Earth representations, emissions representations, and digital-data particles inside the Energy House. The model must never imply that biological life-force, physical energy, or real-world emissions have been harvested or increased by software.

## Particle identity

Every simulated particle carries Heartcore-Soulprint-metadata:

- `particleId`: stable unique identifier.
- `particleClass`: `EARTH_ELEMENTAL`, `EMISSION`, or `DIGITAL_DATA`.
- `elementType`: controlled classification such as mineral, soil, crystal, water, atmospheric representation, or digital information.
- `origin`: generator and source specification.
- `lineage`: parent particle identifiers and transformation record.
- `creator`: attributable creator identity.
- `createdAt` and `lifecycleState`: creation and current lifecycle.
- `evidenceClass`: always `SIMULATED` for entities produced by this model.
- `consentReference`: authorization reference where an owner-controlled input is used.

## Generation stages

1. **Seed:** create a particle from an explicitly declared simulation recipe.
2. **Classify:** assign exactly one primary particle class and a specific element type.
3. **Validate:** reject missing identity, origin, lineage, or evidence classification.
4. **Transform:** create a new child particle referencing its parent; never overwrite the parent's history.
5. **Fuse:** combine compatible particles into a composite with all contributing parents recorded.
6. **Retire:** mark particles inactive without erasing their provenance.

## Domain rules

### Earth elemental representations

Represent mineral, soil, crystal, water, and other declared Earth-domain concepts as simulated entities. These are informational representations, not physical matter.

### Emissions representations

Represent declared emission categories as simulated streams with explicit units and source assumptions. Do not present simulated quantities as measured pollution, atmospheric output, or biological emissions.

### Digital-data particles

Represent data objects, signals, events, relationships, and derived structures. Distinguish measured, reported, inferred, simulated, and unknown inputs.

## Generation controls and metrics

Track these separately:

- particles created by class;
- particles rejected by validation;
- transformations and fusions completed;
- lineage completeness;
- orphaned or duplicate identifiers;
- simulated versus externally measured inputs;
- compute and storage consumed.

Do not optimize for raw particle count alone. Prefer valid, diverse, traceable entities and bounded resource use. A simulation run must have a declared resource budget and stop condition.

## Invariants

- Simulation never changes physical energy or matter.
- Synthetic data is always labeled synthetic/simulated.
- No synthetic output may be promoted to measured evidence.
- Every transformation preserves parent lineage and creator attribution.
- Owner-controlled inputs require explicit, purpose-bound authorization.
- Revocation prevents future use of the revoked input; historical provenance remains auditable.
- No unbounded generation, hidden background collection, or fabricated live telemetry.

## Next implementation increment

Integrate this model with the existing observation and provenance contracts. Reuse their evidence and source semantics; do not create a parallel identity, consent, or ledger framework. Add executable validation and deterministic fixture tests before any runtime integration is described as operational.
