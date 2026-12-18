# Create Weaponry Tinkering 1.20.1 Forge: Create 6 vs Create 0.5.1 boot check

Result: **both boots are clean for create_wt.** The mod loads, reaches Done, and stops cleanly on
Create 6.0.8 and on Create 0.5.1.j. Zero recipe parse errors. The same 194 create_wt recipes load on
both. No code change is needed. No source file was changed.

## What was tested

- Branch `1.20.1-forge`, tip `7233798766ae6c0bb51bafcbb75f4bba91533eb3` (matches the expected merge of PR #18)
- `gradle.properties`: `mod_version=1.0.12`
- Build: `JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./gradlew clean build --no-daemon`
  (OpenJDK 17.0.21.1, Gradle 8.1.1 wrapper). BUILD SUCCESSFUL in 21m 50s (first run includes the
  ForgeGradle decompile setup). Working tree stayed clean.
- Branch build: `build/libs/create_wt-forge-1.20.1-1.0.12.jar`, 789458 bytes,
  sha256 `eb436ab82715cafaeec9b783d9105fc2820d82a531044c59bf30e8e8d26c2827`
- Public Modrinth file: `create_wt-forge-1.20.1-1.0.12.jar`
  (https://cdn.modrinth.com/data/AwyCtnoK/versions/iNVCd7Hw/create_wt-forge-1.20.1-1.0.12.jar),
  789459 bytes, sha256 `8cb920ea7eee65e8eb1bed7eb761c14ade78ac944c1e39bc2443c0b4c47e1797`
  (same sha256 as recorded on `verify/release-weaponry-1.20.1-forge-1.0.12-results`).
- The two jars differ only in `META-INF/MANIFEST.MF` `Implementation-Timestamp`
  (2026-12-18 vs 2026-12-16). Every other file in the jar is byte-identical (per-file sha256 compare).
- **Jar used on the servers: the public Modrinth jar** (what players download).

## Recipes in the jar

`data/create_wt/recipes`: **350** json files. Top-level `type` counts:

| Type | Count |
|---|---|
| create:filling | 153 |
| minecraft:crafting_shapeless | 109 |
| forge:conditional | 50 (all wrap minecraft:crafting_shapeless: 30 cp_tweaks, 15 create_sa, 5 alloyed) |
| create:mixing | 15 |
| minecraft:stonecutting | 11 |
| minecraft:crafting_shaped | 10 |
| create:pressing | 2 |

Create recipe types total: **170** (filling 153, mixing 15, pressing 2). No other `create:` types are used
(no crushing, cutting, compacting, deploying, milling, splashing, haunting, sandpaper_polishing or
sequenced_assembly).

Other recipe folders in the jar: `data/minecraft/recipes` 25 (15 vanilla tool overrides gated by
`enableVanillaRecipeOverwrite`, 10 disabled), and `alloyed` 5, `blue_skies` 25, `cp_tweaks` 30,
`create_sa` 15 (all disabled with a `disablethis` mod_loaded condition).

Expected with no optional mods and default config: 194 create_wt recipes load, 156 are skipped by
design (100 need blue_skies, 3 ad_astra, 1 cp_tweaks, 1 alloyed, 1 immersiveengineering, plus the 50
forge:conditional ones whose mods are absent).

Expected loaded by type: filling 97, mixing 10, pressing 2, shapeless 64, stonecutting 11, shaped 10.

## Server setup

- Forge `1.20.1-47.4.29` (latest 47.x), installer from maven.minecraftforge.net, `--installServer`,
  Java 17, `eula=true`, `online-mode=false`, `level-seed=1`, `nogui`. Fresh temp dir per boot.
- Started headless, waited for `Done`, sent `stop`. Every boot exited with code 0.
- Create bundles its libraries with Jar-in-Jar, so only the Create jar was placed in `mods/`.

| Boot | mods/ folder | Loaded mod versions (from debug.log) |
|---|---|---|
| A | `create_wt-forge-1.20.1-1.0.12.jar`, `create-1.20.1-6.0.8.jar` (sha256 `6fbb910c...d9b0`, Modrinth) | minecraft 1.20.1, forge 47.4.29, create 6.0.8, create_wt 1.0.12, flywheel 1.0.5, ponder 1.0.91, mixinextras 0.4.1, Registrate MC1.20-1.3.3 (bundled) |
| B | `create_wt-forge-1.20.1-1.0.12.jar`, `create-1.20.1-0.5.1.j.jar` (sha256 `a18763be...f932`, Modrinth) | minecraft 1.20.1, forge 47.4.29, create 0.5.1.j, create_wt 1.0.12, flywheel 0.6.11-13, Registrate MC1.20-1.3.3 (bundled) |

Create 6.0.8 needs forge [47.1.3,), flywheel [1.0.0,2.0), ponder [0.8,); all bundled.
Create 0.5.1.j needs forge [47.1.3,), flywheel [0.6.11,0.6.12); bundled.
No Blue Skies, Ad Astra, cp_tweaks or other mods.

Control boots (Create only, no create_wt) were also run, for the recipe count method below:
C = Create 6.0.8 alone, D = Create 0.5.1.j alone.

## Boot results

| | Boot A (Create 6.0.8) | Boot B (Create 0.5.1.j) |
|---|---|---|
| Reached Done | yes, `Done (40.225s)!` | yes, `Done (40.731s)!` |
| Clean stop | yes (`Stopping server` ... `All dimensions are saved`, exit 0) | yes (same, exit 0) |
| ERROR lines | 1, not mod related (see below) | 1, same |
| Recipe parse errors | 0 | 0 |
| create_wt WARN lines | first-run config creation only | first-run config creation only |
| create_wt recipes loaded | **194 of 350** | **194 of 350** |

Exact create_wt lines (same on both boots):

```
[main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Configuration file .../config/create_wt-common.toml is not correct. Correcting
[main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Incorrect key items.enableTinyTools was corrected from null to its default, true.
[main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Incorrect key items.enableGlaives was corrected from null to its default, true.
[main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Incorrect key items.enableHammers was corrected from null to its default, true.
[main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Incorrect key items.enableKatanas was corrected from null to its default, true.
[main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Incorrect key items.enableMaces was corrected from null to its default, true.
[main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Incorrect key items.enableVanillaRecipeOverwrite was corrected from null to its default, true.
[main/INFO] [net.minecraft.world.item.crafting.RecipeManager/]: Skipping loading recipe create_wt:dependencies/create_sa/zinc/axe as it's serializer returned null
... (50 such INFO lines in total, all create_wt:dependencies/{cp_tweaks,create_sa,alloyed}/...)
```

The config WARNs are normal first-start messages: the config file does not exist yet, so Forge writes
defaults. Create, Forge and fml print the same kind of lines in the Create-only control boots.
The 50 `Skipping ... serializer returned null` lines are the forge:conditional recipes for absent
optional mods. That is the intended behaviour, logged at INFO, not an error.

The only ERROR line on every boot (A, B and both controls):

```
[Yggdrasil Key Fetcher/ERROR] [com.mojang.authlib.yggdrasil.YggdrasilServicesKeyInfo/]: Failed to request yggdrasil public key
Caused by: java.net.UnknownHostException: api.minecraftservices.com
```

This is the test sandbox having no route to Mojang's auth host. Not related to any mod.

Other WARNs (same on A, B, C, D): fml.toml / create-common / forge-server / create-server config
creation, Forge library jars "missing mods.toml file", vanilla "Assets URL ... uses unexpected
schema", and the offline-mode notice. None mention create_wt or recipes.

## How the create_wt recipe count was measured

The server log does not print per-namespace recipe counts. The vanilla line
`RecipeManager: Loaded 22 recipes` counts recipe *types*, not recipes. Forge 47 drops recipes whose
top-level `conditions` fail without logging them, even with `-Dforge.logging.mojang.level=debug`
(tried on extra boots A2/B2: still only the 50 INFO skip lines).

Method used (no code change): boots A3, B3, C3, D3 in fresh dirs, identical to A, B, C, D. After
`Done`, `jcmd <pid> GC.class_histogram` (live objects after a full GC) was taken, then `stop`.
Recipe objects per class were compared between "Create + create_wt" and "Create only".
Raw histogram lines are in `evidence/`.

| Recipe class | A3 minus C3 (Create 6.0.8) | B3 minus D3 (Create 0.5.1.j) | Expected from jar |
|---|---|---|---|
| FillingRecipe | +97 | +97 | 97 |
| MixingRecipe | +10 | +10 | 10 |
| PressingRecipe | +2 | +2 | 2 |
| ShapelessRecipe | +64 | +64 | 64 |
| StonecutterRecipe | +11 | +11 | 11 |
| ShapedRecipe | -5 | -5 | +10 create_wt, -15 vanilla tool recipes replaced by the `data/minecraft` overrides = -5 |

Every class matches the expected number exactly on both Create versions. So **194 create_wt recipes
loaded on boot A and 194 on boot B**, with 0 parse errors, and the 15 vanilla tool recipes
(iron, golden and diamond axe, hoe, pickaxe, shovel and sword) were replaced as the
default config intends. Of the 194, 109 are Create machine recipes (97 filling, 10 mixing, 2 pressing),
and Create 6 accepts all of them.

## Comparison

A and B behave the same for create_wt: same log lines, same skip list, same recipe counts, no errors.
Create 6.0.8 needs nothing extra from create_wt. Boots are clean for create_wt on both.

## Notes and small choices

- Forge 47.4.29 used (the latest 47.x), which the task allowed instead of 47.2.0.
- The Forge installer tried a mirror host `maven.creeperhost.net` which the network blocks; it fell
  back to the official hosts and installed successfully every time. No check was stopped by this.
- Extra boots (A2, B2, A3, B3, C3, D3) were only to measure recipe counts; their results match A and B
  (Done, clean stop, 0 recipe errors). Only A and B full logs are kept here.
- Not tested: a client with JEI, in-game crafting, or optional mods (Blue Skies, Ad Astra, cp_tweaks,
  Create Stuff and Additions, Create Alloyed).

## Files on this branch

- `notes.md` this file
- `note-draft.md` player facing note, draft only
- `logs/bootA-create-6.0.8-latest.log` full latest.log, boot A
- `logs/bootB-create-0.5.1.j-latest.log` full latest.log, boot B
- `evidence/histogram-recipes-{A3,B3,C3,D3}.txt` recipe class lines from the live heap histograms
