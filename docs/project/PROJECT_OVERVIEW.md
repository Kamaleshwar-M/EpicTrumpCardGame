# Project overview

EPIC TRUMP is an Android card game concept based on a 100-character Ramayana and Mahabharata collection. A match compares one selected card attribute at a time. Players collect cards into their decks; ties create a pot and a repeated, tied-player-only Clash sequence.

The implementation stage is an early, single-device Compose presentation preview. It has a pure Kotlin rules engine, a host command processor, a synthetic-data preview flow, catalogue browsing and navigation. The preview can exercise game transitions, but it does not connect real players or protect private opponent decks over a network. There is no persistence or release signing setup.

Production card ranks, six attribute values and original artwork have not been approved or supplied. Preview values are deterministic demonstration inputs, not game balance data. The engine explicitly stops when normal-round or tied-player exhaustion needs an owner rule decision.

Start at [README](../../README.md). Read [implementation status](IMPLEMENTATION_STATUS.md) for current validation evidence and [docs index](../README.md) to find topic guides.
