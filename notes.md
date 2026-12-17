# Release build: Create Weaponry Tinkering 1.21.1 NeoForge 1.0.11

## Source
- Repo: https://github.com/zachsai/CreateWeaponryTinkering
- Branch: `1.21.1-neoforge`
- Built commit: `2a66cdd16b48b735ac84fcff971fd79ce1ae8655` (matches expected; merge of PR #15)
- Tree: `446aa0e767ffb3fd29735230d287e207f8c28961` (matches expected)
- `gradle.properties`: `mod_version=1.0.11`
- `git diff --stat 5c36069a HEAD` (PR #15 head): **empty**
- Working tree after build: clean (`git status --short` empty). No source changes.

## Build
- JDK: OpenJDK 21.0.13.1, Gradle 8.13 (wrapper)
- Attempt 1 `./gradlew clean build --no-daemon`: FAILED, HTTP 429 Too Many Requests from repo.maven.apache.org (junit/jcommander/jquery jars).
- Attempt 2 (retry after 60 s, same command): FAILED in `:neoFormMergeMappings` ("The data element mappings is empty", seen with `--stacktrace` on attempt 3). No network error.
- Running `:neoFormMergeMappings` alone succeeded; attempt 4 `clean build` then failed in `:neoFormApplyForgesAccessTransformer`.
- Diagnosis: NeoGradle build-tool issue when `clean` and `build` run in one invocation with the configuration cache enabled (clean removes files the later NeoForm steps expect). Not a code problem.
- Smallest safe choice: ran the same tasks as two invocations, `./gradlew clean --no-daemon` then `./gradlew build --no-daemon`. Result: **BUILD SUCCESSFUL**. No flags or source changed.

Last lines of the successful build output:
```
You can use '--warning-mode all' to show the individual deprecation warnings and determine if they come from your own scripts or plugins.
For more on this, please refer to https://docs.gradle.org/8.13/userguide/command_line_interface.html#sec:command_line_warnings in the Gradle documentation.
BUILD SUCCESSFUL in 2m 17s
33 actionable tasks: 17 executed, 8 from cache, 8 up-to-date
Configuration cache entry stored.
```

## Jar
`build/libs` contained exactly one file (no -sources/-javadoc/-slim/-dev variants):
```
-rw-r--r-- 1 root root 757424 Dec 17 07:50 create_wt-neoforge-1.21.1-1.0.11.jar
```
- Name: `create_wt-neoforge-1.21.1-1.0.11.jar` (not renamed)
- Size: 757424 bytes
- sha256: `0594202e073a60be9108b0bef02222a2ee1ec19f33b2912f561842fb21a82d2a`

## Content checks
a. `META-INF/neoforge.mods.toml`:
```
5:license="All Rights Reserved"
11:version="1.0.11" #mandatory
```
`META-INF/MANIFEST.MF` contains only `Manifest-Version: 1.0`; no Implementation-Version present.

b. Molten blockstates (15 of 15):
```
assets/create_wt/blockstates/molten_aquite_block.json
assets/create_wt/blockstates/molten_brass_block.json
assets/create_wt/blockstates/molten_calorite_block.json
assets/create_wt/blockstates/molten_charoite_block.json
assets/create_wt/blockstates/molten_copper_block.json
assets/create_wt/blockstates/molten_desh_block.json
assets/create_wt/blockstates/molten_diamond_block.json
assets/create_wt/blockstates/molten_diopside_block.json
assets/create_wt/blockstates/molten_gold_block.json
assets/create_wt/blockstates/molten_horizonite_block.json
assets/create_wt/blockstates/molten_iron_block.json
assets/create_wt/blockstates/molten_netherite_block.json
assets/create_wt/blockstates/molten_pyrope_block.json
assets/create_wt/blockstates/molten_steel_block.json
assets/create_wt/blockstates/molten_zinc_block.json
```
Molten block models (15 of 15):
```
assets/create_wt/models/block/molten_aquite_block.json
assets/create_wt/models/block/molten_brass_block.json
assets/create_wt/models/block/molten_calorite_block.json
assets/create_wt/models/block/molten_charoite_block.json
assets/create_wt/models/block/molten_copper_block.json
assets/create_wt/models/block/molten_desh_block.json
assets/create_wt/models/block/molten_diamond_block.json
assets/create_wt/models/block/molten_diopside_block.json
assets/create_wt/models/block/molten_gold_block.json
assets/create_wt/models/block/molten_horizonite_block.json
assets/create_wt/models/block/molten_iron_block.json
assets/create_wt/models/block/molten_netherite_block.json
assets/create_wt/models/block/molten_pyrope_block.json
assets/create_wt/models/block/molten_steel_block.json
assets/create_wt/models/block/molten_zinc_block.json
```

c. Compat classes present:
```
-rw-r--r-- 1 root root 5029 Dec 17 07:50 JEIPlugin.class
-rw-r--r-- 1 root root 1428 Dec 17 07:50 OptionalMods.class
```
OptionalMods Blue Skies check (javap):
```
  public static final java.lang.String BLUE_SKIES = "blue_skies";
  private static final java.lang.String[] BLUE_SKIES_METALS;
  public static boolean isBlueSkiesLoaded();
       3: ldc           #15                 // String blue_skies
       5: invokevirtual #17                 // Method net/neoforged/fml/ModList.isLoaded:(Ljava/lang/String;)Z
  public static boolean isBlueSkiesOnly(net.minecraft.resources.ResourceLocation);
      18: getstatic     #37                 // Field BLUE_SKIES_METALS:[Ljava/lang/String;
      29: putstatic     #37                 // Field BLUE_SKIES_METALS:[Ljava/lang/String;
```

d. Molten fire overlay:
```
net/celsiusqc/create_wt/client/MoltenFireOverlay.class
net/celsiusqc/create_wt/client/MoltenFireShader.class
assets/create_wt/shaders/core/molten_fire.fsh
assets/create_wt/shaders/core/molten_fire.json
assets/create_wt/shaders/core/molten_fire.vsh
```

e. Class file major version: all 37 mod classes are major version **65** (Java 21).

## Diff against PR #15 head
`git diff --stat 5c36069a HEAD` → empty (no output).
