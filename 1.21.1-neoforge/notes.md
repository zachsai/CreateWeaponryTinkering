# 1.21.1-neoforge results

- Base branch: `1.21.1-neoforge` at `7ed6ea40fc45db9617bbe632bcfc275c2d728be5` (matched the brief)
- Fix branch: `fix/player-feedback-weaponry-1.21.1-neoforge` at `31d7ebf2e6291ad2e326ab37af5300bd9f283622` (updated: a follow-up commit on top of 10bf867 adds the recipe filter below)
- mod_version: 1.0.9 -> 1.0.10
- Jar: `create_wt-neoforge-1.21.1-1.0.10.jar` (see SHA256SUMS). Built with `./gradlew clean build` (Java 21): BUILD SUCCESSFUL.

## What changed per bug

### 1. Vanilla tool crafting follows the config
- Tested first: on this branch the setting **already worked on a dedicated server**. COMMON config + `create_wt:config` condition with `"value": false` restore the 15 iron/gold/diamond vanilla recipes.
- Netherite: the brief said netherite tools cannot be made with the setting off. That is not the case. Vanilla's netherite recipe IDs are `minecraft:netherite_<tool>_smithing` (checked in the 1.21.1 client jar). The mod never overrides those IDs. Its dummy files are `netherite_<tool>.json` and `netherite_<tool>_from_smithing.json`, which match no vanilla ID, so they disable nothing. The server dump below shows `minecraft:netherite_sword_smithing` loaded in **both** modes.
- Because of that I did **not** add `netherite_*_smithing` override files with `"value": false`. Doing so would remove the vanilla smithing upgrade when the setting is true, which would break "same as today" for the default.
- **Added after the first push (commit 31d7ebf):** `crafting/VanillaToolRecipeFilter.java`. NeoForge 21.1.174 also ships its own `data/minecraft/recipe/{iron,golden,diamond}_*.json` (checked in the universal jar). On 1.20.1 Forge, the same kind of competing file is the proven cause of "dedicated server ignores the setting", because server pack order is not guaranteed. In this dev server the mod's file happened to win, but to be safe, when the setting is true the filter removes the 15 vanilla IDs after every data load. Proof runs are below.
- Changed: the config comment. It now says plainly that `false` brings back normal vanilla tool crafting, that the vanilla netherite smithing upgrade works either way, and that on a dedicated server the file is in the server's config folder.

### 2. Wooden hammer vs sign
- `data/create_wt/recipe/weapons/hammer/wooden.json`: same shape, now uses **logs** (`#minecraft:logs`, any log/wood/stem) instead of planks. The enableHammers condition is kept.
- **New recipe to tell players: 6 logs (any wood type) in the top two rows, 1 stick in the middle of the bottom row.**
```
L L L
L L L
  /
```
- Clash check against every vanilla 1.21.1 recipe (script resolves vanilla item tags): `pattern ['###', '###', ' / '] logs-tag size 40 clashes: NONE`. As a sanity check, the old planks pattern matches every vanilla sign recipe.

### 3. Blue Skies content
- Not in the brief's scope for this branch, but the same issue exists here. 20 Blue Skies weapon recipes (glaive/hammer/katana/mace for aquite, charoite, diopside, pyrope, horizonite) loaded without Blue Skies. I added a `neoforge:mod_loaded blue_skies` condition to the 70 Blue Skies head, melting and weapon recipes. The 25 tool recipes in `dependencies/blue_skies` and the gem/ingot filling recipes were already guarded.
- Creative tab: already hidden here (it checks the Blue Skies gem tags). **Not done: JEI hiding on 1.21.1.** These items still appear in JEI's item list. Left out to keep the scope small (as far as I know Blue Skies has no 1.21.1 release).
- alloyed / cp_tweaks / create_sa / ad_astra: every recipe that names their items is already guarded. Nothing to change.

## Tests run (dedicated dev server, `./gradlew runServer`, headless, flat world)
Runs A to D were done before the filter commit. I put a temporary class `DevRecipeDump` in for the runs only and deleted it before the final build. It is not committed and not in the jar. On ServerStarted it lists every loaded recipe whose output is one of the checked items, then stops the server. Config file used: `runs/server/config/create_wt-common.toml`.

**Run A: enableVanillaRecipeOverwrite = true (default), no optional mods, before the Blue Skies guard**
```
DEVCHECK enableVanillaRecipeOverwrite=true totalRecipes=1380 blueSkiesRecipes=20
DEVCHECK create_wt:wooden_hammer <= create_wt:weapons/hammer/wooden [minecraft:crafting_shaped]
DEVCHECK minecraft:diamond_pickaxe <= create_wt:dependencies/minecraft/diamond_pickaxe [minecraft:crafting_shapeless]
DEVCHECK minecraft:golden_axe <= create_wt:dependencies/minecraft/golden_axe [minecraft:crafting_shapeless]
DEVCHECK minecraft:iron_sword <= create_wt:dependencies/minecraft/iron_sword [minecraft:crafting_shapeless]
DEVCHECK minecraft:netherite_sword <= create_wt:dependencies/minecraft/netherite_sword [minecraft:crafting_shapeless]
DEVCHECK minecraft:netherite_sword <= minecraft:netherite_sword_smithing [minecraft:smithing_transform]
```
**Run B: enableVanillaRecipeOverwrite = false, no optional mods**
```
DEVCHECK enableVanillaRecipeOverwrite=false totalRecipes=1375 blueSkiesRecipes=20
DEVCHECK create_wt:wooden_hammer <= create_wt:weapons/hammer/wooden [minecraft:crafting_shaped]
DEVCHECK minecraft:diamond_pickaxe <= minecraft:diamond_pickaxe [minecraft:crafting_shaped]
DEVCHECK minecraft:golden_axe <= minecraft:golden_axe [minecraft:crafting_shaped]
DEVCHECK minecraft:iron_sword <= minecraft:iron_sword [minecraft:crafting_shaped]
DEVCHECK minecraft:netherite_sword <= minecraft:netherite_sword_smithing [minecraft:smithing_transform]
```
**Run C: true, no optional mods, after the Blue Skies guard (Blue Skies recipe count 20 -> 0)**
```
DEVCHECK enableVanillaRecipeOverwrite=true totalRecipes=1360 blueSkiesRecipes=0
DEVCHECK create_wt:wooden_hammer <= create_wt:weapons/hammer/wooden [minecraft:crafting_shaped]
DEVCHECK minecraft:diamond_pickaxe <= create_wt:dependencies/minecraft/diamond_pickaxe [minecraft:crafting_shapeless]
DEVCHECK minecraft:golden_axe <= create_wt:dependencies/minecraft/golden_axe [minecraft:crafting_shapeless]
DEVCHECK minecraft:iron_sword <= create_wt:dependencies/minecraft/iron_sword [minecraft:crafting_shapeless]
DEVCHECK minecraft:netherite_sword <= create_wt:dependencies/minecraft/netherite_sword [minecraft:crafting_shapeless]
DEVCHECK minecraft:netherite_sword <= minecraft:netherite_sword_smithing [minecraft:smithing_transform]
```
**Run D: true, with Create 6.0.4 (`-PwithCreate`)**
```
DEVCHECK enableVanillaRecipeOverwrite=true totalRecipes=2960 blueSkiesRecipes=0
DEVCHECK create_wt:wooden_hammer <= create_wt:weapons/hammer/wooden [minecraft:crafting_shaped]
DEVCHECK minecraft:diamond_pickaxe <= create_wt:dependencies/minecraft/diamond_pickaxe [minecraft:crafting_shapeless]
DEVCHECK minecraft:golden_axe <= create_wt:dependencies/minecraft/golden_axe [minecraft:crafting_shapeless]
DEVCHECK minecraft:iron_sword <= create_wt:dependencies/minecraft/iron_sword [minecraft:crafting_shapeless]
DEVCHECK minecraft:netherite_sword <= create_wt:dependencies/minecraft/netherite_sword [minecraft:crafting_shapeless]
DEVCHECK minecraft:netherite_sword <= minecraft:netherite_sword_smithing [minecraft:smithing_transform]
```
**Log grep (Run C and Run D):** `grep -E '/(WARN|ERROR|FATAL)\]' runs/server/logs/latest.log | grep -iE 'create_wt|blue_skies|alloyed|cp_tweaks|create_sa'`
```
Run C: 0 matching lines
Run D: 0 matching lines
```
The only other WARN/ERROR lines are vanilla dev-server noise: offline mode, missing server.properties on first start, Yggdrasil key fetch, teleport command ambiguity.

**Run E: filter proof. Setting true, with the 15 `data/minecraft/recipe` override files temporarily removed (simulates NeoForge's copy winning the pack order), final code**
```
[main/INFO] [ne.ce.cr.cr.VanillaToolRecipeFilter/]: enableVanillaRecipeOverwrite is true: removed 15 vanilla tool crafting recipes
DEVCHECK enableVanillaRecipeOverwrite=true totalRecipes=1360 blueSkiesRecipes=0
DEVCHECK create_wt:wooden_hammer <= create_wt:weapons/hammer/wooden [minecraft:crafting_shaped]
DEVCHECK minecraft:diamond_pickaxe <= create_wt:dependencies/minecraft/diamond_pickaxe [minecraft:crafting_shapeless]
DEVCHECK minecraft:golden_axe <= create_wt:dependencies/minecraft/golden_axe [minecraft:crafting_shapeless]
DEVCHECK minecraft:iron_sword <= create_wt:dependencies/minecraft/iron_sword [minecraft:crafting_shapeless]
DEVCHECK minecraft:netherite_sword <= create_wt:dependencies/minecraft/netherite_sword [minecraft:crafting_shapeless]
DEVCHECK minecraft:netherite_sword <= minecraft:netherite_sword_smithing [minecraft:smithing_transform]
```
**Run F: setting false, final code (filter does nothing)**
```
DEVCHECK enableVanillaRecipeOverwrite=false totalRecipes=1355 blueSkiesRecipes=0
DEVCHECK create_wt:wooden_hammer <= create_wt:weapons/hammer/wooden [minecraft:crafting_shaped]
DEVCHECK minecraft:diamond_pickaxe <= minecraft:diamond_pickaxe [minecraft:crafting_shaped]
DEVCHECK minecraft:golden_axe <= minecraft:golden_axe [minecraft:crafting_shaped]
DEVCHECK minecraft:iron_sword <= minecraft:iron_sword [minecraft:crafting_shaped]
DEVCHECK minecraft:netherite_sword <= minecraft:netherite_sword_smithing [minecraft:smithing_transform]
```
create_wt WARN/ERROR lines in Run F log: 0.

## Not done / notes
- No Blue Skies-present test: there is no Blue Skies build for 1.21.1 that I know of.
- No dev client run (headless sandbox). Zach to check creative tab and JEI in game.
- JEI hiding of Blue Skies items on 1.21.1 not done (see above).
