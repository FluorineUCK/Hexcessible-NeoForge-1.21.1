# NeoForge / Hex Casting pre53 port

Minecraft **1.21.1**, NeoForge **21.1.234**, Java **21**, Hex Casting **0.12.0-devel-pre-53** exactly.

Upstream: https://github.com/tizu69/hexcessible.git

Accepted upstream commit: `8f40fb93d2c30b42f145c3ccfd3a9a4195b36adb`. Previous published branch is retained as `pre39`; this branch starts at `bc500b959f96b23451f614180e0ef8fc437da4e1`.

## Release artifacts

| Mod ID | File | SHA-256 |
|---|---|---|
| `hexcessible` | `hexcessible-0.3.2-devel.jar` | `246e86cd6bb720f31e3e45648cf036c5fbcae644c9c102ac0ac99fc87563cca5` |

## Building

This source tree mirrors the validated development project. Third-party JARs and local Gradle caches are intentionally not committed. Existing `libs/` references and sibling-workspace build inputs must be supplied as declared by the Gradle scripts; an empty standalone clone is not claimed to be a complete offline build environment. The Release contains the validated ordinary runtime JAR(s), not API/source/test JARs.

Upstream CI workflows targeting other loaders are omitted from this publication branch rather than allowed to publish unrelated artifacts.

## Verification

Per-mod core tests were completed in the development workspace. The frozen cohort additionally passed dedicated-server/real-client loading, registered dynamic-registry spell execution, TCP interaction, and native save/new-JVM restore. This is not an assertion that every possible gameplay permutation was tested.

## Documentation and attribution

Original root licenses and attributed `upstream-docs/` are retained. That directory preserves the historical documentation snapshot from the prior publication; the accepted current source commit is stated above. Inherited upstream build/loader instructions may describe a different platform.


## Runtime dependency declarations

These rows are extracted from the released JAR metadata; the tested cohort uses NeoForge 21.1.234 even when a declaration allows an earlier minimum.

| Mod | Dependency | Type | Version range | Side |
|---|---|---|---|---|
| `hexcessible` | `neoforge` | required | `[21.1.111,)` | CLIENT |
| `hexcessible` | `minecraft` | required | `[1.21.1,1.21.2)` | CLIENT |
| `hexcessible` | `hexcasting` | required | `[0.12.0-devel-pre-53]` | CLIENT |
| `hexcessible` | `cloth_config` | required | `[15.0.130,)` | CLIENT |
| `hexcessible` | `patchouli` | required | `[1.21.1-92,)` | CLIENT |
