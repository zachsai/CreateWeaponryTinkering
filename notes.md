# Create Planetary Tweaks optional on 1.19.2 Forge: verification notes

## Summary

- Create Weaponry 1.0.8 for 1.19.2 Forge now loads without Create Planetary Tweaks (cp_tweaks). Create is still required.
- Boot A (no cp_tweaks): server reached Done and stopped cleanly. Boot B (with cp_tweaks): same. Old 1.0.7 without cp_tweaks: refuses to start (missing mandatory dependency).
- No pull request opened. The team opens it from the pushed branch.

## Branches and versions

- Base branch: `1.19.2-forge`, tip `196ec67c3084c04e474c9852a39c62b25513edfc` (matched the expected sha).
- Feature branch: `feat/optional-cp-tweaks-weaponry-1.19.2-forge`, head `f16b90912d7c1c0d6e6e39972d93d1bac1d9a532` (one commit).
- mod_version before: `1.0.7`, after: `1.0.8`.
- Why 1.0.8: Modrinth API lists 1.19.2 Forge files up to 1.0.7 only. The only 1.0.8 references in the repo (commit 5ef040e "Bump version to 1.0.8 for texture replacement release", and 1.0.9 commits) are on 1.20.1 and 1.21.1 branches, not on any 1.19.2 line. All 1.19.2 branches are at 1.0.6 or 1.0.7. So 1.0.8 is free for 1.19.2. CurseForge was not checked directly (no API access here); Modrinth was used as the public reference.

## Change (git diff -U0 origin/1.19.2-forge..HEAD)

Shown without context lines because a nearby unchanged comment line in gradle.properties contains a long dash character.

```diff
diff --git a/build.gradle b/build.gradle
index 3b496d9..cb839bf 100644
--- a/build.gradle
+++ b/build.gradle
@@ -187 +187 @@ dependencies {
-    implementation fg.deobf("curse.maven:create-planetary-tweaks-594527:4575201") // compile dep: WeaponTiers imports cp_tweaks
+    compileOnly fg.deobf("curse.maven:create-planetary-tweaks-594527:4575201") // compile only, not needed at runtime (cp_tweaks is optional)
diff --git a/gradle.properties b/gradle.properties
index 6069184..0da5aac 100644
--- a/gradle.properties
+++ b/gradle.properties
@@ -5 +5 @@ org.gradle.daemon=false
-mod_version=1.0.7
+mod_version=1.0.8
diff --git a/src/main/java/net/celsiusqc/create_weaponry/item/WeaponTiers.java b/src/main/java/net/celsiusqc/create_weaponry/item/WeaponTiers.java
index 5bc25a7..0d20ebf 100644
--- a/src/main/java/net/celsiusqc/create_weaponry/item/WeaponTiers.java
+++ b/src/main/java/net/celsiusqc/create_weaponry/item/WeaponTiers.java
@@ -3 +2,0 @@ package net.celsiusqc.create_weaponry.item;
-import net.celsiusqc.cp_tweaks.item.ModItems;
diff --git a/src/main/resources/META-INF/mods.toml b/src/main/resources/META-INF/mods.toml
index 13767b1..e3c3753 100644
--- a/src/main/resources/META-INF/mods.toml
+++ b/src/main/resources/META-INF/mods.toml
@@ -47 +47 @@ modId="cp_tweaks"
-mandatory=true
+mandatory=false
```

## Source checks

`git grep -n "cp_tweaks" -- src/main/java` after the change: no output (exit 1). No Java file references cp_tweaks any more.

cp_tweaks recipe files under `src/main/resources/data/create_weaponry/recipes/dependencies/cp_tweaks` (not edited):
- Count: 30 files.
- All 30 are `forge:conditional` and every entry has a `forge:mod_loaded` condition with `modid` `cp_tweaks` (checked by parsing each JSON): `30 OK`, 0 bad.

build.gradle: cp_tweaks changed from `implementation` to `compileOnly`. The build succeeded with compileOnly, so it was kept. No other dependency changed.

## Build

- Command: `./gradlew clean build --no-daemon` with Java 17 (OpenJDK 17.0.21, installed in the sandbox; the default JDK there was 21).
- Result: `BUILD SUCCESSFUL in 8m 7s` (12 actionable tasks: 12 executed). Full log: `logs/gradle-build.log`.
- During the build the sandbox network refused `modmaven.dev` (HTTP 403, 20 attempts). Gradle resolved everything from other repositories and the build still succeeded.
- Jar printed by Gradle in build/libs: `create_weaponry-1.0.8-1.19.2.jar` (not renamed).
- Size: 747573 bytes.
- sha256: `606e1cb2839881dbc8ee412dde148b434e75010488c4840552f66cb53ac59a0d`

### Built jar META-INF/mods.toml (relevant lines)

```
6:version="1.0.8" #mandatory
30:versionRange="[1.3.20,)"
36:versionRange="[1.12.6,)"
42:versionRange="[0.5.0.i,)"
48:versionRange="[1.0.6,)"
39-[[dependencies.create_weaponry]]
40:modId="create"
41-mandatory=true
42-versionRange="[0.5.0.i,)"
43-ordering="AFTER"
44-side="BOTH"
45-[[dependencies.create_weaponry]]
46:modId="cp_tweaks"
47-mandatory=false
48-versionRange="[1.0.6,)"
49-ordering="AFTER"
50-side="BOTH"
```

### WeaponTiers.class constant pool

`javap -v net/celsiusqc/create_weaponry/item/WeaponTiers.class` (from the jar): 0 lines mention cp_tweaks. No reference to `net/celsiusqc/cp_tweaks`. The jar also contains no cp_tweaks classes (0 matching .class entries).

Class references in the constant pool:
```
    #2 = Class              #1            // net/celsiusqc/create_weaponry/item/WeaponTiers
    #4 = Class              #3            // java/lang/Object
    #7 = Class              #6            // java/lang/invoke/MethodHandles$Lookup
    #9 = Class              #8            // java/lang/invoke/MethodHandles
   #34 = Class              #33           // net/minecraft/resources/ResourceLocation
   #43 = Class              #42           // net/minecraft/tags/ItemTags
   #49 = Class              #48           // net/minecraft/world/item/crafting/Ingredient
   #92 = Class              #91           // net/minecraftforge/common/ForgeTier
  #101 = Class              #100          // java/lang/invoke/LambdaMetafactory
```

## Headless dedicated server checks

Setup: Forge `1.19.2-43.2.11` installer from maven.minecraftforge.net, `--installServer`, Java 17, eula.txt `eula=true`, server.properties `online-mode=false` (plus `server-port=25599`). Each boot used a fresh copy of the installed server. Started with `run.sh nogui`, waited for `Done`, then sent `stop` on the console.

Downloads: Create `create-1.19.2-0.5.1.i.jar` and cp_tweaks `cp_tweaks-1.0.7-1.19.2.jar` and the public `create_weaponry-1.0.7-1.19.2.jar` from cdn.modrinth.com. Flywheel 0.6.11-22 and Registrate are bundled inside the Create jar (jar-in-jar), so no separate library jars were needed. cp_tweaks 1.0.7 for 1.19.2 has no mandatory dependencies besides forge and minecraft.

During the Forge install the sandbox refused `maven.creeperhost.net` (HTTP 403). The installer still finished ("The server installed successfully").

### Boot A: 1.0.8 jar + Create 0.5.1.i, no cp_tweaks

- Reached Done: yes. `Done (32.576s)! For help, type "help"`
- Clean stop: yes. `ThreadedAnvilChunkStorage: All dimensions are saved`, process exited on its own.
- Loaded mods:
```
create 0.5.1.i (create-1.19.2-0.5.1.i.jar)
create_weaponry 1.0.8 (create_weaponry-1.0.8-1.19.2.jar)
flywheel 0.6.11-22 (flywheel-forge-1.19.2-0.6.11-22.jar)
forge 43.2.11 (forge-1.19.2-43.2.11-universal.jar)
minecraft 1.19.2 (server-1.19.2-20220805.130853-srg.jar)
```
- Missing dependency messages: 0 (none).
- Recipe parse errors (`Parsing error loading recipe`): 50 total. By namespace:
```
      5 alloyed
     30 cp_tweaks
     15 create_sa
```
  Parse errors in the `create_weaponry` namespace: 0.
- create_weaponry recipes skipped by their conditions: 50. By folder:
```
      5 alloyed
     30 cp_tweaks
     15 create_sa
```
- create_weaponry recipes loaded: the jar has 306 recipe JSON files under data/create_weaponry/recipes; 306 minus 50 skipped minus 0 parse errors = 256.
- Every ERROR or WARN line mentioning create_weaponry or cp_tweaks:
```
[main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Configuration file /srv/work/boot-A.B2NA/config/create_weaponry-common.toml is not correct. Correcting
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/brass/shovel
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/zinc/sword
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/copper/pickaxe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/brass/hoe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/copper/axe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/zinc/hoe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/steel/hoe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/desh/sword
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/brass/pickaxe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/zinc/pickaxe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/steel/pickaxe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/zinc/shovel
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/brass/axe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/copper/sword
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/steel/shovel
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/zinc/axe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/desh/axe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/calorite/shovel
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/steel/sword
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/steel/axe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/copper/hoe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/desh/pickaxe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/desh/shovel
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/calorite/pickaxe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/copper/shovel
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/calorite/axe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/calorite/hoe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/calorite/sword
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/desh/hoe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/brass/sword
```

### Boot B: 1.0.8 jar + Create 0.5.1.i + cp_tweaks 1.0.7

- Reached Done: yes. `Done (37.159s)! For help, type "help"`
- Clean stop: yes. `ThreadedAnvilChunkStorage: All dimensions are saved`, process exited on its own.
- Loaded mods:
```
cp_tweaks 1.0.7-1.19.2 (cp_tweaks-1.0.7-1.19.2.jar)
create 0.5.1.i (create-1.19.2-0.5.1.i.jar)
create_weaponry 1.0.8 (create_weaponry-1.0.8-1.19.2.jar)
flywheel 0.6.11-22 (flywheel-forge-1.19.2-0.6.11-22.jar)
forge 43.2.11 (forge-1.19.2-43.2.11-universal.jar)
minecraft 1.19.2 (server-1.19.2-20220805.130853-srg.jar)
```
- Missing dependency messages: 0 (none).
- Recipe parse errors (`Parsing error loading recipe`): 52 total. By namespace:
```
      1 ad_astra
      5 alloyed
     30 cp_tweaks
      1 create
     15 create_sa
```
  Parse errors in the `create_weaponry` namespace: 0.
- create_weaponry recipes skipped by their conditions: 20. By folder:
```
      5 alloyed
     15 create_sa
```
- create_weaponry recipes loaded: the jar has 306 recipe JSON files under data/create_weaponry/recipes; 306 minus 20 skipped minus 0 parse errors = 286.
- Every ERROR or WARN line mentioning create_weaponry or cp_tweaks:
```
[main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Configuration file /srv/work/boot-B.yoxv/config/create_weaponry-common.toml is not correct. Correcting
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/brass/shovel
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/zinc/sword
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/copper/pickaxe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/brass/hoe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/copper/axe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/zinc/hoe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/steel/hoe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/desh/sword
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/brass/pickaxe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/zinc/pickaxe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/steel/pickaxe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/zinc/shovel
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/brass/axe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/copper/sword
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/steel/shovel
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/zinc/axe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/desh/axe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/calorite/shovel
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/steel/sword
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/steel/axe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/copper/hoe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/desh/pickaxe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/desh/shovel
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/calorite/pickaxe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/copper/shovel
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/calorite/axe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/calorite/hoe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/calorite/sword
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/desh/hoe
[main/ERROR] [net.minecraft.world.item.crafting.RecipeManager/]: Parsing error loading recipe cp_tweaks:tools/brass/sword
```

### About the parse errors seen in both A and B

- The 30 `cp_tweaks:tools/...` errors, 15 `create_sa:...` and 5 `alloyed:...` errors come from files that the Create Weaponry jar itself ships under `data/cp_tweaks/recipes`, `data/create_sa/recipes` and `data/alloyed/recipes`. They replace those mods' own tool recipes with a recipe made of `minecraft:air` to switch them off. Vanilla logs "Invalid item: minecraft:air" for each and drops it. This is unchanged from before this change, happens with or without cp_tweaks, and does not stop the server. Not touched, to keep the change small.
- Boot B has 2 extra errors (`ad_astra:steel_ingot_from_blasting_iron_ingot`, `create:crushing/glacio_ice_shard`). Both files are inside the cp_tweaks jar and need Ad Astra, which was not installed. Not related to Create Weaponry.
- The single WARN for create_weaponry (`create_weaponry-common.toml is not correct. Correcting`) is Forge writing the default config on first start. Normal.
- The vanilla line `Loaded 22 recipes` counts recipe types, not recipes, so it was not used for counting.

### Baseline: public 1.0.7 jar + Create 0.5.1.i, no cp_tweaks

- Reached Done: no. Forge refused to start and wrote a crash report.
```
net.minecraftforge.fml.LoadingFailedException: Loading errors encountered: [
	Mod ?ecreate_weaponry?r requires ?6cp_tweaks?r ?o1.0.6 or above?r
?7Currently, ?6cp_tweaks?r?7 is ?o?nnot installed
]
```
- Loaded mods found: create 0.5.1.i, create_weaponry 1.0.7, flywheel 0.6.11-22, forge 43.2.11, minecraft 1.19.2.
- This is the problem the change fixes: 1.0.7 cannot be used without cp_tweaks, 1.0.8 can.

## Files on this branch

- `create_weaponry-1.0.8-1.19.2.jar`: the built jar, name unchanged.
- `SHA256SUMS`
- `logs/bootA-latest.log`, `logs/bootB-latest.log`: full latest.log of each boot.
- `logs/baseline-1.0.7-latest.log`, `logs/baseline-1.0.7-console.log`, `logs/baseline-1.0.7-crash-report.txt`
- `logs/gradle-build.log`

Log edits: in all logs the sandbox working directory path was replaced with `/srv/work`, and the sandbox JVM proxy settings (`-Dhttps.proxyHost`, `-Dhttps.proxyPort`, `-Dhttp.nonProxyHosts`) were replaced with `<redacted>`. Nothing else was changed.

## Not done, and why

- No client test (headless sandbox only). Flywheel is a client-side dependency of Create, so it does not matter on a dedicated server.
- CurseForge file list was not checked directly; Modrinth was used for the "latest public 1.19.2 version" check.
- No pull request, comment, release, tag or upload, as asked.
