# Leftover fixes, CreateWeaponryTinkering 1.19.2-forge

- Base branch: 1.19.2-forge at ebbf154156d06da14e3137ed3686db21d924bea8
- Fix branch: fix/leftovers-weaponry-1.19.2-forge, head 296328049569bfc6111b3e7153cae0b65a0a73bd
- mod_version: 1.0.6 before, 1.0.7 after (only the third number changed)
- Jar (name exactly as Gradle produced it): create_weaponry-1.0.7-1.19.2.jar
- sha256: d57e9ca03e9687830abe89710e3b4dd21405a398175373fa9581ecae020ad438

## Commits
```
2963280 Bump version to 1.0.7
39ae06c Stop the log from filling with missing model warnings for every molten metal block
c426a4d Molten metals no longer show a missing purple and black texture next to glass
```

## Bug 1: missing texture create_weaponry:textures/misc/in_soap_water.png
What was wrong: every molten fluid used misc/in_soap_water as its overlay texture (copied from a tutorial). That png never existed, so the fluid showed the purple and black missing texture against glass and logged a texture error.
What changed: each fluid now uses its own existing flowing texture (block/fluid/<metal>/flowing) as its overlay, the same idea as the 1.20.1-forge branch. The unused MOLTEN_OVERLAY_RL constant was removed. No png added.
Note: on 1.20.1-forge only gold points at block/fluid/gold/flowing; the other metals there point at block/fluid/molten_<metal>/flowing. Here every metal uses block/fluid/<metal>/flowing, which is the path that actually exists in this branch's textures (checked below).

Check before and after:
```
$ git ls-tree -d --name-only ebbf154 src/main/resources/assets/create_weaponry/
src/main/resources/assets/create_weaponry/lang
src/main/resources/assets/create_weaponry/models
src/main/resources/assets/create_weaponry/textures
$ git ls-tree -r --name-only ebbf154 | grep -c blockstates
0
$ git grep -n in_soap_water ebbf154
ebbf154:src/main/java/net/celsiusqc/create_weaponry/fluid/ModFluidTypes.java:20:    public static final ResourceLocation MOLTEN_OVERLAY_RL = new ResourceLocation(CreateWeaponry.MOD_ID, "misc/in_soap_water");
$ git ls-tree -r --name-only ebbf154 | grep -i soap   (only an unrelated item texture; no in_soap_water.png)
src/main/resources/assets/create_weaponry/textures/item/soap_water_bucket.png
$ git grep -n in_soap_water HEAD  (after fix)
(exit 1, no matches)
```

Every texture used in ModFluidTypes (15 fluid types x still/flowing/overlay = 45), checked against src/main/resources/assets/create_weaponry/textures:
| fluid type | role | texture | png exists |
|---|---|---|---|
| molten_gold_fluid | still | create_weaponry:block/fluid/gold/still | yes |
| molten_gold_fluid | flowing | create_weaponry:block/fluid/gold/flowing | yes |
| molten_gold_fluid | overlay | create_weaponry:block/fluid/gold/flowing | yes |
| molten_iron_fluid | still | create_weaponry:block/fluid/iron/still | yes |
| molten_iron_fluid | flowing | create_weaponry:block/fluid/iron/flowing | yes |
| molten_iron_fluid | overlay | create_weaponry:block/fluid/iron/flowing | yes |
| molten_aquite_fluid | still | create_weaponry:block/fluid/aquite/still | yes |
| molten_aquite_fluid | flowing | create_weaponry:block/fluid/aquite/flowing | yes |
| molten_aquite_fluid | overlay | create_weaponry:block/fluid/aquite/flowing | yes |
| molten_charoite_fluid | still | create_weaponry:block/fluid/charoite/still | yes |
| molten_charoite_fluid | flowing | create_weaponry:block/fluid/charoite/flowing | yes |
| molten_charoite_fluid | overlay | create_weaponry:block/fluid/charoite/flowing | yes |
| molten_diopside_fluid | still | create_weaponry:block/fluid/diopside/still | yes |
| molten_diopside_fluid | flowing | create_weaponry:block/fluid/diopside/flowing | yes |
| molten_diopside_fluid | overlay | create_weaponry:block/fluid/diopside/flowing | yes |
| molten_pyrope_fluid | still | create_weaponry:block/fluid/pyrope/still | yes |
| molten_pyrope_fluid | flowing | create_weaponry:block/fluid/pyrope/flowing | yes |
| molten_pyrope_fluid | overlay | create_weaponry:block/fluid/pyrope/flowing | yes |
| molten_horizonite_fluid | still | create_weaponry:block/fluid/horizonite/still | yes |
| molten_horizonite_fluid | flowing | create_weaponry:block/fluid/horizonite/flowing | yes |
| molten_horizonite_fluid | overlay | create_weaponry:block/fluid/horizonite/flowing | yes |
| molten_brass_fluid | still | create_weaponry:block/fluid/brass/still | yes |
| molten_brass_fluid | flowing | create_weaponry:block/fluid/brass/flowing | yes |
| molten_brass_fluid | overlay | create_weaponry:block/fluid/brass/flowing | yes |
| molten_copper_fluid | still | create_weaponry:block/fluid/copper/still | yes |
| molten_copper_fluid | flowing | create_weaponry:block/fluid/copper/flowing | yes |
| molten_copper_fluid | overlay | create_weaponry:block/fluid/copper/flowing | yes |
| molten_diamond_fluid | still | create_weaponry:block/fluid/diamond/still | yes |
| molten_diamond_fluid | flowing | create_weaponry:block/fluid/diamond/flowing | yes |
| molten_diamond_fluid | overlay | create_weaponry:block/fluid/diamond/flowing | yes |
| molten_netherite_fluid | still | create_weaponry:block/fluid/netherite/still | yes |
| molten_netherite_fluid | flowing | create_weaponry:block/fluid/netherite/flowing | yes |
| molten_netherite_fluid | overlay | create_weaponry:block/fluid/netherite/flowing | yes |
| molten_steel_fluid | still | create_weaponry:block/fluid/steel/still | yes |
| molten_steel_fluid | flowing | create_weaponry:block/fluid/steel/flowing | yes |
| molten_steel_fluid | overlay | create_weaponry:block/fluid/steel/flowing | yes |
| molten_zinc_fluid | still | create_weaponry:block/fluid/zinc/still | yes |
| molten_zinc_fluid | flowing | create_weaponry:block/fluid/zinc/flowing | yes |
| molten_zinc_fluid | overlay | create_weaponry:block/fluid/zinc/flowing | yes |
| molten_calorite_fluid | still | create_weaponry:block/fluid/calorite/still | yes |
| molten_calorite_fluid | flowing | create_weaponry:block/fluid/calorite/flowing | yes |
| molten_calorite_fluid | overlay | create_weaponry:block/fluid/calorite/flowing | yes |
| molten_desh_fluid | still | create_weaponry:block/fluid/desh/still | yes |
| molten_desh_fluid | flowing | create_weaponry:block/fluid/desh/flowing | yes |
| molten_desh_fluid | overlay | create_weaponry:block/fluid/desh/flowing | yes |
missing: 0

## Bug 2: molten metal blocks had no blockstate file (log WARN spam)
What was wrong: the mod registers a LiquidBlock for every molten metal but shipped no assets/create_weaponry/blockstates/ folder at all (confirmed above: base has only lang, models, textures; 0 blockstate files). So every level of every molten block logged "missing model for variant" at resource load.
Molten blocks registered on THIS branch (ModBlocks.java): 15, not 13: gold, iron, aquite, charoite, diopside, pyrope, horizonite, brass, copper, diamond, netherite, steel, zinc, calorite, desh.
What changed: added blockstates/<id>.json with a single empty variant (matches every level, like vanilla water) and a particle only models/block/<id>.json pointing at the metal's existing still texture. All 15 metals have a still texture, so none were skipped. No png added or changed.

Check (throwaway script, not committed): blockstate and model exist and parse as JSON, particle png exists, plus a scan of ALL model json files for create_weaponry: texture references with no png:
registered molten LiquidBlocks: 15
| block id | blockstate | model | particle texture | png exists |
|---|---|---|---|---|
| molten_gold_block | ok | ok | create_weaponry:block/fluid/gold/still | yes |
| molten_iron_block | ok | ok | create_weaponry:block/fluid/iron/still | yes |
| molten_aquite_block | ok | ok | create_weaponry:block/fluid/aquite/still | yes |
| molten_charoite_block | ok | ok | create_weaponry:block/fluid/charoite/still | yes |
| molten_diopside_block | ok | ok | create_weaponry:block/fluid/diopside/still | yes |
| molten_pyrope_block | ok | ok | create_weaponry:block/fluid/pyrope/still | yes |
| molten_horizonite_block | ok | ok | create_weaponry:block/fluid/horizonite/still | yes |
| molten_brass_block | ok | ok | create_weaponry:block/fluid/brass/still | yes |
| molten_copper_block | ok | ok | create_weaponry:block/fluid/copper/still | yes |
| molten_diamond_block | ok | ok | create_weaponry:block/fluid/diamond/still | yes |
| molten_netherite_block | ok | ok | create_weaponry:block/fluid/netherite/still | yes |
| molten_steel_block | ok | ok | create_weaponry:block/fluid/steel/still | yes |
| molten_zinc_block | ok | ok | create_weaponry:block/fluid/zinc/still | yes |
| molten_calorite_block | ok | ok | create_weaponry:block/fluid/calorite/still | yes |
| molten_desh_block | ok | ok | create_weaponry:block/fluid/desh/still | yes |
failures: 0

## Model texture scan (create_weaponry: refs with no png)
models scanned: 363, missing refs: 0
Result: no missing model texture references found on this branch, so nothing to hand to the texture repaint from this scan.

Built jar contents check:
```
unzip -l create_weaponry-1.0.7-1.19.2.jar | grep -c blockstates/molten_   -> 15
unzip -l create_weaponry-1.0.7-1.19.2.jar | grep -c models/block/molten_  -> 15
ModFluidTypes.class contains "in_soap_water"                              -> 0
mods.toml: version="1.0.7", license="All Rights Reserved"
```

## Build
- Java 17 (build.gradle: java.toolchain.languageVersion = JavaLanguageVersion.of(17)); OpenJDK 17.0.21 installed in the sandbox.
- Command: ./gradlew clean build --no-daemon
- Result: BUILD SUCCESSFUL in 7m 37s, 12 actionable tasks: 12 executed
- Network note: modmaven.dev (listed in build.gradle repositories) was refused by the cloud network (HTTP 403, 20 attempts). The build still succeeded because every dependency resolved from the other repositories, so nothing was worked around.

## Not done / left for in-game test
- Client warnings cannot be reproduced headless. The "missing model for variant" log check and the look of molten metal against glass are left for the in-game test. They have NOT been seen fixed in a real client.

## Headless dev server attempt
- Command: ./gradlew runServer --no-daemon (Java 17), eula accepted in the throwaway run folder only.
- Result: the server did not start. Forge stopped at mod loading with:
```
[main/ERROR] [ne.mi.fm.lo.ModSorter/LOADING]: Missing or unsupported mandatory dependencies:
	Mod ID: 'create', Requested by: 'create_weaponry', Expected range: '[0.5.0.i,)', Actual version: '[MISSING]'
	Mod create_weaponry requires create 0.5.0.i or above
	Mod cp_tweaks requires create 0.5.0.i or above
[main/ERROR] [minecraft/Main]: Failed to start the minecraft server
```
- Why: build.gradle on this branch has the Create dev dependency commented out ("dev-env only, not required to build"), so the dev server has no Create mod to load. This is not caused by these fixes. I did not change build.gradle to add it, since that is outside this brief.
- No other create_weaponry or create_wt errors appeared before that point. So a full headless server check was NOT done; it needs Create on the dev classpath or a real test server with Create installed.
- The process exited on its own; nothing left running.
