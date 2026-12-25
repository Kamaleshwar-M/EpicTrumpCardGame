# Test strategy

## Existing pure JVM test source
`app/src/test/java/com/epictrump/app/domain/GameEngineTest.kt` includes cases for valid/invalid size rules, equal seeded distribution and source preservation, seed variation, preparation assign/remove/order/reorder, identity-safe preparation lock and invalid lock attempts, Rank 1 caller, normal call/capture/next caller, caller/attribute rejection, 2/3/4 player ties, non-tied exclusion, repeated pot award, concurrent Clash claims, stale revisions, duplicate command IDs, card conservation, both exhaustion stops and completion.

`EpicTrumpCatalogueTest.kt` checks 100 entries, the 50/50 grouping, unique IDs and name/epic pairs, unset rank/stats, asset path convention, current missing production ranks within the approved 1..100 range, invalid rank sets and that validation does not reassign an approved mapping. `TimedGameEngineTest.kt` covers modes, timer start/expiry and serialization boundary, points, rank tie-break over full decks, exclusions and missing-rank safe stop. `AiPlayerAgentTest.kt` covers 1/2/3 AI player counts, difficulty action selection, Clash claims/selection, redacted hidden-information input, processor-based scoring/elimination, action rejection after elimination, and no action after match completion. `PreviewCardFactoryTest.kt` checks stable character Rank values and exactly one Rank 1 in supported preview deals. These tests are authored, not passing test evidence.

## Validation record
`.\gradlew.bat assembleDebug` succeeded on 2026-11-04. No unit-test task has been run. Compose UI-test and AndroidX instrumentation-test dependencies and an exit-flow UI-test source now exist; neither has been run. There is no physical-device manual QA record.

## Further coverage
When authorized, run the existing JVM tests. Add UI tests for navigation/recovery, catalogue search/filter, timer and lock errors, drag behavior, read-only swiping, caller-only controls, Clash state and engine-record result rendering. Add transport/persistence tests only when those components are implemented. Do not assert outcomes for unresolved exhaustion rules.


New authored tests: GameEngineTest.leaveRequestPausesAllPlayerCountsWithoutChangingCardOwnership, leaveDuringClashPreservesPotAndStopsWithoutAwardingIt, processorAcceptsOnlyOneLeaveRequestAndDeduplicatesRetry, and leaveRequestOutsideActivePhaseOrFromUnknownPlayerIsRejected; GameplayExitUiTest covers Home/Back, cancel/confirm, and Clash/Result visibility; CharacterReviewDataTest checks catalogue-to-manifest/prompt completeness and seven bounded, separately ranked, review-gated proposal records. These test sources were created or updated but not run.
