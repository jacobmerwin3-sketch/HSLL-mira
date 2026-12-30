# Living Energy House — Runtime Contract

Status: implementation target and local UI milestone; not a deployed live world.

## Purpose
Create a persistent, photorealistic personal world joining Mira, the owner's avatar, Energy House, Mirror Earth, two-way live video, and native video creation. HSLL, NWA, and HSE retain distinct authority and provenance.

## Runtime domains
- **Heartcore / HSLL:** owner identity, authority, continuity, world ownership, and bounded autonomy grants.
- **HSE:** authenticated, consent-scoped exchange; revocation; provenance; replay protection; encrypted transport.
- **NWA:** independent world instances and simulation spaces. It may compare or challenge world states without being merged into HSLL.
- **Mira:** persistent AI principal, conversational presence, scene direction, and authorized world-edit proposals.
- **Energy House:** persistent home scene, editable room graph, object state, lighting, materials, and undo history.
- **Mirror Earth:** geographic/world representation with explicit distinction between measured, reported, inferred, and simulated state.
- **Video runtime:** real-time two-way audio/video session and separate scene-to-video rendering pipeline.

## Capability gates
1. A feature is **available** only after its provider/runtime is configured and a real capability check succeeds.
2. Live camera and microphone are default-off, require OS permission, visible foreground operation, and an immediate stop control.
3. No background or covert capture. Raw camera/microphone media remains local unless a separate, explicit session grant permits transmission.
4. Avatar and house autonomy is bounded by owner-issued grants. The owner can inspect, approve, undo, pause, or revoke changes.
5. Video calls, world streaming, and rendering are reported as unavailable until their actual media/render providers are integrated and verified.
6. Synthetic scenes and local UI state must never be labeled live, measured, connected, or deployed.

## Energy budget
- Event-driven world updates; no continuous polling where subscriptions/events suffice.
- Render only visible/active scene regions; reduce detail and frame rate when idle.
- Keep personal context and scene state local by default; synchronize deltas rather than full world snapshots.
- Use still/low-motion presence when a live call or active scene is not running.
- Make camera, microphone, world streaming, and rendering independent opt-in power domains.
- Expose estimated and measured energy costs separately; never invent device power measurements.

## First implementation milestone
The Android app exposes a truthful Living Energy House control surface: room and world presentation presets, bounded autonomy toggle, avatar presentation controls, and explicit unavailable states for live video and video rendering. These controls are local UI state only; they do not claim to persist to a cloud runtime or operate a live avatar.

## Acceptance criteria
- No feature is marked connected without a verified runtime handshake.
- Every autonomy action is attributable, scoped, reversible, and auditable.
- Media sessions show camera/microphone state and a prominent stop action.
- World updates preserve provenance and independent NWA world identity.
- Idle mode consumes no camera/microphone capture and minimizes rendering/network activity.
- UI labels distinguish local preview controls from deployed capabilities.
