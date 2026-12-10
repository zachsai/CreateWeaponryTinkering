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
                .comment("Should Vanilla Tool (Axes, Swords, Iron Pickaxe, etc) recipes be overwritten to use the Molten Fluid system and Heads crafting system? If turned on, the only way to progress is with Tiny Pickaxe system.")
                .define("items.enableVanillaRecipeOverwrite", true);

        CONFIG = builder.build();
    }
}
