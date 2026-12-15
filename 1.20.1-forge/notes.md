# 1.20.1-forge results

- Base branch: `1.20.1-forge` at `b6e6a8973ce3d7218a3e9bcd811e7a02102d8b8b` (matched the brief)
- Fix branch: `fix/player-feedback-weaponry-1.20.1-forge` at `fc9df29d17de587accc4ecd23de069e25fe87874`
- mod_version: 1.0.10 -> 1.0.11
- Jar: `create_wt-forge-1.20.1-1.0.11.jar` (see SHA256SUMS). Built with `./gradlew clean build` (Java 17): BUILD SUCCESSFUL.

## What changed per bug

### 1. Vanilla tool crafting follows the config (issue #1 and the CurseForge comments)
**Root cause (reproduced on the unfixed base, dedicated server):** Forge itself ships `data/minecraft/recipes/iron_sword.json` and the other vanilla tool recipes. On a dedicated server the data packs are not sorted by mod order (in the dev server the Forge pack ended up above the mod's pack). So the mod's override file loses and the vanilla recipe stays loaded. The baseline run below shows `minecraft:iron_sword` loaded **next to** the handle+head recipe with the setting true. Single player sorts the packs properly, which matches "works in single player, ignored on dedicated". Changing the dependency ordering in mods.toml did not change this (tested).

**Fix:** new `crafting/VanillaToolRecipeFilter.java`. When `enableVanillaRecipeOverwrite = true`, after every data load (server start and `/reload`) it removes the 15 vanilla recipe IDs `minecraft:{iron,golden,diamond}_{sword,pickaxe,axe,shovel,hoe}` from the recipe manager, so pack order no longer matters. When false it does nothing. The existing data overrides with `"value": false` stay, so vanilla crafting works.
- Netherite: the brief said netherite tools can't be made with the setting off. That is not the case. Vanilla's netherite recipe IDs are `minecraft:netherite_<tool>_smithing` (checked in the 1.20.1 jar). The mod never overrides those; its dummy files `netherite_<tool>.json` and `netherite_<tool>_from_smithing.json` match no vanilla ID. The dumps show `minecraft:netherite_sword_smithing` loaded in both modes. No `*_smithing` override was added, because it would remove the smithing upgrade when the setting is true and change today's default.
- Config comment rewritten: `false` brings back normal vanilla tool crafting, the netherite smithing upgrade works either way, and on a dedicated server the file is in the server's config folder.

### 2. Wooden hammer vs sign
- `recipes/weapons/hammer/wooden.json`: same shape, made from **logs** (`#minecraft:logs`) instead of planks. The enableHammers condition is kept.
- **New recipe to tell players: 6 logs (any wood type) in the top two rows, 1 stick in the middle of the bottom row.**
```
L L L
L L L
  /
```
- Clash check against all vanilla 1.20.1 recipes (with vanilla item tags resolved): `pattern ['###', '###', ' / '] logs-tag size 40 clashes: NONE`. As a sanity check, the old planks pattern matched all 11 vanilla sign recipes.

### 3. Blue Skies content without Blue Skies (issue #2)
- Checked: Forge 47.2.0 only reads `"conditions"` (RecipeManager patch: `CraftingHelper.processConditions(json, "conditions", ...)`). It ignores `"forge:conditions"`. The 25 tool recipes in `recipes/dependencies/blue_skies/` were therefore always loaded and threw 25 `Unknown item 'blue_skies:...'` errors on every data load (baseline log below). Changed: `"forge:conditions"` -> `"conditions"`.
- Added a `forge:mod_loaded blue_skies` condition to the 70 unguarded Blue Skies recipes: `filling/head/{aquite,charoite,diopside,horizonite,pyrope}/*` (45), `melting/<those 5>.json` (5), and `weapons/{glaive,hammer,katana,mace}/<those 5>.json` (20).
- Hidden, not unregistered: new `compat/OptionalMods.java`. The creative tabs now check `ModList.isLoaded("blue_skies")` instead of the size of the gem tag. `JEIPlugin.onRuntimeAvailable` removes this mod's Blue Skies-metal items (heads, weapons, buckets) and molten fluids from JEI when Blue Skies is absent. Items stay registered, so existing worlds are safe.
- Sweep of other optional mods: every recipe naming an item from alloyed, cp_tweaks, create_sa or ad_astra was already guarded with `"conditions"`. Steel/desh/calorite melting uses common forge tags (other mods supply those too), so I left them unguarded on purpose.

## Tests run (dedicated dev server `./gradlew runServer`, headless, flat world, EULA accepted in `run/`)
I put a temporary class `DevRecipeDump` in for the runs only. It is not committed and not in the jar (checked with `unzip -l`). On ServerStarted it lists the loaded recipes whose output is iron_sword, diamond_pickaxe, golden_axe, netherite_sword or wooden_hammer. It then runs `/reload`, lists them again 200 ticks later, and stops the server. Config file: `run/config/create_wt-common.toml`.

**Baseline, UNFIXED base b6e6a89, setting true, no optional mods (shows the bugs)**
```
DEVCHECK [after-start] enableVanillaRecipeOverwrite=true totalRecipes=3591 blueSkiesRecipes=70
DEVCHECK [after-start] create_wt:wooden_hammer <= create_wt:weapons/hammer/wooden [minecraft:crafting_shaped]
DEVCHECK [after-start] minecraft:diamond_pickaxe <= create_wt:dependencies/minecraft/diamond_pickaxe [minecraft:crafting_shapeless]
DEVCHECK [after-start] minecraft:diamond_pickaxe <= minecraft:diamond_pickaxe [minecraft:crafting_shaped]
DEVCHECK [after-start] minecraft:golden_axe <= create_wt:dependencies/minecraft/golden_axe [minecraft:crafting_shapeless]
DEVCHECK [after-start] minecraft:golden_axe <= minecraft:golden_axe [minecraft:crafting_shaped]
DEVCHECK [after-start] minecraft:iron_sword <= create_wt:dependencies/minecraft/iron_sword [minecraft:crafting_shapeless]
DEVCHECK [after-start] minecraft:iron_sword <= minecraft:iron_sword [minecraft:crafting_shaped]
DEVCHECK [after-start] minecraft:netherite_sword <= create_wt:dependencies/minecraft/netherite_sword [minecraft:crafting_shapeless]
DEVCHECK [after-start] minecraft:netherite_sword <= minecraft:netherite_sword_smithing [minecraft:smithing_transform]
```
Base log: 51 WARN/ERROR lines mentioning create_wt/blue_skies: 50 x `Parsing error loading recipe create_wt:dependencies/blue_skies/...` (`JsonSyntaxException: Unknown item 'blue_skies:charoite_sword'` etc., 25 per data load), plus the first-start config notice.

**Fixed, setting true, full dev mod set (Create, Ad Astra, CP Tweaks, Twilight Forest, JEI, ...)**
```
[main/INFO] [create_wt/]: enableVanillaRecipeOverwrite is true: removed 15 vanilla tool crafting recipes
DEVCHECK [after-start] enableVanillaRecipeOverwrite=true totalRecipes=3605 blueSkiesRecipes=0
DEVCHECK [after-start] create_wt:wooden_hammer <= create_wt:weapons/hammer/wooden [minecraft:crafting_shaped]
DEVCHECK [after-start] minecraft:diamond_pickaxe <= create_wt:dependencies/minecraft/diamond_pickaxe [minecraft:crafting_shapeless]
DEVCHECK [after-start] minecraft:golden_axe <= create_wt:dependencies/minecraft/golden_axe [minecraft:crafting_shapeless]
DEVCHECK [after-start] minecraft:iron_sword <= create_wt:dependencies/minecraft/iron_sword [minecraft:crafting_shapeless]
DEVCHECK [after-start] minecraft:netherite_sword <= create_wt:dependencies/minecraft/netherite_sword [minecraft:crafting_shapeless]
DEVCHECK [after-start] minecraft:netherite_sword <= minecraft:netherite_sword_smithing [minecraft:smithing_transform]
[Server thread/INFO] [create_wt/]: enableVanillaRecipeOverwrite is true: removed 15 vanilla tool crafting recipes
DEVCHECK [after-/reload] enableVanillaRecipeOverwrite=true totalRecipes=3605 blueSkiesRecipes=0
DEVCHECK [after-/reload] create_wt:wooden_hammer <= create_wt:weapons/hammer/wooden [minecraft:crafting_shaped]
DEVCHECK [after-/reload] minecraft:diamond_pickaxe <= create_wt:dependencies/minecraft/diamond_pickaxe [minecraft:crafting_shapeless]
DEVCHECK [after-/reload] minecraft:golden_axe <= create_wt:dependencies/minecraft/golden_axe [minecraft:crafting_shapeless]
DEVCHECK [after-/reload] minecraft:iron_sword <= create_wt:dependencies/minecraft/iron_sword [minecraft:crafting_shapeless]
DEVCHECK [after-/reload] minecraft:netherite_sword <= create_wt:dependencies/minecraft/netherite_sword [minecraft:crafting_shapeless]
DEVCHECK [after-/reload] minecraft:netherite_sword <= minecraft:netherite_sword_smithing [minecraft:smithing_transform]
```
**Fixed, setting false**
```
DEVCHECK [after-start] enableVanillaRecipeOverwrite=false totalRecipes=3600 blueSkiesRecipes=0
DEVCHECK [after-start] create_wt:wooden_hammer <= create_wt:weapons/hammer/wooden [minecraft:crafting_shaped]
DEVCHECK [after-start] minecraft:diamond_pickaxe <= minecraft:diamond_pickaxe [minecraft:crafting_shaped]
DEVCHECK [after-start] minecraft:golden_axe <= minecraft:golden_axe [minecraft:crafting_shaped]
DEVCHECK [after-start] minecraft:iron_sword <= minecraft:iron_sword [minecraft:crafting_shaped]
DEVCHECK [after-start] minecraft:netherite_sword <= minecraft:netherite_sword_smithing [minecraft:smithing_transform]
DEVCHECK [after-/reload] enableVanillaRecipeOverwrite=false totalRecipes=3600 blueSkiesRecipes=0
DEVCHECK [after-/reload] create_wt:wooden_hammer <= create_wt:weapons/hammer/wooden [minecraft:crafting_shaped]
DEVCHECK [after-/reload] minecraft:diamond_pickaxe <= minecraft:diamond_pickaxe [minecraft:crafting_shaped]
DEVCHECK [after-/reload] minecraft:golden_axe <= minecraft:golden_axe [minecraft:crafting_shaped]
DEVCHECK [after-/reload] minecraft:iron_sword <= minecraft:iron_sword [minecraft:crafting_shaped]
DEVCHECK [after-/reload] minecraft:netherite_sword <= minecraft:netherite_sword_smithing [minecraft:smithing_transform]
```
**Fixed, no optional mods (Blue Skies, Alloyed, CP Tweaks, Create SA all absent; Create + Ad Astra present), setting true**
```
DEVCHECK [after-start] enableVanillaRecipeOverwrite=true totalRecipes=3506 blueSkiesRecipes=0
$ grep -E '/(WARN|ERROR|FATAL)\]' run/logs/latest.log | grep -ciE 'create_wt|create_weaponry|blue_skies'
0
```
**Fixed, WITH Blue Skies 1.20.1 (curse.maven blue-skies-312918:5010316 + structure-gel, added to the dev runtime only, not committed)**
```
DEVCHECK [after-start] enableVanillaRecipeOverwrite=true totalRecipes=4428 blueSkiesRecipes=232 createWtBlueSkiesRecipes=100
```
All 100 create_wt Blue Skies recipe files load with Blue Skies present (100 files on disk, 100 loaded). create_wt WARN/ERROR lines: 0. There are 8 lines mentioning blue_skies, all from Create's own `create:cutting/compat/blue_skies/*cherry*` recipes, not this mod.

Other WARN lines in these logs come from other mods or the dev setup, for example CP Tweaks loot modifiers and offline mode.

## Not done / notes
- When a config file is created for the first time, Forge logs one `Configuration file ... create_wt-common.toml is not correct. Correcting` WARN. This is standard Forge behaviour on first creation, not an error. It does not appear once the file exists.
- No dev client run (headless sandbox), so the JEI/creative hiding is checked only by compiling against the JEI 15.2 API. **Zach to check in game:** without Blue Skies, no aquite/charoite/diopside/pyrope/horizonite items or molten fluids in the creative tabs or JEI.
- Existing worlds and packs: the default stays true, so the behaviour stays the same, except that servers where Forge's copy used to win now really get the overwrite. That is what the setting promises.
