package net.celsiusqc.create_wt.crafting;

import com.mojang.logging.LogUtils;
import net.celsiusqc.create_wt.CreateWeaponryTinkering;
import net.celsiusqc.create_wt.config.CreateWeaponryTinkeringConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * When enableVanillaRecipeOverwrite is true, removes the vanilla crafting table recipes for iron, golden and
 * diamond tools after every data load, so they can only be made with a Handle plus a Head.
 *
 * The data/minecraft/recipe overrides alone are not enough: NeoForge ships its own copies of these recipe files,
 * and the data pack order on a server is not guaranteed, so that copy could win and the vanilla recipe would stay
 * craftable. Removing them by id here works whatever the pack order is.
 * Netherite is not touched: the vanilla smithing upgrade stays available with either setting.
 */
@EventBusSubscriber(modid = CreateWeaponryTinkering.MOD_ID)
public class VanillaToolRecipeFilter {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<ResourceLocation> VANILLA_TOOL_RECIPES = new HashSet<>();

    static {
        for (String material : new String[]{"iron", "golden", "diamond"}) {
            for (String tool : new String[]{"sword", "pickaxe", "axe", "shovel", "hoe"}) {
                VANILLA_TOOL_RECIPES.add(ResourceLocation.withDefaultNamespace(material + "_" + tool));
            }
        }
    }

    private static RecipeManager pendingRecipeManager;

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        // Remember the recipe manager of the data load that is starting; it is filtered once the load is done.
        pendingRecipeManager = event.getServerResources().getRecipeManager();
    }

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        // Fired on the server after a data load (world start or /reload) has finished, before recipes are sent to players.
        if (event.getUpdateCause() != TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD || pendingRecipeManager == null) {
            return;
        }
        RecipeManager recipeManager = pendingRecipeManager;
        pendingRecipeManager = null;
        if (!CreateWeaponryTinkeringConfig.enableVanillaRecipeOverwrite.get()) {
            return;
        }
        List<RecipeHolder<?>> kept = new ArrayList<>();
        int removed = 0;
        for (RecipeHolder<?> recipe : recipeManager.getRecipes()) {
            if (VANILLA_TOOL_RECIPES.contains(recipe.id())) {
                removed++;
            } else {
                kept.add(recipe);
            }
        }
        if (removed > 0) {
            recipeManager.replaceRecipes(kept);
            LOGGER.info("enableVanillaRecipeOverwrite is true: removed {} vanilla tool crafting recipes", removed);
        }
    }
}
