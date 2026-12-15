# Leftover fixes, 1.20.1-forge

- Base: `origin/1.20.1-forge` @ 5d73dc05cb984709eacbc4e37d0100b8ae34ea0c
- Fix branch: `fix/leftovers-weaponry-1.20.1-forge` @ d50a807e92b8765e05505ea9d758e45d6cd22227
- mod_version: 1.0.11 -> 1.0.12
- Jar (name exactly as Gradle produced it): `create_wt-forge-1.20.1-1.0.12.jar`
- sha256: `4802c63ab296ee640f0a7a179e9afcb962050d0ee1027e1bf6f97e02c4ae1a13`

## Commits
1. 9cf9529 Molten metals no longer flood the game log with missing block model warnings
2. d50a807 Version 1.0.12

## Bug: molten metal blocks had no blockstate file

Confirmed on base: `git ls-tree -d origin/1.20.1-forge src/main/resources/assets/create_wt/` lists only
`lang`, `models`, `textures`; `git ls-tree -r --name-only origin/1.20.1-forge | grep -c blockstates` = 0.

This branch registers **15** molten LiquidBlocks in `MoltenModBlocks.java` (not 13; the 1.21.1 log had 13):
gold, iron, aquite, charoite, diopside, pyrope, horizonite, brass, copper, diamond, netherite, steel, zinc, calorite, desh
(ids `molten_<metal>_block`).

Fix: for each one added
- `assets/create_wt/blockstates/molten_<metal>_block.json`: `{"variants":{"":{"model":"create_wt:block/molten_<metal>_block"}}}` (empty key matches every `level`, like vanilla water)
- `assets/create_wt/models/block/molten_<metal>_block.json`: particle only, `create_wt:block/fluid/<metal>/still`

All 15 metals already had `textures/block/fluid/<metal>/still.png`; none skipped. No png added or changed.
Fluid rendering itself is unchanged (fluids draw from the FluidType still/flowing textures, same paths).

## Checks

### File/JSON/texture check (throwaway script, not committed)
```
registered molten blocks: 15
block_id                     blockstate model  particle_png particle
molten_gold_block            True       True   True         create_wt:block/fluid/gold/still
molten_iron_block            True       True   True         create_wt:block/fluid/iron/still
molten_aquite_block          True       True   True         create_wt:block/fluid/aquite/still
molten_charoite_block        True       True   True         create_wt:block/fluid/charoite/still
molten_diopside_block        True       True   True         create_wt:block/fluid/diopside/still
molten_pyrope_block          True       True   True         create_wt:block/fluid/pyrope/still
molten_horizonite_block      True       True   True         create_wt:block/fluid/horizonite/still
molten_brass_block           True       True   True         create_wt:block/fluid/brass/still
molten_copper_block          True       True   True         create_wt:block/fluid/copper/still
molten_diamond_block         True       True   True         create_wt:block/fluid/diamond/still
molten_netherite_block       True       True   True         create_wt:block/fluid/netherite/still
molten_steel_block           True       True   True         create_wt:block/fluid/steel/still
molten_zinc_block            True       True   True         create_wt:block/fluid/zinc/still
molten_calorite_block        True       True   True         create_wt:block/fluid/calorite/still
molten_desh_block            True       True   True         create_wt:block/fluid/desh/still
FAILURES: 0

-- dangling create_wt texture refs in models --

dangling refs: 0
```
The dangling-reference scan covered all 365 model json files under `assets/create_wt/models` (every `textures` entry
in the `create_wt` namespace). Result: **0 missing pngs**. Nothing to list. (18 bucket models use `"base": "item/bucket"`,
a vanilla reference, not a create_wt texture.)

### Build
`JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./gradlew clean build --no-daemon` (Java 17 per `java.toolchain.languageVersion = 17` in build.gradle)
```
BUILD SUCCESSFUL in 6m 14s
12 actionable tasks: 12 executed
```
Jar contents: 15 `assets/create_wt/blockstates/molten_*_block.json`, 15 `assets/create_wt/models/block/molten_*`;
`META-INF/mods.toml` has `version="1.0.12"`, `license="All Rights Reserved"`.

### Commit author / attribution check
`git log origin/1.20.1-forge..HEAD --format='%an <%ae>%n%B'`
```
celsiusqc <63996164+zachsai@users.noreply.github.com>
Version 1.0.12

celsiusqc <63996164+zachsai@users.noreply.github.com>
Molten metals no longer flood the game log with missing block model warnings
```

## Not done / left for in-game test
- The original warnings are client-side (BlockStateModelLoader runs only on the client). They cannot be reproduced on a
  headless server. **The client log check is left for the in-game test; it has not been seen fixed.** To check: launch the
  client with this jar, open latest.log, search for `molten_`; expect zero "missing model for variant" lines.

## Headless dev server (added after first push)
`JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./gradlew runServer --no-daemon --args nogui` (offline mode, default world)

- Attempt 1 used a flat world setting I chose (`level-type=minecraft:flat` with no generator settings). Vanilla logged
  `No key layers in MapLike[{}]` and spawn preparation hung at 20%; stopped by the 10 minute time box. That was my
  config, not the mod. Mod and data loading finished before the hang with 0 create_wt/create_weaponry errors.
- Attempt 2 (default world):
```
[09:07:11] [Server thread/INFO] [minecraft/DedicatedServer]: Done (21.215s)! For help, type "help"
create_wt/create_weaponry ERROR+WARN lines: 0
```
  The `stop` command piped in did not reach the server through Gradle, so the run ended at the 560s `timeout` (exit 124)
  after the server had been up for several minutes. Only process involved was the one this run started; it exited.
- Across both runs the only create_wt line at WARN or above was the normal first-run notice
  `Configuration file .../run/config/create_wt-common.toml is not correct. Correcting` (config file did not exist yet).
- Network: blocked hosts during the server run were update checkers of dev-only mods
  (gh.tamaized.com, mrcrayfish.com, adastra.terrarium.earth). No Maven host was blocked; the build was unaffected.

Reminder: the blockstate warnings are client only. Server success does not prove them fixed; confirm in game.
