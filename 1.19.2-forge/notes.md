# 1.19.2-forge results

- Base branch: `1.19.2-forge` at `db25bb951fb23e10f446328fc6e21882c1ab92a4` (matched the brief)
- Fix branch: `fix/player-feedback-weaponry-1.19.2-forge` at `711c8d0d55a0d9368ac8a8721e0c537d310683ae`
- mod_version: 1.0.5 -> 1.0.6 (`mc_version` unchanged)
- Jar: `create_weaponry-1.0.6-1.19.2.jar` (see SHA256SUMS). Built with `./gradlew clean build` (Java 17): BUILD SUCCESSFUL. The mod id and namespace are still `create_weaponry`.

## What changed per bug

### 1. Vanilla tool crafting follows a config (new on 1.19.2)
- New COMMON config `config/create_weaponry-common.toml` with `[items] enableVanillaRecipeOverwrite = true`. It uses the same name and default as 1.20.1, and the same (improved) comment text as the 1.20.1 fix branch. It is registered with `ModLoadingContext.registerConfig(ModConfig.Type.COMMON, ...)`.
- New recipe condition `create_weaponry:config` (`crafting/ConfigEnabledCondition.java`). It has the same JSON shape as 1.20.1 (`"config"`, optional `"value"`, default true). It is registered with `CraftingHelper.register` during `RegisterEvent` for recipe serializers.
- `data/minecraft/recipes/{iron,golden,diamond}_{sword,pickaxe,axe,shovel,hoe}.json` (15 files) now contain the real vanilla 1.19.2 recipe bodies (copied from the 1.19.2 jar) with `"value": false`.
- The 20 handle+head recipes (those 15 plus `netherite_*`) moved to `data/create_weaponry/recipes/dependencies/minecraft/` with the condition set to true. This is the same layout as 1.20.1. Their recipe IDs change from `minecraft:<tool>` to `create_weaponry:dependencies/minecraft/<tool>`; no advancement or other file referenced the old IDs.
- `crafting/VanillaToolRecipeFilter.java`: the same order-independent safety net as 1.20.1. Forge 1.19.2 also ships its own copies of these recipe files, and data pack order on a server is not guaranteed. When the setting is true, it removes the 15 vanilla IDs after every data load.
- Netherite: vanilla 1.19.2 uses `minecraft:netherite_<tool>_smithing` (legacy `minecraft:smithing` type), which the mod never overrode. It stays available in both modes (see dumps). The mod's netherite handle+head route loads only when the setting is true.

### 2. Wooden hammer vs sign
- `recipes/weapons/hammer/wooden.json`: now **6 logs (any wood type) in the top two rows, 1 stick in the middle of the bottom row**, the same as the other branches. This branch has no enableHammers config, so there was no condition to keep (none added).
- Clash check against all vanilla 1.19.2 recipes: `pattern ['###', '###', ' / '] logs-tag size 36 clashes: NONE`.

### 3. Blue Skies
- **Important finding:** on 1.19.2 the mandatory dependency CP Tweaks (curse file 4575201) itself declares Blue Skies, Ad Astra, Create and Alex's Mobs as **mandatory**. So on 1.19.2 Blue Skies is always installed whenever this mod loads, and the "Blue Skies absent" case cannot happen.
- Still did the same safe sweep, so behaviour matches 1.20.1 if that ever changes:
  - Added `forge:mod_loaded blue_skies` to the 72 unguarded Blue Skies recipes: `head/{aquite,charoite,diopside,horizonite,pyrope}/*` (45), `melting/<those 5 + falsite + ventium>.json` (7), and `weapons/{glaive,hammer,katana,mace}/<those 5>.json` (20). The `data/blue_skies/recipes` tool recipes were already guarded with `"conditions"`.
  - Blue Skies-metal items (heads, weapons, molten buckets; 70 registrations in `ModItems`) get the creative tab only when Blue Skies is loaded (`util/OptionalMods.blueSkiesTab`). On 1.19.2 JEI lists items from creative tabs, so this hides them there too. Items stay registered.
- alloyed / cp_tweaks / create_sa: every recipe that names their items was already guarded. No changes.

## Tests run (dedicated dev server `./gradlew runServer`, headless, flat world)
To start the dev server at all, CP Tweaks' mandatory dependencies had to be on the dev runtime. I uncommented these existing `build.gradle` lines **for the test only** and restored the file before committing (the committed build.gradle is unchanged): Create 4550987, Blue Skies 3966273, Structure Gel 4489756, Ad Astra 4452052, Resourceful Config/Lib, Botarium, Alex's Mobs 4159154, Citadel 4473243. A temporary `DevRecipeDump` class (same as on 1.20.1, not committed, not in the jar) dumps the recipes, runs `/reload`, dumps again and stops the server. Gradle exits with code 1 after the server stops because the ForgeGradle 5 daemon is killed by the halt. The dumps are complete.

**Setting true**
```
DEVCHECK [after-start] enableVanillaRecipeOverwrite=true totalRecipes=3762 blueSkiesRecipes=206
DEVCHECK [after-start] create_weaponry:wooden_hammer <= create_weaponry:weapons/hammer/wooden [minecraft:crafting_shaped]
DEVCHECK [after-start] minecraft:diamond_pickaxe <= create_weaponry:dependencies/minecraft/diamond_pickaxe [minecraft:crafting_shapeless]
DEVCHECK [after-start] minecraft:golden_axe <= create_weaponry:dependencies/minecraft/golden_axe [minecraft:crafting_shapeless]
DEVCHECK [after-start] minecraft:iron_sword <= create_weaponry:dependencies/minecraft/iron_sword [minecraft:crafting_shapeless]
DEVCHECK [after-start] minecraft:netherite_sword <= create_weaponry:dependencies/minecraft/netherite_sword [minecraft:crafting_shapeless]
DEVCHECK [after-start] minecraft:netherite_sword <= minecraft:netherite_sword_smithing [minecraft:smithing]
DEVCHECK [after-/reload] enableVanillaRecipeOverwrite=true totalRecipes=3762 blueSkiesRecipes=206
DEVCHECK [after-/reload] create_weaponry:wooden_hammer <= create_weaponry:weapons/hammer/wooden [minecraft:crafting_shaped]
DEVCHECK [after-/reload] minecraft:diamond_pickaxe <= create_weaponry:dependencies/minecraft/diamond_pickaxe [minecraft:crafting_shapeless]
DEVCHECK [after-/reload] minecraft:golden_axe <= create_weaponry:dependencies/minecraft/golden_axe [minecraft:crafting_shapeless]
DEVCHECK [after-/reload] minecraft:iron_sword <= create_weaponry:dependencies/minecraft/iron_sword [minecraft:crafting_shapeless]
DEVCHECK [after-/reload] minecraft:netherite_sword <= create_weaponry:dependencies/minecraft/netherite_sword [minecraft:crafting_shapeless]
DEVCHECK [after-/reload] minecraft:netherite_sword <= minecraft:netherite_sword_smithing [minecraft:smithing]
```
**Setting false**
```
DEVCHECK [after-start] enableVanillaRecipeOverwrite=false totalRecipes=3757 blueSkiesRecipes=206
DEVCHECK [after-start] create_weaponry:wooden_hammer <= create_weaponry:weapons/hammer/wooden [minecraft:crafting_shaped]
DEVCHECK [after-start] minecraft:diamond_pickaxe <= minecraft:diamond_pickaxe [minecraft:crafting_shaped]
DEVCHECK [after-start] minecraft:golden_axe <= minecraft:golden_axe [minecraft:crafting_shaped]
DEVCHECK [after-start] minecraft:iron_sword <= minecraft:iron_sword [minecraft:crafting_shaped]
DEVCHECK [after-start] minecraft:netherite_sword <= minecraft:netherite_sword_smithing [minecraft:smithing]
DEVCHECK [after-/reload] enableVanillaRecipeOverwrite=false totalRecipes=3757 blueSkiesRecipes=206
DEVCHECK [after-/reload] create_weaponry:wooden_hammer <= create_weaponry:weapons/hammer/wooden [minecraft:crafting_shaped]
DEVCHECK [after-/reload] minecraft:diamond_pickaxe <= minecraft:diamond_pickaxe [minecraft:crafting_shaped]
DEVCHECK [after-/reload] minecraft:golden_axe <= minecraft:golden_axe [minecraft:crafting_shaped]
DEVCHECK [after-/reload] minecraft:iron_sword <= minecraft:iron_sword [minecraft:crafting_shaped]
DEVCHECK [after-/reload] minecraft:netherite_sword <= minecraft:netherite_sword_smithing [minecraft:smithing]
```
**Filter proof: setting true, with the 15 `data/minecraft/recipes` override files temporarily removed (simulates Forge's copy winning the pack order)**
```
[main/INFO] [ne.ce.cr.cr.VanillaToolRecipeFilter/]: enableVanillaRecipeOverwrite is true: removed 15 vanilla tool crafting recipes
DEVCHECK [after-start] enableVanillaRecipeOverwrite=true totalRecipes=3762 blueSkiesRecipes=206
DEVCHECK [after-start] create_weaponry:wooden_hammer <= create_weaponry:weapons/hammer/wooden [minecraft:crafting_shaped]
DEVCHECK [after-start] minecraft:diamond_pickaxe <= create_weaponry:dependencies/minecraft/diamond_pickaxe [minecraft:crafting_shapeless]
DEVCHECK [after-start] minecraft:golden_axe <= create_weaponry:dependencies/minecraft/golden_axe [minecraft:crafting_shapeless]
DEVCHECK [after-start] minecraft:iron_sword <= create_weaponry:dependencies/minecraft/iron_sword [minecraft:crafting_shapeless]
DEVCHECK [after-start] minecraft:netherite_sword <= create_weaponry:dependencies/minecraft/netherite_sword [minecraft:crafting_shapeless]
DEVCHECK [after-start] minecraft:netherite_sword <= minecraft:netherite_sword_smithing [minecraft:smithing]
[Server thread/INFO] [ne.ce.cr.cr.VanillaToolRecipeFilter/]: enableVanillaRecipeOverwrite is true: removed 15 vanilla tool crafting recipes
```
**Log grep** `grep -E '/(WARN|ERROR|FATAL)\]' run/logs/latest.log | grep -ciE 'create_weaponry'`: true run 0, false run 0.

## Not done / notes
- A "no optional mods" start is impossible on 1.19.2: CP Tweaks is mandatory and requires Blue Skies, Ad Astra and Alex's Mobs (see above).
- Network: `modmaven.dev` (JEI mirror in build.gradle) and `moddinglegacy.com` are refused by this sandbox's network. Nothing needed came from them (all JEI deps on this branch are commented out), so builds succeed. I did not work around it.
- No JEI or dev client on this branch, so the creative/JEI hiding was not checked visually. **Zach to check in game.**
