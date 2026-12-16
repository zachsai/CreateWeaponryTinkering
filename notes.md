# Release build: Weaponry 1.19.2 Forge 1.0.7

## Source
- Branch: `1.19.2-forge`
- Built commit: `196ec67c3084c04e474c9852a39c62b25513edfc` (matches expected 196ec67c3084c04e474c9852a39c62b25513edfc)
- Tree: `9baf85b547fea333020c10f5831559c55fe7c10f`
- `mod_version=1.0.7`
- Source not modified; working tree clean after build.

## Diff vs tested branch
`git diff --stat origin/feat/tinted-fire-weaponry-1.19.2-forge HEAD` → empty (identical tree).

## Build
- Command: `./gradlew clean build --no-daemon`
- JDK: OpenJDK 17.0.21 (JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64)
- Result: BUILD SUCCESSFUL in 7m 58s
- Note: the build environment refused connections to `modmaven.dev:443` (20 attempts). Gradle still resolved all dependencies from other repositories and the build succeeded, so the build was not stopped. Recorded here for transparency.

Last lines of Gradle output:
```
> Task :processTestResources NO-SOURCE
> Task :testClasses UP-TO-DATE
> Task :test NO-SOURCE
> Task :check UP-TO-DATE
> Task :build

Deprecated Gradle features were used in this build, making it incompatible with Gradle 8.0.

You can use '--warning-mode all' to show the individual deprecation warnings and determine if they come from your own scripts or plugins.

See https://docs.gradle.org/7.5.1/userguide/command_line_interface.html#sec:command_line_warnings

BUILD SUCCESSFUL in 7m 58s
12 actionable tasks: 12 executed
```

## Jar
`build/libs` contents:
```
total 732
-rw-r--r-- 1 root root 747586 Dec 16 04:51 create_weaponry-1.0.7-1.19.2.jar
```
- Name: `create_weaponry-1.0.7-1.19.2.jar` (not renamed; only jar produced, no -sources/-javadoc)
- Size: 747586 bytes
- sha256: `9745522a956fd547fb5db9f5dcd56bdf0a2a55ab5a2c477c2b53e0267091b57b`

## Content checks
```
     3315  2026-12-16 04:51   net/celsiusqc/create_weaponry/client/MoltenFireShader.class
    12872  2026-12-16 04:51   net/celsiusqc/create_weaponry/client/MoltenFireOverlay.class
      783  2026-12-16 04:51   assets/create_weaponry/shaders/core/molten_fire.json
      680  2026-12-16 04:51   assets/create_weaponry/shaders/core/molten_fire.fsh
      281  2026-12-16 04:51   assets/create_weaponry/shaders/core/molten_fire.vsh
```
- MoltenFireOverlay.class: present
- MoltenFireShader.class: present
- shaders/core/molten_fire.json, .vsh, .fsh: present

`META-INF/mods.toml`:
```
license="All Rights Reserved"
version="1.0.7" #mandatory
```
- version 1.0.7: OK
- license All Rights Reserved: OK
