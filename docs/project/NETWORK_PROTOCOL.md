# Network Protocol

Planned transport: NSD discovery plus TCP on the same Wi-Fi/hotspot LAN; manual connection fallback. Protocol messages are versioned and include session ID, sender ID, monotonically increasing expected session revision, command ID, and payload.

The implemented HostCommandProcessor is transport-independent. A future host adapter must serialize accepted receive-queue commands through its synchronized boundary and pass the sender identity from the authenticated connection rather than trusting a payload identity. The host rejects stale revisions, duplicate command IDs are idempotent, reused IDs with different contents are rejected, and invalid or out-of-phase commands do not mutate the session. A successful state transition advances revision exactly once.

Timed sessions store a monotonic gameplay start/deadline in the authoritative session. A future network host must own that clock and serialize expiry with commands using the same boundary; client countdowns are presentation only. Timer expiry chooses by points, then by the lowest Rank among each active player's remaining cards. Rank ties require a complete globally unique 100-character Rank catalogue within the approved 1–100 range. Local timer arbitration is implemented, but no remote/server clock is present.

Only the active caller may submit a normal attribute call. Only tied players may submit CLASH claims; the first valid request linearized by the host processor wins. Commands never carry client-declared outcomes. Client snapshots must omit opponents' future cards.

Transport implementation, authentication, persistence, retransmission, and protocol serialization are not implemented. Android 17/API 37 local-network permission handling is required.
