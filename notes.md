# Tinted molten fire, 1.19.2 Forge: results

- Base: origin/fix/leftovers-weaponry-1.19.2-forge @ 296328049569bfc6111b3e7153cae0b65a0a73bd ("Bump version to 1.0.7")
- Head: feat/tinted-fire-weaponry-1.19.2-forge @ affd958c9ef8d1be5df892490d1e207d34812f04
- Version: 1.0.7 (mod_version not changed; jar name is the same as PR #16's)
- Jar (exact Gradle output, not renamed): create_weaponry-1.0.7-1.19.2.jar
- sha256: 66dfef6597b4067f228573131a4d63037d1e3510ce7bc016570d28ae6d12c637
- Built with: OpenJDK 17.0.21.1 (build.gradle toolchain is Java 17), Gradle 7.5.1 wrapper, Forge 1.19.2-43.2.11, official 1.19.2 mappings

## What players see
- Burning while standing or swimming in one of this mod's molten metals: the first person fire on screen takes that metal's colour instead of orange.
- Climbing out while still burning: the fire keeps the metal's colour until the burning stops. No orange flash.
- Vanilla fire and vanilla lava look exactly as before.

## Commits
- affd958 The coloured fire no longer flashes orange for a moment after you climb out of a molten metal
- 79dada4 Burning in a molten metal now shows the on screen fire in that metal's colour instead of orange

## What changed and why
New files only (no existing file edited):
- src/main/java/net/celsiusqc/create_weaponry/client/MoltenFireOverlay.java
  - Forge event bus, client only (@Mod.EventBusSubscriber value = Dist.CLIENT, bus FORGE).
  - Listens to RenderBlockScreenEffectEvent, OverlayType.FIRE. Finds this mod's molten fluid at the eyes (getEyeInFluidType), feet, or any block in the player's bounding box. A fluid counts when its FluidType is a BaseFluidType and its registry id namespace is create_weaponry, so every molten fluid registered now or later is covered automatically.
  - If found and the shader loaded: cancels the vanilla fire and redraws the same two quads as vanilla 1.19.2 ScreenEffectRenderer#renderFire (checked against the mapped 1.19.2 bytecode with javap): ModelBakery.FIRE_1 sprite, sprite.atlas().location(), uvShrinkRatio lerp, translate(+/-0.24, -0.3, 0), Vector3f.YP.rotationDegrees(+/-10), quad corners +/-0.5 at z -0.5, uv order (u1,v1)(u0,v1)(u0,v0)(u1,v0), alpha 0.9, POSITION_COLOR_TEX, depthFunc 519, depthMask false, enableBlend, defaultBlendFunc, enableTexture, then disableBlend, depthMask true, depthFunc 515. Only the shader and the vertex colour differ.
  - Colour: the fluid's tint; all molten fluids here use a white tint, so the fluid's fog colour is used; mixed 25% toward white (same as 1.21.1).
- src/main/java/net/celsiusqc/create_weaponry/client/MoltenFireShader.java
  - Mod bus, client only. Registers create_weaponry:molten_fire with RegisterShadersEvent. Any exception while loading is caught and logged; the shader then stays null and the overlay leaves vanilla fire alone (no crash, no box).
- src/main/resources/assets/create_weaponry/shaders/core/molten_fire.json / .vsh / .fsh
  - Same layout as vanilla 1.19.2 position_color_tex. Fragment shader discards pixels where sprite alpha < 0.01 and recolours by flame brightness.

## Exit flash fix (bug 2 from 1.21.1)
Cause on 1.21.1: once out of the fluid, no molten fluid is found, but the player still burns for a moment, so vanilla orange fire was drawn.
Fix here: a client side map (player UUID -> last molten fluid). Each frame the overlay draws and each client tick:
- in a molten metal: use it and remember it;
- else, if the player is not on fire, is in water or bubbles, or the body box touches vanilla lava, a fire or soul fire block (BlockTags.FIRE) or water: forget it and use vanilla;
- else: keep drawing the remembered metal's colour.
The map is cleared on logout. A player who never touched a molten metal has no entry, so their fire is always vanilla.
Small choice, written down: if a player is in a molten metal and vanilla lava at the same time, the molten colour wins (same as 1.21.1); the memory is still cleared the moment they leave the molten metal while touching lava.

## Bug 1 (solid box) ruled out
- The 1.21.1 box came from the text intensity shader, which ignores texture alpha, so fire_1's transparent pixels (red 255, alpha 0) painted solid.
- Here the overlay only ever uses create_weaponry:molten_fire (RenderSystem.setShader(MoltenFireShader::get)); no font/text intensity and no position_color shader is referenced anywhere (see grep below).
- molten_fire.fsh discards any pixel with sprite alpha < 0.01 before writing colour, and output alpha is sprite alpha times vertex alpha, so transparent sprite pixels can never paint.
- If the shader is missing the overlay returns early and vanilla draws its own fire.

## Molten fluid colour table (all 15 fluid types registered on this branch)
| Fluid type id | Tint | Fluid colour (fog) | Fire colour on screen (25% toward white) |
|---|---|---|---|
| create_weaponry:molten_gold_fluid | 0xFFFFFFFF (white, so fluid colour used) | #eac528 | #efd35d |
| create_weaponry:molten_iron_fluid | 0xFFFFFFFF (white, so fluid colour used) | #832c04 | #a26042 |
| create_weaponry:molten_aquite_fluid | 0xFFFFFFFF (white, so fluid colour used) | #84c0cd | #a2cfd9 |
| create_weaponry:molten_charoite_fluid | 0xFFFFFFFF (white, so fluid colour used) | #cabccf | #d7ccdb |
| create_weaponry:molten_diopside_fluid | 0xFFFFFFFF (white, so fluid colour used) | #80d380 | #9fde9f |
| create_weaponry:molten_pyrope_fluid | 0xFFFFFFFF (white, so fluid colour used) | #daafbc | #e3c3cc |
| create_weaponry:molten_horizonite_fluid | 0xFFFFFFFF (white, so fluid colour used) | #d5be80 | #dfce9f |
| create_weaponry:molten_brass_fluid | 0xFFFFFFFF (white, so fluid colour used) | #c6b29a | #d4c5b3 |
| create_weaponry:molten_copper_fluid | 0xFFFFFFFF (white, so fluid colour used) | #e4af9d | #eac3b5 |
| create_weaponry:molten_diamond_fluid | 0xFFFFFFFF (white, so fluid colour used) | #a2e0db | #b9e7e3 |
| create_weaponry:molten_netherite_fluid | 0xFFFFFFFF (white, so fluid colour used) | #a6a5a6 | #bcbbbc |
| create_weaponry:molten_steel_fluid | 0xFFFFFFFF (white, so fluid colour used) | #b4b5b7 | #c6c7c9 |
| create_weaponry:molten_zinc_fluid | 0xFFFFFFFF (white, so fluid colour used) | #b4b6ae | #c6c8c2 |
| create_weaponry:molten_calorite_fluid | 0xFFFFFFFF (white, so fluid colour used) | #c8989b | #d5b1b3 |
| create_weaponry:molten_desh_fluid | 0xFFFFFFFF (white, so fluid colour used) | #d9bd9d | #e2cdb5 |

## Checks

### 1. Clean Gradle build (./gradlew --no-daemon clean build, Java 17)
```
Java: 17.0.21.1, JVM: 17.0.21.1+2-1-24.04.1-Ubuntu (Ubuntu), Arch: amd64
> Task :compileJava
> Task :jar
> Task :reobfJar
> Task :jarJar SKIPPED
> Task :reobfJarJar SKIPPED
BUILD SUCCESSFUL in 4m 34s
$ ls build/libs
create_weaponry-1.0.7-1.19.2.jar
$ sha256sum
66dfef6597b4067f228573131a4d63037d1e3510ce7bc016570d28ae6d12c637  create_weaponry-1.0.7-1.19.2.jar
```
Note: the build tries modmaven.dev (declared in build.gradle) and the cloud network refuses it (HTTP 403). Nothing needed from it; the build succeeds without it.

### 2. Jar contents (unzip -l, filtered)
```
        0  2026-12-15 20:17   net/celsiusqc/create_weaponry/client/
     3315  2026-12-15 20:17   net/celsiusqc/create_weaponry/client/MoltenFireShader.class
    12872  2026-12-15 20:17   net/celsiusqc/create_weaponry/client/MoltenFireOverlay.class
        0  2026-12-15 20:17   assets/create_weaponry/shaders/
        0  2026-12-15 20:17   assets/create_weaponry/shaders/core/
      783  2026-12-15 20:17   assets/create_weaponry/shaders/core/molten_fire.json
      680  2026-12-15 20:17   assets/create_weaponry/shaders/core/molten_fire.fsh
      281  2026-12-15 20:17   assets/create_weaponry/shaders/core/molten_fire.vsh
```

### 3. Shader files vs vanilla 1.19.2
```
molten_fire.json parses: ['blend', 'vertex', 'fragment', 'attributes', 'samplers', 'uniforms'] ['Position', 'Color', 'UV0'] ['Sampler0'] ['ModelViewMat', 'ProjMat', 'ColorModulator']
vanilla 1.19.2 position_color_tex.json: ['blend', 'vertex', 'fragment', 'attributes', 'samplers', 'uniforms'] ['Position', 'Color', 'UV0'] ['Sampler0'] ['ModelViewMat', 'ProjMat', 'ColorModulator']
molten_fire.vsh inputs/uniforms:
in vec3 Position;
in vec4 Color;
in vec2 UV0;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
out vec4 vertexColor;
out vec2 texCoord0;
molten_fire.fsh inputs/uniforms:
uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
in vec4 vertexColor;
in vec2 texCoord0;
out vec4 fragColor;
grep for other shaders in the overlay:
src/main/java/net/celsiusqc/create_weaponry/client/MoltenFireOverlay.java:15:import net.minecraft.client.renderer.texture.TextureAtlasSprite;
src/main/java/net/celsiusqc/create_weaponry/client/MoltenFireOverlay.java:161:            RenderSystem.setShader(MoltenFireShader::get);
src/main/java/net/celsiusqc/create_weaponry/client/MoltenFireOverlay.java:166:            RenderSystem.enableTexture();
src/main/java/net/celsiusqc/create_weaponry/client/MoltenFireOverlay.java:168:            TextureAtlasSprite sprite = ModelBakery.FIRE_1.sprite();
src/main/java/net/celsiusqc/create_weaponry/client/MoltenFireOverlay.java:169:            RenderSystem.setShaderTexture(0, sprite.atlas().location());
```
