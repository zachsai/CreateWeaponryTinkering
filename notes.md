# Tinted molten-metal fire, 1.20.1 Forge: results

- Base: `origin/fix/leftovers-weaponry-1.20.1-forge-overlay` @ `e684951363b666f31c5daf6bf1d5c37201bb6309` (PR #17, not merged)
- Head: `feat/tinted-fire-weaponry-1.20.1-forge` @ `c3303933e3cc364ee4d3cff89917293db60fff0c`
- Version: `mod_version=1.0.12` (unchanged, same as PR #17)
- Jar: `create_wt-forge-1.20.1-1.0.12.jar` (name exactly as Gradle produced it), sha256 in SHA256SUMS
- Build: Java 17 (`/usr/lib/jvm/java-17-openjdk-amd64`, 17.0.21.1), Forge 1.20.1-47.2.0, parchment 2023.06.26-1.20.1

## What changed and why

When the player burns while standing or swimming in one of this mod's molten metals, the first-person
fire on screen takes that metal's colour instead of vanilla orange. Port of the 1.21.1 NeoForge version
(PR #5, 86657d8a + a10437c5), rebuilt on 1.20.1 Forge APIs. One commit:

| File | What |
|---|---|
| `client/MoltenFireOverlay.java` | `@Mod.EventBusSubscriber(bus=FORGE, value=Dist.CLIENT)`. Listens to Forge `RenderBlockScreenEffectEvent` (`OverlayType.FIRE`). Finds the mod's molten fluid at the eyes, feet or anywhere in the player's bounding box, cancels the vanilla fire and redraws it with the molten_fire shader. Also a client `PlayerTickEvent` to keep the "last molten metal" memory current (exit flash fix). |
| `client/MoltenFireShader.java` | `@Mod.EventBusSubscriber(bus=MOD, value=Dist.CLIENT)`. Registers `create_wt:molten_fire` via Forge `RegisterShadersEvent`, format `POSITION_COLOR_TEX`. Any exception while loading is caught and logged; the shader stays null and the vanilla fire is drawn. |
| `assets/create_wt/shaders/core/molten_fire.{json,vsh,fsh}` | Shader: discards texels with alpha < 0.01, recolours by flame brightness. |

Render path mirrors vanilla 1.20.1 `ScreenEffectRenderer#renderFire` exactly (checked against the
mapped game jar bytecode, see below): `Tesselator.getInstance().getBuilder()`, `depthFunc(519)`,
`depthMask(false)`, `enableBlend()`, `ModelBakery.FIRE_1` sprite, same uv lerp by `uvShrinkRatio()`,
two quads with `translate(±0.24, -0.3, 0)` and `Axis.YP.rotationDegrees(±10)`, vertices at ±0.5 / z -0.5,
alpha 0.9, `POSITION_COLOR_TEX`, `BufferUploader.drawWithShader(builder.end())`, then
`disableBlend`, `depthMask(true)`, `depthFunc(515)`. Only differences: our shader, and the vertex
colour is the metal colour instead of white. Blend func comes from the shader json `blend` block,
same as vanilla `position_color_tex.json`.

Colour: tint colour from `IClientFluidTypeExtensions.of(type).getTintColor()` (set by this branch's
`BaseFluidType#initializeClient`); every molten metal here uses plain white tint (0xFFFFFFFF), so the
fluid's fog colour (`BaseFluidType#getFogColor()`) is used, mixed 25% toward white.

Coverage is automatic: any fluid type that is a `BaseFluidType` registered under namespace
`create_wt` is matched. No per-metal list in the code.

### Exit flash fix (1.21.1 bug 2)

Client side, per player (`WeakHashMap<Player, BaseFluidType>`, weak keys so old player objects
drop out). While in a molten metal, that metal is remembered. After leaving it, the remembered metal is
still used while `player.isOnFire()`; it is forgotten as soon as the player stops burning, is in
vanilla lava (`isInLava()`), is in water (`isInWater()`), or touches a fire/lava block (same check
vanilla uses to ignite entities: `getBlockStatesIfLoaded(box.deflate(1e-6))` matching
`BlockTags.FIRE` or `Blocks.LAVA`). Updated every client tick (`PlayerTickEvent`, END, client
level only) and again in the render event. If the player never touched a molten metal, the map is
empty and the event returns without cancelling, so vanilla fire and lava stay exactly vanilla.

### Solid box bug (1.21.1 bug 1): how it is ruled out

The box came from drawing with the text/font intensity shader, which ignores texture alpha. Vanilla
`fire_1.png` (16x512, from the 1.20.1 client-extra jar) has 3469 of 8192 pixels at alpha 0, and 772
of those have red = 255, so any shader that ignores alpha paints them as a solid tinted rectangle.
This port does not use the font/text shader nor `position_color`. `molten_fire.fsh` samples the
sprite and `discard`s when `tex.a < 0.01`, and writes `alpha = tex.a * vertexAlpha`, so every
transparent pixel of the sprite is dropped and only the flame shape is drawn (same cut-out idea as
vanilla `position_color_tex.fsh`, which discards below 0.1 after multiplying).
Not visually confirmed in game (see client section).

## Molten fluid colour table (all 15 fluid types registered on this branch)

| Fluid type id | Fog colour (source) | Overlay colour (25% toward white) | RGB float |
|---|---|---|---|
| create_wt:molten_gold_fluid | #eac528 | #efd45e | 0.938, 0.829, 0.368 |
| create_wt:molten_iron_fluid | #832c04 | #a26143 | 0.635, 0.379, 0.262 |
| create_wt:molten_aquite_fluid | #84c0cd | #a3d0da | 0.638, 0.815, 0.853 |
| create_wt:molten_charoite_fluid | #cabccf | #d7cddb | 0.844, 0.803, 0.859 |
| create_wt:molten_diopside_fluid | #80d380 | #a0dea0 | 0.626, 0.871, 0.626 |
| create_wt:molten_pyrope_fluid | #daafbc | #e3c3cd | 0.891, 0.765, 0.803 |
| create_wt:molten_horizonite_fluid | #d5be80 | #e0cea0 | 0.876, 0.809, 0.626 |
| create_wt:molten_brass_fluid | #c6b29a | #d4c5b3 | 0.832, 0.774, 0.703 |
| create_wt:molten_copper_fluid | #e4af9d | #ebc3b6 | 0.921, 0.765, 0.712 |
| create_wt:molten_diamond_fluid | #a2e0db | #b9e8e4 | 0.726, 0.909, 0.894 |
| create_wt:molten_netherite_fluid | #a6a5a6 | #bcbcbc | 0.738, 0.735, 0.738 |
| create_wt:molten_steel_fluid | #b4b5b7 | #c7c8c9 | 0.779, 0.782, 0.788 |
| create_wt:molten_zinc_fluid | #b4b6ae | #c7c8c2 | 0.779, 0.785, 0.762 |
| create_wt:molten_calorite_fluid | #c8989b | #d6b2b4 | 0.838, 0.697, 0.706 |
| create_wt:molten_desh_fluid | #d9bd9d | #e2ceb6 | 0.888, 0.806, 0.712 |

(`grep -c "FLUID_TYPES.register"` = 16: 15 fluid types + the `FLUID_TYPES.register(eventBus)` call.)

## Checks

### 1. Clean build (Java 17)

```
$ JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./gradlew --no-daemon clean build
BUILD SUCCESSFUL in 15s
$ ls build/libs
create_wt-forge-1.20.1-1.0.12.jar
$ sha256sum build/libs/create_wt-forge-1.20.1-1.0.12.jar
f2844153e5494f16feeac8af75e864616a1a0bf5fc9b33d07906e0d2ad95ea6b  build/libs/create_wt-forge-1.20.1-1.0.12.jar
```
mods.toml in jar: `modId="create_wt"`, `version="1.0.12"`. Built from a tree identical to the
pushed head commit (`git diff HEAD` empty at build time).

### 2. Jar contents

```
$ unzip -l create_wt-forge-1.20.1-1.0.12.jar | grep -E "client/|shaders/"
        0  1970-01-11 22:58   assets/create_wt/shaders/
        0  1970-01-11 22:58   assets/create_wt/shaders/core/
      680  2026-12-15 20:03   assets/create_wt/shaders/core/molten_fire.fsh
      771  2026-12-15 20:03   assets/create_wt/shaders/core/molten_fire.json
      281  2026-12-15 20:03   assets/create_wt/shaders/core/molten_fire.vsh
        0  1970-01-11 22:58   net/celsiusqc/create_wt/client/
    12589  2026-12-15 20:03   net/celsiusqc/create_wt/client/MoltenFireOverlay.class
     3237  2026-12-15 20:03   net/celsiusqc/create_wt/client/MoltenFireShader.class
```

### 3. Shader validity vs vanilla 1.20.1

Reference: `assets/minecraft/shaders/core/position_color_tex.json` and `position_tex_color.json`
from `~/.gradle/caches/forge_gradle/minecraft_repo/versions/1.20.1/client-extra.jar`.

- `molten_fire.json` parses (`python3 json.load` OK). Same keys as vanilla 1.20.1: `blend`
  (add, srcalpha, 1-srcalpha, identical to vanilla), `vertex`/`fragment` (`create_wt:molten_fire`),
  `attributes` `["Position","Color","UV0"]` (identical to vanilla `position_color_tex.json`,
  matching `DefaultVertexFormat.POSITION_COLOR_TEX`), `samplers` `[Sampler0]`, `uniforms`
  `ModelViewMat`, `ProjMat`, `ColorModulator` with exactly vanilla's types/counts/values.
  No uniform or attribute that vanilla 1.20.1 core shaders do not also use.
  Note: the 1.21.1 json had no `blend`/`attributes`; 1.20.1 vanilla shaders carry both, so they were added.
- `molten_fire.vsh`: `#version 150`, `in` Position/Color/UV0, uniforms ModelViewMat/ProjMat,
  outputs vertexColor/texCoord0 (same as vanilla position_color_tex.vsh).
- `molten_fire.fsh`: `#version 150`, Sampler0, ColorModulator, inputs match vsh outputs.
- `glslangValidator -S vert molten_fire.vsh` exit 0; `glslangValidator -S frag molten_fire.fsh` exit 0
  (glslang-tools 15.1.0, no output = no errors).

Vanilla renderFire verified with `javap -c -p` on the mapped Forge jar
(`ScreenEffectRenderer.renderFire`): Tesselator.getBuilder, setShader, depthFunc(519),
depthMask(false), enableBlend, FIRE_1.sprite, atlasLocation, getU0/U1/V0/V1, uvShrinkRatio, 4x Mth.lerp,
translate(±0.24, -0.3, 0), Axis.YP.rotationDegrees(±10), begin(QUADS, POSITION_COLOR_TEX),
vertex(Matrix4f,F,F,F).color(1,1,1,0.9).uv(..).endVertex() with uv pairs (f8,f10) (f7,f10) (f7,f9) (f8,f9),
BufferBuilder.end, drawWithShader, then disableBlend, depthMask(true), depthFunc(515). No defaultBlendFunc
call, so none here either. `ScreenEffectRenderer.renderScreenEffect` only calls
`ForgeHooksClient.renderFireOverlay` when `LocalPlayer.isOnFire()`.

### 4. Dedicated server (runServer)

`./gradlew --no-daemon runServer --args=--nogui` with `-Xlog:class+load` for the game JVM.

```
[20:04:25] [main/INFO] [cp.mo.mo.LaunchServiceHandler/MODLAUNCHER]: Launching target 'forgeserveruserdev' with arguments [--gameDir, ., --nogui]
[20:04:30] [main/DEBUG] [ne.mi.fm.ja.FMLModContainer/LOADING]: Creating FMLModContainer instance for net.celsiusqc.create_wt.CreateWeaponryTinkering
[20:05:05] [Server thread/INFO] [minecraft/DedicatedServer]: Done (21.524s)! For help, type "help"
[20:08:37] [Server thread/INFO] [minecraft/MinecraftServer]: Saving chunks for level 'ServerLevel[world]'/minecraft:overworld
```
Stop: typing `stop` on stdin is not forwarded by Gradle's runServer, so the server JVM (a PID I
started) was sent SIGTERM; Minecraft's shutdown hook saved all levels (lines above). Gradle then
reports exit 1 because the game JVM exited on a signal; this is expected for that stop method, not a
mod error.

Class-load proof (game JVM log, 31711 classes loaded):
```
$ grep -c "create_wt\.client" classload_<server pid>.log
0
$ grep -c "net.minecraft.client.renderer.ShaderInstance\|RenderBlockScreenEffectEvent" classload_<server pid>.log
0
```
Only common create_wt classes loaded (main class, config, crafting, creative tabs, fluids, items, tiers,
tooltips). No create_wt ERROR lines in the server log. The only stack trace is vanilla's first-run
"server.properties not found" notice.

Network: during the server run the cloud proxy refused runtime update checks from other dev mods to
gh.tamaized.com, mrcrayfish.com, adastra.terrarium.earth (HTTP 403). These are in-game update checks,
not Maven/build downloads; build and run were not affected.

### 5. Dev client (runClient) under Xvfb + Mesa llvmpipe

`LIBGL_ALWAYS_SOFTWARE=1 GALLIUM_DRIVER=llvmpipe xvfb-run -a -s "-screen 0 1280x720x24" ./gradlew --no-daemon runClient`
(started 20:08:56, title screen by ~20:09:35, stopped 20:15 by SIGTERM to the client JVM I started; Gradle
then says BUILD FAILED / exit 1 only because the JVM was killed).

```
[20:09:05] [pool-2-thread-1/INFO] [EARLYDISPLAY/]: GL info: llvmpipe (LLVM 20.1.2, 256 bits) GL version 4.5 (Core Profile) Mesa 25.2.8-0ubuntu0.24.04.5, Mesa
[15Dec2026 20:09:15.209] [modloading-worker-0/DEBUG] [net.minecraftforge.fml.javafmlmod.AutomaticEventSubscriber/LOADING]: Auto-subscribing net.celsiusqc.create_wt.client.MoltenFireShader to MOD
[15Dec2026 20:09:15.215] [modloading-worker-0/DEBUG] [net.minecraftforge.fml.javafmlmod.AutomaticEventSubscriber/LOADING]: Auto-subscribing net.celsiusqc.create_wt.client.MoltenFireOverlay to FORGE
```
(The server's debug log has 0 "Auto-subscribing net.celsiusqc.create_wt.client" lines.)

Shader load proof: `ShaderInstance` logs a WARN for every sampler or uniform it cannot find in a linked
program, and our own code logs "Could not load the molten fire shader" if loading throws. In the client log:
```
$ grep -E "ShaderInstance/\]" latest.log | sed 's/.*Shader \([^ ]*\) .*/\1/' | sort | uniq -c
      6 moonlight:text_alpha_color
      1 rendertype_entity_translucent_emissive
$ grep -ciE "molten_fire|Could not load the molten fire shader" latest.log
0
```
So create_wt:molten_fire compiled and linked with all its declared samplers/uniforms (the two listed are
another mod and vanilla, pre-existing). No create_wt shader errors, no exceptions from create_wt.

ERROR lines in the client log: Yggdrasil key fetch (offline dev account), SoundSystem (no audio device in
sandbox), and 70 JEI "Could not find a matching ingredient to remove: ... create_wt:<aquite/charoite/
diopside/horizonite/pyrope ...>" lines. Those are the existing JEI hide-list for Blue Skies metals
(Blue Skies is not in the dev run) and come from code this change does not touch.

#### In-world check (done, screenshots in `screenshots/`, cropped to the game window)

New survival world with cheats, `/effect give @s minecraft:fire_resistance 9999 0 true`, then:
- `/setblock ~ ~ ~ create_wt:molten_gold_block` (feet in molten gold): `gold_in.png` shows the fire
  overlay in pale gold, same two flame shapes and position as vanilla, world visible between flames
  (no solid box).
- `/tp @s ~3 ~ ~` out of the metal while still burning: `gold_exit_b.png` (~1.5 s after) and
  `gold_exit_c.png` (~5.5 s after) still show the gold fire, no orange flash.
- `/setblock ~ ~ ~ minecraft:lava`: `lava_in.png` shows normal orange vanilla fire, identical shape and
  position (touching lava cleared the remembered metal).
- `/setblock ~ ~ ~ create_wt:molten_diamond_block`: `diamond_in.png` shows light cyan flames.
- `title_menu.png`: title screen, Forge 47.2.0, 19 mods loaded.

Limits of this check: software renderer, one short session, only gold/diamond/lava tried; water and
vanilla fire-block clearing paths and the shader-failure fallback were not exercised in game (they are
covered by code reading only). Final look on real hardware is still for Zach to confirm.

## Not done / notes

- No PR opened, no comments, nothing uploaded. Only the two branches above were pushed.
- Version not bumped (1.0.12, same as PR #17).
- The fire's colour logic is the 1.21.1 one (fog colour, 25% toward white); on this branch every metal
  uses white tint so the fog colour column above is what decides the colour.
- Shader json gained `blend` and `attributes` blocks vs the 1.21.1 file, because 1.20.1 core shaders
  carry them (copied from vanilla position_color_tex.json). Vertex format is POSITION_COLOR_TEX (vanilla
  1.20.1's fire format) instead of 1.21.1's POSITION_TEX_COLOR.
- Exit-memory choice: "enters water" uses `isInWater()` (not rain), so rain does not switch the colour
  back to orange mid-burn.
