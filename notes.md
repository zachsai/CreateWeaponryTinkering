# Molten fluid overlay fix: 1.20.1 Forge verification

- Base branch: fix/leftovers-weaponry-1.20.1-forge @ d50a807 (d50a807e92b8765e05505ea9d758e45d6cd22227)
- New branch: fix/leftovers-weaponry-1.20.1-forge-overlay @ e684951363b666f31c5daf6bf1d5c37201bb6309
- mod_version: 1.0.12 (unchanged, still unreleased)
- Changed: src/main/java/net/celsiusqc/create_wt/fluid/ModFluidTypes.java only (14 lines). No png added or changed.
- Jar: create_wt-forge-1.20.1-1.0.12.jar
- sha256: 190ef033a48a74388df36fbd4484efdbd3275907d67f280a644cedb764fd1fd9
- Blockstates in jar: 15 (expected 15)

## Texture check before fix (every ResourceLocation in ModFluidTypes.java)
```
constant                         path                                       exists
MOLTEN_GOLD_STILL_RL             block/fluid/gold/still                     yes
MOLTEN_GOLD_FLOWING_RL           block/fluid/gold/flowing                   yes
MOLTEN_GOLD_RL                   block/fluid/gold/flowing                   yes
MOLTEN_IRON_STILL_RL             block/fluid/iron/still                     yes
MOLTEN_IRON_FLOWING_RL           block/fluid/iron/flowing                   yes
MOLTEN_IRON_RL                   block/fluid/molten_iron/flowing            NO
MOLTEN_AQUITE_STILL_RL           block/fluid/aquite/still                   yes
MOLTEN_AQUITE_FLOWING_RL         block/fluid/aquite/flowing                 yes
MOLTEN_AQUITE_RL                 block/fluid/molten_aquite/flowing          NO
MOLTEN_CHAROITE_STILL_RL         block/fluid/charoite/still                 yes
MOLTEN_CHAROITE_FLOWING_RL       block/fluid/charoite/flowing               yes
MOLTEN_CHAROITE_RL               block/fluid/molten_charoite/flowing        NO
MOLTEN_DIOPSIDE_STILL_RL         block/fluid/diopside/still                 yes
MOLTEN_DIOPSIDE_FLOWING_RL       block/fluid/diopside/flowing               yes
MOLTEN_DIOPSIDE_RL               block/fluid/molten_diopside/flowing        NO
MOLTEN_PYROPE_STILL_RL           block/fluid/pyrope/still                   yes
MOLTEN_PYROPE_FLOWING_RL         block/fluid/pyrope/flowing                 yes
MOLTEN_PYROPE_RL                 block/fluid/molten_pyrope/flowing          NO
MOLTEN_HORIZONITE_STILL_RL       block/fluid/horizonite/still               yes
MOLTEN_HORIZONITE_FLOWING_RL     block/fluid/horizonite/flowing             yes
MOLTEN_HORIZONITE_RL             block/fluid/molten_horizonite/flowing      NO
MOLTEN_BRASS_STILL_RL            block/fluid/brass/still                    yes
MOLTEN_BRASS_FLOWING_RL          block/fluid/brass/flowing                  yes
MOLTEN_BRASS_RL                  block/fluid/molten_brass/flowing           NO
MOLTEN_COPPER_STILL_RL           block/fluid/copper/still                   yes
MOLTEN_COPPER_FLOWING_RL         block/fluid/copper/flowing                 yes
MOLTEN_COPPER_RL                 block/fluid/molten_copper/flowing          NO
MOLTEN_DIAMOND_STILL_RL          block/fluid/diamond/still                  yes
MOLTEN_DIAMOND_FLOWING_RL        block/fluid/diamond/flowing                yes
MOLTEN_DIAMOND_RL                block/fluid/molten_diamond/flowing         NO
MOLTEN_NETHERITE_STILL_RL        block/fluid/netherite/still                yes
MOLTEN_NETHERITE_FLOWING_RL      block/fluid/netherite/flowing              yes
MOLTEN_NETHERITE_RL              block/fluid/molten_netherite/flowing       NO
MOLTEN_STEEL_STILL_RL            block/fluid/steel/still                    yes
MOLTEN_STEEL_FLOWING_RL          block/fluid/steel/flowing                  yes
MOLTEN_STEEL_RL                  block/fluid/molten_steel/flowing           NO
MOLTEN_ZINC_STILL_RL             block/fluid/zinc/still                     yes
MOLTEN_ZINC_FLOWING_RL           block/fluid/zinc/flowing                   yes
MOLTEN_ZINC_RL                   block/fluid/molten_zinc/flowing            NO
MOLTEN_CALORITE_STILL_RL         block/fluid/calorite/still                 yes
MOLTEN_CALORITE_FLOWING_RL       block/fluid/calorite/flowing               yes
MOLTEN_CALORITE_RL               block/fluid/molten_calorite/flowing        NO
MOLTEN_DESH_STILL_RL             block/fluid/desh/still                     yes
MOLTEN_DESH_FLOWING_RL           block/fluid/desh/flowing                   yes
MOLTEN_DESH_RL                   block/fluid/molten_desh/flowing            NO
total: 45
missing: 14
```

## Texture check after fix
```
constant                         path                                       exists
MOLTEN_GOLD_STILL_RL             block/fluid/gold/still                     yes
MOLTEN_GOLD_FLOWING_RL           block/fluid/gold/flowing                   yes
MOLTEN_GOLD_RL                   block/fluid/gold/flowing                   yes
MOLTEN_IRON_STILL_RL             block/fluid/iron/still                     yes
MOLTEN_IRON_FLOWING_RL           block/fluid/iron/flowing                   yes
MOLTEN_IRON_RL                   block/fluid/iron/flowing                   yes
MOLTEN_AQUITE_STILL_RL           block/fluid/aquite/still                   yes
MOLTEN_AQUITE_FLOWING_RL         block/fluid/aquite/flowing                 yes
MOLTEN_AQUITE_RL                 block/fluid/aquite/flowing                 yes
MOLTEN_CHAROITE_STILL_RL         block/fluid/charoite/still                 yes
MOLTEN_CHAROITE_FLOWING_RL       block/fluid/charoite/flowing               yes
MOLTEN_CHAROITE_RL               block/fluid/charoite/flowing               yes
MOLTEN_DIOPSIDE_STILL_RL         block/fluid/diopside/still                 yes
MOLTEN_DIOPSIDE_FLOWING_RL       block/fluid/diopside/flowing               yes
MOLTEN_DIOPSIDE_RL               block/fluid/diopside/flowing               yes
MOLTEN_PYROPE_STILL_RL           block/fluid/pyrope/still                   yes
MOLTEN_PYROPE_FLOWING_RL         block/fluid/pyrope/flowing                 yes
MOLTEN_PYROPE_RL                 block/fluid/pyrope/flowing                 yes
MOLTEN_HORIZONITE_STILL_RL       block/fluid/horizonite/still               yes
MOLTEN_HORIZONITE_FLOWING_RL     block/fluid/horizonite/flowing             yes
MOLTEN_HORIZONITE_RL             block/fluid/horizonite/flowing             yes
MOLTEN_BRASS_STILL_RL            block/fluid/brass/still                    yes
MOLTEN_BRASS_FLOWING_RL          block/fluid/brass/flowing                  yes
MOLTEN_BRASS_RL                  block/fluid/brass/flowing                  yes
MOLTEN_COPPER_STILL_RL           block/fluid/copper/still                   yes
MOLTEN_COPPER_FLOWING_RL         block/fluid/copper/flowing                 yes
MOLTEN_COPPER_RL                 block/fluid/copper/flowing                 yes
MOLTEN_DIAMOND_STILL_RL          block/fluid/diamond/still                  yes
MOLTEN_DIAMOND_FLOWING_RL        block/fluid/diamond/flowing                yes
MOLTEN_DIAMOND_RL                block/fluid/diamond/flowing                yes
MOLTEN_NETHERITE_STILL_RL        block/fluid/netherite/still                yes
MOLTEN_NETHERITE_FLOWING_RL      block/fluid/netherite/flowing              yes
MOLTEN_NETHERITE_RL              block/fluid/netherite/flowing              yes
MOLTEN_STEEL_STILL_RL            block/fluid/steel/still                    yes
MOLTEN_STEEL_FLOWING_RL          block/fluid/steel/flowing                  yes
MOLTEN_STEEL_RL                  block/fluid/steel/flowing                  yes
MOLTEN_ZINC_STILL_RL             block/fluid/zinc/still                     yes
MOLTEN_ZINC_FLOWING_RL           block/fluid/zinc/flowing                   yes
MOLTEN_ZINC_RL                   block/fluid/zinc/flowing                   yes
MOLTEN_CALORITE_STILL_RL         block/fluid/calorite/still                 yes
MOLTEN_CALORITE_FLOWING_RL       block/fluid/calorite/flowing               yes
MOLTEN_CALORITE_RL               block/fluid/calorite/flowing               yes
MOLTEN_DESH_STILL_RL             block/fluid/desh/still                     yes
MOLTEN_DESH_FLOWING_RL           block/fluid/desh/flowing                   yes
MOLTEN_DESH_RL                   block/fluid/desh/flowing                   yes
total: 45
missing: 0
```

## Build (JDK 17.0.21, ./gradlew clean build --no-daemon), tail of output
```
> Task :addMixinsToJarJar
> Task :jarJar SKIPPED
> Task :reobfJarJar SKIPPED
> Task :assemble
> Task :processTestResources NO-SOURCE
> Task :testClasses UP-TO-DATE
> Task :test NO-SOURCE
> Task :check UP-TO-DATE
> Task :build

BUILD SUCCESSFUL in 5m 18s
12 actionable tasks: 12 executed
```

## Commit author check (git log origin/fix/leftovers-weaponry-1.20.1-forge..HEAD)
```
e684951363b666f31c5daf6bf1d5c37201bb6309
celsiusqc <63996164+zachsai@users.noreply.github.com>
Molten metals no longer show a missing texture next to glass

Fourteen molten metal fluids (aquite, brass, calorite, charoite, copper,
desh, diamond, diopside, horizonite, iron, netherite, pyrope, steel and
zinc) looked for an overlay texture that did not exist, so they showed the
purple and black missing texture when seen through glass. They now use
their own flowing texture, the same way molten gold already did.

```
No attribution trailers or AI mentions found in the commit.

## Notes
- The sandbox had no Java 17, so openjdk-17-jdk-headless was installed from the Ubuntu package mirror for this build.
- The texture check script was a throwaway and was not committed.
