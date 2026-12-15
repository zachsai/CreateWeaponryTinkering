# Leftover fixes, Create Weaponry Tinkering 1.21.1 NeoForge

- Base: `origin/1.21.1-neoforge` at `4e01a6debbd7b0130ee78c2b49de8e785ba39986`
- Fix branch: `fix/leftovers-weaponry-1.21.1-neoforge`, head `5c36069aebcf996934275526891d34de93fa1f4a`
- mod_version: `1.0.10` -> `1.0.11`
- Jar (name exactly as Gradle produced it): `create_wt-neoforge-1.21.1-1.0.11.jar`
- sha256: `d925a19dea9a70a724cd589b5e148bae37f0095cbd7b10c41b83dc648e97b9d6`
- Built with `./gradlew clean build` then `./gradlew build` on Java 21 (openjdk 21.0.13.1); toolchain in build.gradle is Java 21. License in jar metadata still `All Rights Reserved`.

## Commits (author celsiusqc on all)

| sha | message |
|---|---|
| 082f3e3 | Without Blue Skies, hide its heads, weapons and molten metals from the creative tab and JEI |
| f921aa2 | Give molten metal blocks their block files so the game stops logging warnings for them |
| 5c36069 | Bump version to 1.0.11 |

Attribution check before push (`git log origin/1.21.1-neoforge..HEAD --format='%an <%ae>%n%B'`): all three show `celsiusqc <63996164+zachsai@users.noreply.github.com>`, no trailers, no footers.

## Bug 1: Blue Skies items showing without Blue Skies

**Why it happened:** on this branch the creative tabs showed Blue Skies content when the `c:gems/aquite` tag had any entry, not when Blue Skies itself is installed, and JEI had no hiding at all. Any other mod adding to that common tag would make them show; JEI showed them always.

**What changed (mirrors 1.20.1 commit e64a23b):**
- New `compat/OptionalMods.java`: `isBlueSkiesLoaded()` (NeoForge `ModList`) and `isBlueSkiesOnly(id)` (create_wt id whose path contains aquite, charoite, diopside, pyrope or horizonite).
- `compat/JEIPlugin.java`: `onRuntimeAvailable` removes those items (`VanillaTypes.ITEM_STACK`) and source fluids (`NeoForgeTypes.FLUID_STACK`, 1 bucket) when Blue Skies is absent. Uses `BuiltInRegistries.ITEM/FLUID`.
- `ModCreativeModTab` (6 gates: buckets + 5 tool heads) and `WeaponsCreativeModTab` (8 gates: 4 weapon heads + 4 weapons) now use `OptionalMods.isBlueSkiesLoaded()`.
- Items, blocks and fluids stay registered, so existing worlds keep them.

**Hidden ids:** 90 registered create_wt ids match (25 tool heads, 20 weapon heads, 20 weapons, 5 buckets, 5 source fluids, 5 flowing fluids, 5 molten blocks, 5 fluid types). JEI hides the 70 items + 5 source fluids; creative tabs gate the 70 items (checked: no Blue Skies item is accepted outside a gate).

**Other Blue Skies-dependent ids:** none registered. `falsite` and `ventium` appear only as leftovers: `models/item/molten_falsite_bucket.json`, `models/item/molten_ventium_bucket.json`, lang entries, `c:ingots/falsite|ventium` tags and `textures/block/fluid/falsite|ventium` (plus `ostrum`). No Java registers them, so nothing to hide. Left as is. `gem_pattern` is also used for diamond, so it stays visible.

### Recipe audit
Every json under `src/main/resources/data` whose content (outside the conditions block) or path mentions aquite, charoite, diopside, pyrope, horizonite or `blue_skies`. Guard = `"neoforge:conditions"` contains `{"type":"neoforge:mod_loaded","modid":"blue_skies"}`, which is the NeoForge 21.1 format (key `neoforge:conditions`, type `neoforge:mod_loaded`, field `modid`).

Result: all 100 `create_wt/recipe` files (25 dependencies/blue_skies, 50 filling, 5 melting, 20 weapons) were already guarded by commit 0ffea5c and earlier work; no recipe needed a change. The 33 "NO" rows are not create_wt recipes (see note column).

| file (under src/main/resources/data/) | mentions | blue_skies guard before | after | note |
|---|---|---|---|---|
| blue_skies/recipe/aquite_axe.json | aquite,blue_skies | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/aquite_hoe.json | aquite,blue_skies | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/aquite_pickaxe.json | aquite,blue_skies | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/aquite_shovel.json | aquite,blue_skies | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/aquite_sword.json | aquite,blue_skies | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/charoite_axe.json | blue_skies,charoite | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/charoite_hoe.json | blue_skies,charoite | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/charoite_pickaxe.json | blue_skies,charoite | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/charoite_shovel.json | blue_skies,charoite | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/charoite_sword.json | blue_skies,charoite | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/diopside_axe.json | blue_skies,diopside | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/diopside_hoe.json | blue_skies,diopside | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/diopside_pickaxe.json | blue_skies,diopside | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/diopside_shovel.json | blue_skies,diopside | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/diopside_sword.json | blue_skies,diopside | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/horizonite_axe.json | blue_skies,horizonite | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/horizonite_hoe.json | blue_skies,horizonite | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/horizonite_pickaxe.json | blue_skies,horizonite | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/horizonite_shovel.json | blue_skies,horizonite | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/horizonite_sword.json | blue_skies,horizonite | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/pyrope_axe.json | blue_skies,pyrope | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/pyrope_hoe.json | blue_skies,pyrope | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/pyrope_pickaxe.json | blue_skies,pyrope | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/pyrope_shovel.json | blue_skies,pyrope | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| blue_skies/recipe/pyrope_sword.json | blue_skies,pyrope | NO | NO | not a recipe of ours: "neoforge:false" switch-off of Blue Skies own tool recipe; never loads, nothing to guard |
| c/tags/item/gems/aquite.json | aquite,blue_skies | NO | NO | tag, not a recipe; blue_skies entries are "required": false (create_wt entries always exist) |
| c/tags/item/gems/charoite.json | blue_skies,charoite | NO | NO | tag, not a recipe; blue_skies entries are "required": false (create_wt entries always exist) |
| c/tags/item/gems/diopside.json | blue_skies,diopside | NO | NO | tag, not a recipe; blue_skies entries are "required": false (create_wt entries always exist) |
| c/tags/item/gems/pyrope.json | blue_skies,pyrope | NO | NO | tag, not a recipe; blue_skies entries are "required": false (create_wt entries always exist) |
| c/tags/item/ingots/falsite.json | blue_skies | NO | NO | tag, not a recipe; blue_skies entries are "required": false (create_wt entries always exist) |
| c/tags/item/ingots/horizonite.json | blue_skies,horizonite | NO | NO | tag, not a recipe; blue_skies entries are "required": false (create_wt entries always exist) |
| c/tags/item/ingots/ventium.json | blue_skies | NO | NO | tag, not a recipe; blue_skies entries are "required": false (create_wt entries always exist) |
| create_wt/recipe/dependencies/blue_skies/aquite_axe.json | aquite,blue_skies | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/aquite_hoe.json | aquite,blue_skies | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/aquite_pickaxe.json | aquite,blue_skies | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/aquite_shovel.json | aquite,blue_skies | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/aquite_sword.json | aquite,blue_skies | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/charoite_axe.json | blue_skies,charoite | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/charoite_hoe.json | blue_skies,charoite | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/charoite_pickaxe.json | blue_skies,charoite | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/charoite_shovel.json | blue_skies,charoite | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/charoite_sword.json | blue_skies,charoite | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/diopside_axe.json | blue_skies,diopside | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/diopside_hoe.json | blue_skies,diopside | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/diopside_pickaxe.json | blue_skies,diopside | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/diopside_shovel.json | blue_skies,diopside | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/diopside_sword.json | blue_skies,diopside | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/horizonite_axe.json | blue_skies,horizonite | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/horizonite_hoe.json | blue_skies,horizonite | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/horizonite_pickaxe.json | blue_skies,horizonite | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/horizonite_shovel.json | blue_skies,horizonite | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/horizonite_sword.json | blue_skies,horizonite | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/pyrope_axe.json | blue_skies,pyrope | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/pyrope_hoe.json | blue_skies,pyrope | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/pyrope_pickaxe.json | blue_skies,pyrope | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/pyrope_shovel.json | blue_skies,pyrope | yes | yes |  |
| create_wt/recipe/dependencies/blue_skies/pyrope_sword.json | blue_skies,pyrope | yes | yes |  |
| create_wt/recipe/filling/gems/charoite.json | blue_skies,charoite | yes | yes |  |
| create_wt/recipe/filling/gems/diopside.json | blue_skies,diopside | yes | yes |  |
| create_wt/recipe/filling/gems/pyrope.json | blue_skies,pyrope | yes | yes |  |
| create_wt/recipe/filling/head/aquite/axe.json | aquite | yes | yes |  |
| create_wt/recipe/filling/head/aquite/glaive.json | aquite | yes | yes |  |
| create_wt/recipe/filling/head/aquite/hammer.json | aquite | yes | yes |  |
| create_wt/recipe/filling/head/aquite/hoe.json | aquite | yes | yes |  |
| create_wt/recipe/filling/head/aquite/katana.json | aquite | yes | yes |  |
| create_wt/recipe/filling/head/aquite/mace.json | aquite | yes | yes |  |
| create_wt/recipe/filling/head/aquite/pickaxe.json | aquite | yes | yes |  |
| create_wt/recipe/filling/head/aquite/shovel.json | aquite | yes | yes |  |
| create_wt/recipe/filling/head/aquite/sword.json | aquite | yes | yes |  |
| create_wt/recipe/filling/head/charoite/axe.json | charoite | yes | yes |  |
| create_wt/recipe/filling/head/charoite/glaive.json | charoite | yes | yes |  |
| create_wt/recipe/filling/head/charoite/hammer.json | charoite | yes | yes |  |
| create_wt/recipe/filling/head/charoite/hoe.json | charoite | yes | yes |  |
| create_wt/recipe/filling/head/charoite/katana.json | charoite | yes | yes |  |
| create_wt/recipe/filling/head/charoite/mace.json | charoite | yes | yes |  |
| create_wt/recipe/filling/head/charoite/pickaxe.json | charoite | yes | yes |  |
| create_wt/recipe/filling/head/charoite/shovel.json | charoite | yes | yes |  |
| create_wt/recipe/filling/head/charoite/sword.json | charoite | yes | yes |  |
| create_wt/recipe/filling/head/diopside/axe.json | diopside | yes | yes |  |
| create_wt/recipe/filling/head/diopside/glaive.json | diopside | yes | yes |  |
| create_wt/recipe/filling/head/diopside/hammer.json | diopside | yes | yes |  |
| create_wt/recipe/filling/head/diopside/hoe.json | diopside | yes | yes |  |
| create_wt/recipe/filling/head/diopside/katana.json | diopside | yes | yes |  |
| create_wt/recipe/filling/head/diopside/mace.json | diopside | yes | yes |  |
| create_wt/recipe/filling/head/diopside/pickaxe.json | diopside | yes | yes |  |
| create_wt/recipe/filling/head/diopside/shovel.json | diopside | yes | yes |  |
| create_wt/recipe/filling/head/diopside/sword.json | diopside | yes | yes |  |
| create_wt/recipe/filling/head/horizonite/axe.json | horizonite | yes | yes |  |
| create_wt/recipe/filling/head/horizonite/glaive.json | horizonite | yes | yes |  |
| create_wt/recipe/filling/head/horizonite/hammer.json | horizonite | yes | yes |  |
| create_wt/recipe/filling/head/horizonite/hoe.json | horizonite | yes | yes |  |
| create_wt/recipe/filling/head/horizonite/katana.json | horizonite | yes | yes |  |
| create_wt/recipe/filling/head/horizonite/mace.json | horizonite | yes | yes |  |
| create_wt/recipe/filling/head/horizonite/pickaxe.json | horizonite | yes | yes |  |
| create_wt/recipe/filling/head/horizonite/shovel.json | horizonite | yes | yes |  |
| create_wt/recipe/filling/head/horizonite/sword.json | horizonite | yes | yes |  |
| create_wt/recipe/filling/head/pyrope/axe.json | pyrope | yes | yes |  |
| create_wt/recipe/filling/head/pyrope/glaive.json | pyrope | yes | yes |  |
| create_wt/recipe/filling/head/pyrope/hammer.json | pyrope | yes | yes |  |
| create_wt/recipe/filling/head/pyrope/hoe.json | pyrope | yes | yes |  |
| create_wt/recipe/filling/head/pyrope/katana.json | pyrope | yes | yes |  |
| create_wt/recipe/filling/head/pyrope/mace.json | pyrope | yes | yes |  |
| create_wt/recipe/filling/head/pyrope/pickaxe.json | pyrope | yes | yes |  |
| create_wt/recipe/filling/head/pyrope/shovel.json | pyrope | yes | yes |  |
| create_wt/recipe/filling/head/pyrope/sword.json | pyrope | yes | yes |  |
| create_wt/recipe/filling/ingots/aquite.json | aquite,blue_skies | yes | yes |  |
| create_wt/recipe/filling/ingots/horizonite.json | blue_skies,horizonite | yes | yes |  |
| create_wt/recipe/melting/aquite.json | aquite | yes | yes |  |
| create_wt/recipe/melting/charoite.json | charoite | yes | yes |  |
| create_wt/recipe/melting/diopside.json | diopside | yes | yes |  |
| create_wt/recipe/melting/horizonite.json | horizonite | yes | yes |  |
| create_wt/recipe/melting/pyrope.json | pyrope | yes | yes |  |
| create_wt/recipe/weapons/glaive/aquite.json | aquite | yes | yes |  |
| create_wt/recipe/weapons/glaive/charoite.json | charoite | yes | yes |  |
| create_wt/recipe/weapons/glaive/diopside.json | diopside | yes | yes |  |
| create_wt/recipe/weapons/glaive/horizonite.json | horizonite | yes | yes |  |
| create_wt/recipe/weapons/glaive/pyrope.json | pyrope | yes | yes |  |
| create_wt/recipe/weapons/hammer/aquite.json | aquite | yes | yes |  |
| create_wt/recipe/weapons/hammer/charoite.json | charoite | yes | yes |  |
| create_wt/recipe/weapons/hammer/diopside.json | diopside | yes | yes |  |
| create_wt/recipe/weapons/hammer/horizonite.json | horizonite | yes | yes |  |
| create_wt/recipe/weapons/hammer/pyrope.json | pyrope | yes | yes |  |
| create_wt/recipe/weapons/katana/aquite.json | aquite | yes | yes |  |
| create_wt/recipe/weapons/katana/charoite.json | charoite | yes | yes |  |
| create_wt/recipe/weapons/katana/diopside.json | diopside | yes | yes |  |
| create_wt/recipe/weapons/katana/horizonite.json | horizonite | yes | yes |  |
| create_wt/recipe/weapons/katana/pyrope.json | pyrope | yes | yes |  |
| create_wt/recipe/weapons/mace/aquite.json | aquite | yes | yes |  |
| create_wt/recipe/weapons/mace/charoite.json | charoite | yes | yes |  |
| create_wt/recipe/weapons/mace/diopside.json | diopside | yes | yes |  |
| create_wt/recipe/weapons/mace/horizonite.json | horizonite | yes | yes |  |
| create_wt/recipe/weapons/mace/pyrope.json | pyrope | yes | yes |  |
| minecraft/tags/item/enchantable/durability.json | aquite,charoite,diopside,horizonite,pyrope | NO | NO | tag, not a recipe; blue_skies entries are "required": false (create_wt entries always exist) |

## Bug 2: molten blocks without blockstate files

**Confirmed on base:** `git ls-tree -r --name-only origin/1.21.1-neoforge src/main/resources/assets/create_wt | grep -c blockstates` -> `0`. `assets/create_wt/` had only lang, models (item only), shaders, textures.

**Registered molten LiquidBlocks on this branch: 15** (not 13): aquite, brass, calorite, charoite, copper, desh, diamond, diopside, gold, horizonite, iron, netherite, pyrope, steel, zinc. 15 blocks x 16 levels = 240, which matches the 240 warnings in the log.

**What changed:** for each, `assets/create_wt/blockstates/<id>.json` = `{"variants":{"":{"model":"create_wt:block/<id>"}}}` and particle-only `assets/create_wt/models/block/<id>.json` = `{"textures":{"particle":"create_wt:block/fluid/<metal>/still"}}`. All 15 metals have their own still.png; none skipped. No png added or changed. Jar contains the 30 new files.

### Check output (throwaway script, not committed)
```
block_id | blockstate ok | model ok | particle texture | png exists
molten_aquite_block | True | True | create_wt:block/fluid/aquite/still | True
molten_brass_block | True | True | create_wt:block/fluid/brass/still | True
molten_calorite_block | True | True | create_wt:block/fluid/calorite/still | True
molten_charoite_block | True | True | create_wt:block/fluid/charoite/still | True
molten_copper_block | True | True | create_wt:block/fluid/copper/still | True
molten_desh_block | True | True | create_wt:block/fluid/desh/still | True
molten_diamond_block | True | True | create_wt:block/fluid/diamond/still | True
molten_diopside_block | True | True | create_wt:block/fluid/diopside/still | True
molten_gold_block | True | True | create_wt:block/fluid/gold/still | True
molten_horizonite_block | True | True | create_wt:block/fluid/horizonite/still | True
molten_iron_block | True | True | create_wt:block/fluid/iron/still | True
molten_netherite_block | True | True | create_wt:block/fluid/netherite/still | True
molten_pyrope_block | True | True | create_wt:block/fluid/pyrope/still | True
molten_steel_block | True | True | create_wt:block/fluid/steel/still | True
molten_zinc_block | True | True | create_wt:block/fluid/zinc/still | True
15 molten blocks, 0 problems

Missing create_wt texture refs in models:
0 missing refs
```
The second part scanned every model json under `assets/create_wt/models` for `create_wt:` texture refs with no png: none found, so nothing to list.

## Still to do / not done

- JEI and creative tab hiding is client side. It was compiled and packaged, not seen working. Left for Zach's in-game test (no Blue Skies installed: Blue Skies heads, weapons, buckets and molten metals should be gone from both creative tabs and JEI).
- Blue Skies dev-runtime check: not possible. Blue Skies has no NeoForge 1.21.1 build (Modrinth API, project blue-skies, newest NeoForge version is 1.3.32 for 1.20.4). So the guarded recipes were not seen loading with Blue Skies present.
- The molten blockstate warnings only appear on a client. Not reproduced or seen fixed here. Left for the in-game test: the client log should have no `create_wt:blockstates/molten_*` warnings.

## Headless dev server (no optional mods)

`./gradlew runServer` from the fix branch head (5c36069), Java 21, flat world, only create_wt loaded (`Create Weaponry Tinkering 1.0.11 (create_wt)` in the mod list). Reached `Done (7.499s)!`, `Loaded 1360 recipes`.

```
$ grep -E '(WARN|ERROR)' server.log | grep -iE 'create_wt|create_weaponry'
(no output)
count=0
```

The other 14 WARN/ERROR lines are vanilla/dev environment noise: teleport command ambiguity (5), offline mode notice (4), Yggdrasil key fetch (no internet auth), missing server.properties on first read, JarJar mixinextras dev notice, dev assets URL.

The server did not accept `stop` through Gradle's stdin, so it was ended by stopping its own process (PID I started); Gradle then printed BUILD FAILED for runServer. That is from the stop, not the mod.
