package net.celsiusqc.create_weaponry.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class CreateWeaponryConfig {
    public static final ForgeConfigSpec.BooleanValue enableVanillaRecipeOverwrite;

    public static final ForgeConfigSpec CONFIG;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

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
