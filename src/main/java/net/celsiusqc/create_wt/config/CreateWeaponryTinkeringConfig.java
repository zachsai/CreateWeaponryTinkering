package net.celsiusqc.create_wt.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class CreateWeaponryTinkeringConfig {
    public static final ModConfigSpec.BooleanValue enableTinyTools;
    public static final ModConfigSpec.BooleanValue enableGlaives;
    public static final ModConfigSpec.BooleanValue enableHammers;
    public static final ModConfigSpec.BooleanValue enableKatanas;
    public static final ModConfigSpec.BooleanValue enableMaces;
    public static final ModConfigSpec.BooleanValue enableVanillaRecipeOverwrite;

    public static final ModConfigSpec CONFIG;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        enableTinyTools = builder
                .comment("Should Tiny Tools be enabled?")
                .define("items.enableTinyTools", true);

        enableGlaives = builder
                .comment("Should Glaives be enabled?")
                .define("items.enableGlaives", true);

        enableHammers = builder
                .comment("Should Hammers be enabled?")
                .define("items.enableHammers", true);

        enableKatanas = builder
                .comment("Should Katanas be enabled?")
                .define("items.enableKatanas", true);

        enableMaces = builder
                .comment("Should Maces be enabled?")
                .define("items.enableMaces", true);

        enableVanillaRecipeOverwrite = builder
                .comment("Should the vanilla tool recipes (iron, golden, diamond and netherite swords, pickaxes, axes, shovels and hoes) be replaced by this mod's Molten Fluid and Heads crafting system?",
                        "true (default): vanilla tools are made from a Handle plus a Head, and progression starts with the Tiny Pickaxe.",
                        "false: brings back normal vanilla tool crafting. The usual crafting table recipes work again, and this mod's Handle plus Head recipes for vanilla tools are turned off.",
                        "The vanilla netherite smithing upgrade works with either setting.",
                        "This is a common config, so on a dedicated server set it in the server's config folder. Restart the game or server after changing it.")
                .define("items.enableVanillaRecipeOverwrite", true);

        CONFIG = builder.build();
    }
}
