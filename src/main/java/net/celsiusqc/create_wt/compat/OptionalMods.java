package net.celsiusqc.create_wt.compat;

import net.celsiusqc.create_wt.CreateWeaponryTinkering;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;

/**
 * Helpers for content that only makes sense when an optional mod is installed.
 * The items stay registered (so existing worlds keep them); they are only hidden from
 * the creative tabs and JEI, and their recipes are guarded by forge:mod_loaded conditions.
 */
public final class OptionalMods {
    public static final String BLUE_SKIES = "blue_skies";

    private static final String[] BLUE_SKIES_METALS = {"aquite", "charoite", "diopside", "pyrope", "horizonite"};

    private OptionalMods() {
    }

    public static boolean isBlueSkiesLoaded() {
        return ModList.get().isLoaded(BLUE_SKIES);
    }

    /** True for this mod's heads, weapons, molten fluids and buckets made from Blue Skies metals. */
    public static boolean isBlueSkiesOnly(ResourceLocation id) {
        if (id == null || !CreateWeaponryTinkering.MOD_ID.equals(id.getNamespace())) {
            return false;
        }
        for (String metal : BLUE_SKIES_METALS) {
            if (id.getPath().contains(metal)) {
                return true;
            }
        }
        return false;
    }
}
