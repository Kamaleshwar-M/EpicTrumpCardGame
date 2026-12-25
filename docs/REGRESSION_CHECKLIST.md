# Regression checklist

Run only when authorized; mark each item with build/device/date and keep unrun items unclaimed.

- [ ] Debug build completes with configured wrapper/SDK/JDK.
- [ ] Existing JVM tests pass (currently authored but not run).
- [ ] App starts to Home; every navigation/back route remains available.
- [ ] Create screen enables only legal deck sizes and displays equal distribution.
- [ ] Preparation timer lasts 45 seconds; Ready does not accelerate it.
- [ ] Number assignment/removal, numbered-first ascending order, stable unnumbered order and numbered-only dragging remain correct.
- [ ] Engine lock errors remain recoverable; exact dealt-card identity is preserved.
- [ ] Rank 1 selects caller; only caller can call; swipe remains read-only.
- [ ] Normal result values/winner come from `RoundRecord`; card conservation holds.
- [ ] Tie, tied-only claims, repeated Clash, revision rejection, and full pot collection remain processor/engine-owned.
- [ ] Zero-card players are eliminated after resolution; sole active player wins; an unresolvable multi-player Clash preserves the pot and stops for owner decision.
- [ ] Voluntary exit excludes only the remaining deck, preserves contributed pot cards, and blocks same-match rejoin.
- [ ] Each normal winner/final Clash winner earns one point; ties and exits earn none; repeated/duplicate commands cannot award twice.
- [ ] Each selected timer duration starts at gameplay, spans navigation/rounds/Clash, and is serialized with commands; Endless has no deadline.
- [ ] Timer expiry standings use points then the lowest Rank in each active player's entire remaining deck; missing production ranks/range stops without a fabricated winner.
- [ ] Collection search/epic filters, no-results state, details and artwork fallback work.
- [ ] Preview data remains visibly synthetic; production catalogue data stays unset.
- [ ] Join/settings/billing labels do not imply features that are not implemented.
- [ ] If device QA is performed, record Android/device version and evidence; do not infer from a compile build.
