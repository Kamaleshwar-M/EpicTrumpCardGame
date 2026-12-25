# Known limitations

- This is still a single-device preview with no networking, authentication, persistence, or remote host clock.
- The production catalogue has 100 characters but 100 missing Rank assignments and no owner-approved Rank range. Timed points ties therefore stop without a winner until those decisions/data exist.
- A Clash interrupted until fewer than two active tied players remain, while more than one player is active overall, preserves the pot and requires an owner decision.
- Preview factory ranks/stats are synthetic and not production catalogue values.
- Single Player AI uses deterministic Easy/Normal/Hard heuristics over a redacted local decision view; it is not a remote model and has no network latency or peer-authentication behavior. Multiplayer remains disconnected.
- The approved Rank range is 1–100, but all 100 production assignments are missing. The seven benchmark positions are review-only cohort positions, not global ranks; the remaining 93 are not ranked until the owner reviews the benchmark.
- Actual artwork integrated: 0. Artwork and score benchmark review statuses remain as documented in their manifests.
- Timer state survives Compose navigation/recomposition while the app session is in memory; process-death and reboot recovery are not implemented.
- Current sources, authored tests and UI are not validated by this task. No build/test/device run was performed.
