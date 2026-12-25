# Release guide — future work

**Release signing and distribution are not configured.** The current output is a debug APK for local development. No production keystore, release build validation, App Bundle, Play listing, privacy/data-safety review, approved production card data/art, billing, ads, or store distribution is present.

Before a release task is authorized, owner/product decisions and implementation are still needed for final ranks/attributes, exhaustion behavior, artwork rights/direction, local-network permissions and privacy, persistent state, monetization and supported devices. Then define release variants, signing secrets outside source control, artifact verification, versioning, privacy disclosures, QA matrix and rollback/support process.

Never check keystore/passwords or production advertising/billing IDs into Git. Use a separate, explicitly authorized release process; do not describe a successful debug build as a release validation. See [future proposals](../project/PROJECT_REQUIREMENTS.md) and [implementation status](../project/IMPLEMENTATION_STATUS.md).
