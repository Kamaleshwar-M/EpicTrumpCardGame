# Card design specification

A domain `CharacterCard` contains ID, name, epic, artwork asset path, positive rank, integer attribute map and optional description. `CatalogueCharacter` stores the same catalogue identity and path but nullable rank and values until owner-approved production data exists.

The Compose card face shows artwork or a fallback, name, epic label, rank and up to six attribute map entries. Gameplay uses the first card in a player's deck; swiping changes the inspected card only. Result values are shown from `RoundRecord`. The same source image is cropped into different responsive image boxes; see [the sizing audit and proposed art spec](ARTWORK_GUIDELINES.md#source-sizing-and-reuse-audit).

The six configured keys are POWER, SPEED, WISDOM, STRATEGY, COURAGE and DEVOTION. Rank is never a selectable attribute. Preview values are synthetic and must not enter the production catalogue. Artwork references are `cards/<id>.webp`. The proposed 2:3 master dimensions and crop-safe composition are documented in [artwork guidelines](ARTWORK_GUIDELINES.md); they still need owner approval.

## Artwork availability
The current card loader expects `cards/<catalogue-id>.webp`; no finished image assets are present. See [manifest](ARTWORK_MANIFEST.md) and [prompt briefs](CHARACTER_ARTWORK_PROMPTS.md). Names/values remain separate UI content; art must not embed text, attributes, ranks, logos, or watermarks.
