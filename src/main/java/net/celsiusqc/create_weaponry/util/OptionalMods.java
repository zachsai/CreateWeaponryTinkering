package net.celsiusqc.create_weaponry.util;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.fml.ModList;

/**
 * Helpers for content that only makes sense when an optional mod is installed.
 * The items stay registered (so existing worlds keep them); they are only left out of
 * the creative tab (which also keeps them out of JEI), and their recipes are guarded by
 * forge:mod_loaded conditions.
 */
public final class OptionalMods {
    public static final String BLUE_SKIES = "blue_skies";

    private OptionalMods() {
    }

    public static boolean isBlueSkiesLoaded() {
        return ModList.get().isLoaded(BLUE_SKIES);
    }

    /** The given tab when Blue Skies is installed, otherwise no tab (hidden). */
    public static CreativeModeTab blueSkiesTab(CreativeModeTab tab) {
        return isBlueSkiesLoaded() ? tab : null;
    }
}
