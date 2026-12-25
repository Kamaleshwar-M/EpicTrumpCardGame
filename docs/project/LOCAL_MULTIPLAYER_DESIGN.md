# Local Multiplayer Design

V1 uses a host-authoritative session over a user-established Wi-Fi/hotspot LAN. NSD discovery advertises a session; manual IP/port entry is the fallback. A TCP connection carries versioned, sequenced messages with session IDs, player IDs, and idempotency keys.

The host validates commands against the current phase and applies each action once. State snapshots include the pending pot and revision. On reconnect, the client requests the latest snapshot. Permanent host loss ends the session safely; host migration is out of scope.

Clients receive only their own future cards and public state; the host retains all private decks. Transport authentication/session tokens and message validation are required before release.
