# Glossary

- **Card identity:** Stable card ID plus its expected immutable data, tracked by the session conservation invariant.
- **Caller:** Player allowed to choose the normal-round attribute.
- **Clash:** Repeated comparison among only players tied for the highest value.
- **HostCommandProcessor:** Synchronized local boundary that checks command IDs/revisions, applies engine actions and owns the authoritative preview session.
- **Pending pot:** All cards accumulated from unresolved ties.
- **Preview data:** Deterministic synthetic rank/stat inputs for demonstrating engine transitions; not final game data.
- **Rank:** Separate special field; rank 1's holder starts as caller.
- **RULE_DECISION_REQUIRED:** Explicit safe stop with no invented winner/outcome.
- **OWNER_REVIEW_REQUIRED:** Proposed score status before explicit owner approval.
