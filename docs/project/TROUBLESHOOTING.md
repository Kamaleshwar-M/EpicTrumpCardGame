# Troubleshooting

- Missing artwork is expected until the manifest's WebP asset exists under `app/src/main/assets/cards/`; `CharacterArtwork` renders a fallback.
- Synthetic preview scores and rank values are demo-only and are not production catalogue content.
- An accepted exit request returns to Home and pauses the local preview with an owner-decision notice. It does not remove a player or award a winner.
- A rejected gameplay command should leave the current route active and show feedback; check the displayed session revision and current phase.
- Build/SDK/ADB procedures are documented in [developer setup](../development/DEVELOPER_SETUP.md), [debugging](../development/DEBUGGING_GUIDE.md), and [phone setup](../development/ANDROID_PHONE_SETUP.md). This guide does not imply current source was built or run.
