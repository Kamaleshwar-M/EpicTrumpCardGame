## 2026-12-25 — Documentation structure and entry points
- Grouped the project’s architecture, gameplay, catalogue, development/QA, and project-status documents into topic folders under docs/.
- Rewrote README.md as a concise project overview and setup entry point, refreshed AGENTS.md with current architecture/rule boundaries and agent workflow, and rebuilt docs/README.md as the central index.
- Updated the project-structure guide and repaired internal links and dataset references after the moves.
- No source/gameplay changes. No builds or tests were run; local documentation links were checked.
# Changelog

## 2026-11-04 — Complete global Rank proposal and image sizing audit
- Added a 100-character global Rank proposal dataset with unique proposed ranks 1–100, individual story justifications, episode/source locators where established, confidence labels, and `OWNER_REVIEW_REQUIRED` status. Preserved the seven benchmark characters' relative order. Production catalogue assignments remain unchanged and unset.
- Updated ranking method, benchmark metadata, catalogue/status/roadmap/README/agent guidance to separate proposals from approved runtime data and note source tradition/edition limitations.
- Inspected all `CharacterArtwork` call sites. Documented responsive/fixed image container sizing, `ContentScale.Crop`, clipping, text overlays, asset paths, missing assets, and the absence of a Clash image. Proposed an owner-review artwork spec: opaque 2:3 1024 × 1536 WebP around quality 90 with a crop-safe three-quarter portrait.
- No builds, tests, app launches, emulator runs, image generation, or production Rank integration were performed. Ranking/source comparisons and artwork rendering remain owner-review/unverified.

## 2026-11-04 — Single Player AI and story Rank benchmark
- Added Game Type selection and Single Player setup for one human versus 1–3 AI opponents, all existing modes, and Easy/Normal/Hard difficulty. AI acts through the existing host processor and engine using a redacted decision view; no separate rules engine or networking was added.
- Wired the selected AI difficulty through the setup Continue action and corrected the timed Rank tie documentation to reflect the approved 1–100 range while production assignments remain absent.
- Made synthetic preview Rank stable by character identity and ensured the Rank 1 preview card is included in supported deals, so AI/human copies share the same preview Rank. Production catalogue ranks remain unset.
- Recorded the owner-specified 1–100 Rank range and prepared a seven-character story-based benchmark with source-linked episode evidence, `OWNER_REVIEW_REQUIRED` status, and cohort-relative positions only. The other 93 characters remain unranked pending owner benchmark review.
- Added AI, hidden-information, player-count, elimination/completion, preview-rank, catalogue-validation, and timed-rank test source. No builds/tests/app were run; implementation remains unverified.

## 2026-11-04 — Elimination, timed modes, points and Rank tie-break
- Added active-player elimination with remaining-deck exclusion, preserved pending Clash pot, zero-card elimination, sole-survivor victory, points, timed modes, synchronized timer expiry and engine-owned standings.
- Added Rank catalogue validation without assigning ranks or inventing a range. At that time the Rank range had not yet been specified; the later owner instruction set it to 1–100. Production catalogue still has 100 missing Rank assignments; tied timed results safely stop pending owner data.
- Updated rules, architecture, catalogue, UI, QA and status documentation to match the confirmed behavior and remaining Clash stalemate/rank limitations.
- Authored source tests for elimination, scoring, modes, timer boundaries, standings and Rank validation. No build or tests were run; this phase remains unverified.
- This entry supersedes the earlier “Exit decision boundary” entry below; that entry records the state before owner approval of the exclusion rule.

## 2026-11-04 — Compose pointer consume compilation fix
- Removed the invalid `androidx.compose.ui.input.pointer.consume` imports from GameplayScreens.kt and PreparationPreviewScreen.kt while retaining existing `change.consume()` gesture calls.
- `.\gradlew.bat assembleDebug` succeeded with Gradle 9.6.0; no application or emulator was launched.

## 2026-11-04 — AGP 9 built-in Kotlin compatibility
- Removed the redundant org.jetbrains.kotlin.android plugin declaration and app-module application; Kotlin compilation now uses AGP 9.5.0 built-in Kotlin support.
- Preserved the Kotlin Compose compiler plugin and existing Java/Kotlin 17, compileSdk 37, and targetSdk 37 configuration.
- Debug build reached Kotlin compilation; it remains blocked by unresolved `consume` references in GameplayScreens.kt and PreparationPreviewScreen.kt.

## 2026-11-04 — Preview and UI error-state hardening
- Replaced zero-valued preview cards with deterministic, visibly synthetic data that can demonstrate a normal win, tie, repeated Clash, and engine Game Over by choosing POWER and leaving preparation order unchanged.
- Kept the host command processor authoritative; rendered state is derived from its snapshots and UI commands carry the displayed revision.
- Added caller, phase, stale-revision, invalid-attribute, and generic rejection feedback on Gameplay and Clash.
- Added retryable preparation lock errors, duplicate-submission protection, and recovery navigation for missing session/result states.
- Added sequential card reveals followed by animated engine-record value comparisons, plus collection no-results feedback.
- No tests or builds were run; UI remains compiler/runtime unverified.

## 2026-11-04 — UI and catalogue foundation
- Added Compose navigation, theme, Home/Create/Join/Waiting/Preparation/Gameplay/Result/Clash/Game Over/Collection/Details/Help/Settings surfaces.
- Added the supplied 100-character catalogue with unset rank/stat values and predictable local artwork paths with fallback.
- Added preview-only card data to exercise the unchanged engine; Join Game does not simulate networking.
- Added PreparationOrder generic catalogue adapter and drag reorder/assigned-number refresh.
- Added catalogue and drag helper unit test source. Tests and builds were not run.

## 2026-11-04 — Core engine hardening
- Added fixed dealt-card identity records, exact ownership validation, configuration checks, and revision tracking to GameSession.
- Hardened preparation locking against invalid configuration, substituted cards, missing cards, duplicate cards, wrong phases, and repeated locking.
- Added HostCommandProcessor for synchronized, revision-checked, idempotent host command application.
- Added explicit normal-round exhaustion decision state while preserving the pending cards and avoiding a fabricated outcome.
- Added pure JVM GameEngineTest coverage; tests were not run.

## 2026-11-04 — Initial foundation
- Created the initial Android Kotlin/Compose project and branded home shell.
- Added pure Kotlin deck configuration, distribution, preparation ordering, and host-side game transition engine.
- Added initial rules, architecture, local networking, catalogue, UI, monetization, testing, build, and status documentation.
- No builds or tests run.

## 2026-11-04 — Exit decision boundary, artwork prompts, and scoring benchmarks
- Added active-game Home/Back confirmation and a domain/host-processor request path. Requests pause as `RULE_DECISION_REQUIRED` / `PLAYER_ELIMINATION_CARD_OWNERSHIP` and preserve decks/pot; final elimination outcomes remain unresolved.
- Added explicit paused-exit feedback in Clash, 100 artwork prompt briefs and manifest generation/review states, and seven data-only Valmiki–Vyasa benchmark score proposals marked `OWNER_REVIEW_REQUIRED`.
- Added/updated gameplay, artwork, scoring and contributor documentation. No images were generated or integrated; remaining 93 characters were not scored pending benchmark review.
- Tests/builds/app/emulator were not run by instruction. Source and documentation changes remain unvalidated.
- Expanded `.gitignore` to exclude Gradle/Kotlin caches and generated build directories so local build outputs are not included in Git handoff.
