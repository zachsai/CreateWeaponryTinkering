# Release build: Weaponry 1.20.1 Forge 1.0.12

## Source
- Branch: origin/1.20.1-forge
- Built commit: 7233798766ae6c0bb51bafcbb75f4bba91533eb3 (matches expected 7233798766ae6c0bb51bafcbb75f4bba91533eb3)
- Tree: 46192d77a1fd77c748b7ebdf09537dfb2449d221
- mod_version=1.0.12
- Working tree clean after build (git status --porcelain empty): yes

## Diff against tested branch
- origin/feat/tinted-fire-weaponry-1.20.1-forge tree: 46192d77a1fd77c748b7ebdf09537dfb2449d221
- `git diff --stat origin/feat/tinted-fire-weaponry-1.20.1-forge HEAD`: empty (identical tree)

## Build
- Command: `JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./gradlew clean build --no-daemon`
- JDK: OpenJDK 17.0.21.1 (Ubuntu package openjdk-17-jdk-headless, installed for this build; Gradle 8.1.1 wrapper)
- Note: a first attempt was stopped by an environment time limit during the one-time Forge decompile setup (no build error). The same command was re-run from the same clone and completed. No hosts were blocked.
- Result: BUILD SUCCESSFUL, 0 warnings in log

```
> Task :compileJava
> Task :processResources
> Task :classes
> Task :jar
> Task :reobfJar
> Task :jarJar SKIPPED
> Task :reobfJarJar SKIPPED
> Task :assemble
> Task :build
BUILD SUCCESSFUL in 3m 14s
12 actionable tasks: 12 executed
```

## Output
`ls -l build/libs` (only one jar produced; no -sources/-javadoc jars):
```
total 772
-rw-r--r-- 1 789459 Dec 16 04:59 create_wt-forge-1.20.1-1.0.12.jar
```
- Jar: create_wt-forge-1.20.1-1.0.12.jar (not renamed)
- Size: 789459 bytes
- sha256: 8cb920ea7eee65e8eb1bed7eb761c14ade78ac944c1e39bc2443c0b4c47e1797

## Content checks
```
680 assets/create_wt/shaders/core/molten_fire.fsh
771 assets/create_wt/shaders/core/molten_fire.json
281 assets/create_wt/shaders/core/molten_fire.vsh
12589 net/celsiusqc/create_wt/client/MoltenFireOverlay.class
3237 net/celsiusqc/create_wt/client/MoltenFireShader.class
total files: 1392
```
- MoltenFireOverlay.class: present
- MoltenFireShader.class: present
- assets/create_wt/shaders/core/molten_fire.json / .vsh / .fsh: present

META-INF/mods.toml (excerpt):
```
license="All Rights Reserved"
modId="create_wt" #mandatory
version="1.0.12" #mandatory
modId="create"
mandatory=false
versionRange="[0.5.1.d,)"
modId="ad_astra"
mandatory=false
versionRange="[1.15.18,)"
modId="blue_skies"
mandatory=false
versionRange="[1.3.31,)"
modId="cp_tweaks"
mandatory=false
versionRange="[1.0.20,)"
```
- version="1.0.12": confirmed
- license="All Rights Reserved": confirmed
- Observation: all optional deps (create, ad_astra, blue_skies, cp_tweaks) are mandatory=false on this branch.
