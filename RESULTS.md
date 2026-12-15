# Player feedback fixes: results

All three fix branches are pushed. No pull requests were opened. Each folder has the jar Gradle built (canonical name), SHA256SUMS and notes.md with the full test output.

| Base branch (base sha) | Fix branch | Fix head sha | Jar | sha256 | Build | Test |
|---|---|---|---|---|---|---|
| 1.20.1-forge (b6e6a89) | fix/player-feedback-weaponry-1.20.1-forge | fc9df29d17de587accc4ecd23de069e25fe87874 | create_wt-forge-1.20.1-1.0.11.jar | 2bc8d72af9f9f1e4023e5a7869861028b9be14c3ccaa9066897b744f5f1c115b | PASS | PASS: dedicated server true/false + /reload, no optional mods (0 create_wt warnings), with Blue Skies (100/100 recipes load) |
| 1.21.1-neoforge (7ed6ea4) | fix/player-feedback-weaponry-1.21.1-neoforge | 31d7ebf2e6291ad2e326ab37af5300bd9f283622 | create_wt-neoforge-1.21.1-1.0.10.jar | 1c47b27ef02c88ae27f9a68622f13d06348429f0047871ccf71eb995d73666b3 | PASS | PASS: dedicated server true/false, with and without Create (0 create_wt warnings), filter proof |
| 1.19.2-forge (db25bb9) | fix/player-feedback-weaponry-1.19.2-forge | 711c8d0d55a0d9368ac8a8721e0c537d310683ae | create_weaponry-1.0.6-1.19.2.jar | aba39e12a704148e25747d1dcc5370ededfed91d450b0e57c8c9becef66a4a5b | PASS | PASS: dedicated server true/false + /reload, filter proof (0 create_weaponry warnings). "No optional mods" impossible, see notes |

Versions: 1.20.1 1.0.10 -> 1.0.11, 1.21.1 1.0.9 -> 1.0.10, 1.19.2 1.0.5 -> 1.0.6.

## What players get
1. **enableVanillaRecipeOverwrite now works on dedicated servers.** Real cause: Forge (and NeoForge) ship their own copies of the vanilla tool recipe files. On a dedicated server the data pack order is not guaranteed, so Forge's copy could beat the mod's override, and the vanilla recipe stayed craftable when the setting was true. Single player sorts the packs properly, which is why it worked there. Reproduced on the unfixed 1.20.1 base. The mod now removes those 15 recipes in code after every data load when the setting is true. 1.19.2 gets the setting for the first time. The config comment now says plainly that `false` brings back normal vanilla tool crafting.
2. **Wooden hammer recipe: 6 logs (any wood type) in the top two rows, 1 stick in the middle of the bottom row.** It no longer matches the sign recipe, and a script checked it against every vanilla recipe of each version: no clash. Same on all three branches.
3. **Blue Skies without Blue Skies:** no Blue Skies recipes load, the 25 "Unknown item blue_skies:..." errors are gone (they used `forge:conditions`, which Forge 1.20.1 ignores), and Blue Skies-metal items are hidden from the creative tab and JEI. Items stay registered, so worlds are safe.

## Decisions made without asking (smallest safe choice)
- **Netherite smithing**: vanilla's netherite recipe IDs are `minecraft:netherite_<tool>_smithing` on all three versions. The mod never overrides them, so the smithing upgrade already worked with the setting on **and** off (shown in every dump). I did not add `*_smithing` overrides with `"value": false`, because they would remove the smithing upgrade when the setting is true and change today's default. The mod's netherite handle+head route still loads only when true.
- **1.21.1** was only in scope for bugs 1 and 2. It had the same unguarded Blue Skies recipes, so I guarded those too (data only). JEI hiding on 1.21.1 was not done (creative tab was already hidden).
- **1.19.2**: CP Tweaks (mandatory) itself requires Blue Skies, Ad Astra, Create and Alex's Mobs, so Blue Skies can never be absent there. The Blue Skies guards were still added, so behaviour matches 1.20.1. The 1.19.2 wooden hammer has no enableHammers config, so there was nothing to keep.
- Steel/desh/calorite melting recipes use common forge tags (several mods supply them), so I left them unguarded.
- I did not change mods.toml dependency ordering. Tested on 1.20.1: it does not affect server pack order.

## For Zach to check in game
- Without Blue Skies (1.20.1): no aquite/charoite/diopside/pyrope/horizonite heads, weapons, buckets or molten fluids in the creative tab or JEI.
- With the setting false: vanilla iron/gold/diamond tools craft normally, and the handle+head recipes for them are gone from JEI.
- Wooden hammer: 6 logs + 1 stick.

## Environment notes
- Hosts refused by this sandbox's network: `modmaven.dev` and `moddinglegacy.com` (repos listed in build.gradle), plus the update checkers `gh.tamaized.com`, `mrcrayfish.com` and `adastra.terrarium.earth` at server start. None of them was needed, so all builds passed.
- Builds ran with OpenJDK 17.0.21 (Forge branches) and 21.0.13 (NeoForge).
