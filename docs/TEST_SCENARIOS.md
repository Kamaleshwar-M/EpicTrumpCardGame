# Manual test scenarios

Expected results are source-inspected; Actual and Status remain blank until QA runs each scenario. Record build/device and evidence in the bug report if a case fails. Do not infer unresolved exhaustion outcomes.

| ID | Test / priority | Preconditions and steps | Expected result (source-based) | Actual result | Status |
| --- | --- | --- | --- | --- | --- |
| CAT-01 | Catalogue count and groups / P1 | Open Collection; inspect All and each epic filter. | 100 names total; 50 in each group; filters show matching epic. |  | Not run |
| CAT-02 | Search and empty state / P2 | Search an exact name, then an impossible name. | Matching cards filter by name; empty results message appears. |  | Not run |
| CAT-03 | Details and fallback / P2 | Open any card detail with no art asset. | Correct name/epic, unset rank/values, visible artwork fallback. |  | Not run |
| NAV-01 | Main navigation / P1 | Visit Home links and back controls. | Create, Join, Collection, How to Play, Settings routes render; back returns. |  | Not run |
| NAV-02 | Join is a placeholder / P1 | Open Join. | No sessions found; discovery disabled; no fake connection. |  | Not run |
| DECK-01 | Valid/invalid size choices / P1 | Create; cycle player count and totals. | Valid size sets follow 2/3/4 player rules; cards each is equal. |  | Not run |
| PREP-01 | Timer and Ready / P1 | Start preparation and tap Ready repeatedly. | Timer lasts full 45 seconds; Ready cannot bypass. |  | Not run |
| PREP-02 | Number assignment/removal / P1 | Tap cards in different order; tap one again. | Unique next numbers assign/remove; final numbered cards ascend. |  | Not run |
| PREP-03 | Numbered drag / P1 | Number two cards, then try moving numbered and unnumbered cards. | Only numbered cards reorder; assigned order refreshes; unnumbered relative order stays stable. |  | Not run |
| PREP-04 | Lock recovery / P1 | Wait for expiry; if a failure is surfaced, choose Retry. | Duplicate submissions are guarded; failures show feedback; deck marked locked only on accepted engine transitions. |  | Not run |
| GAME-01 | Rank 1 and caller-only call / P1 | Start preview; inspect caller and attribute controls. | Rank 1 holder is caller; only caller control is enabled; only top card can be called. |  | Not run |
| GAME-02 | Swipe is inspection / P1 | Swipe through cards, then return to first. | Position indicator changes; future card is not played or moved. |  | Not run |
| GAME-03 | Normal round and collection / P1 | Choose a valid attribute. | Result record shows revealed cards/values; winner/caller and card collection match engine state. |  | Not run |
| CLASH-01 | Two-/multi-player tie / P1 | Choose the scripted POWER path or continue until a tie. | Pot includes played cards; only highest-tied players are listed as participants. |  | Not run |
| CLASH-02 | Claim and repeat / P1 | On Clash, claim then select an attribute; repeat tie if demo path permits. | One claim proceeds; only claimant chooses; pot carries forward; final winner receives accumulated pot. |  | Not run |
| CLASH-03 | Deck exhaustion / P1 | Reach or construct a rule-decision state when authorized. | Pending pot preserved; no invented winner/elimination. Owner decision required. |  | Not run |
| ERR-01 | Missing session/result / P2 | Exercise recovery route if preview state is absent. | Recovery action leads to available room/gameplay/Home path. |  | Not run |
| ERR-02 | Rejected command feedback / P2 | Use a stale/invalid command only in an appropriate test harness. | Reason is surfaced and screen remains; engine rules are unchanged. |  | Not run |
| GAME-04 | Game Over / P1 | Follow the complete scripted preview if reachable. | Winner is engine-sourced; if elimination or timer expiry ends the match with a pot, preserve and show its count. |  | Not run |
| EXIT-01 | Leave/elimination / P1 | Leave from a match with cards remaining; retry as eliminated player. | Deck moves to excluded cards, pending pot is unchanged, eliminated player cannot act/rejoin; 2-player leave ends with remaining player. |  | Not run |
| EXIT-02 | 3/4-player continuation / P1 | Leave one player in 3- and 4-player fixtures. | Remaining two/three active players continue; card identities remain conserved. |  | Not run |
| SCORE-01 | Winning call points / P1 | Resolve normal, tied, repeated Clash, final Clash and exit transitions. | Exactly one point for normal winner/final Clash winner; no points for ties/intermediate ties/exit; duplicate command does not award again. |  | Not run |
| TIMER-01 | Modes and start / P1 | Choose every mode; note timer through preparation and gameplay navigation. | Durations 300/600/900/1800 seconds start only when gameplay begins; Endless has no countdown; deadline does not reset across routes. |  | Not run |
| TIMER-02 | Expiry and standings / P1 | Use deterministic engine fixtures at/around deadline. | Higher points wins; tied points use lowest Rank across each full active deck; pot, excluded cards and eliminated players are ignored; invalid catalogue stops without winner. |  | Not run |
| RANK-01 | Production Rank validation / P1 | Validate the current 100-entry catalogue against 1..100. | Reports 100 missing ranks within the approved range; does not fabricate values. |  | Not run |
| AI-01 | AI counts and difficulty / P1 | Create Single Player with 1, 2, then 3 AI opponents and each difficulty. | Session has one human and the selected AI count; mode/difficulty appear; all roles use shared engine rules. |  | Not run |
| AI-02 | AI actions and Clash / P1 | Continue a preview through AI caller and tied-player turns. | AI selects using own card/public history, claims only when tied, submits through host processor, and result reflects engine record. |  | Not run |
| AI-03 | Hidden information and elimination / P1 | Inspect AI decision input in tests; eliminate an AI; retry an AI action after elimination/end. | View omits other players' card data; duplicate/stale actions do not double-score; eliminated/completed AI cannot act. |  | Not run |
