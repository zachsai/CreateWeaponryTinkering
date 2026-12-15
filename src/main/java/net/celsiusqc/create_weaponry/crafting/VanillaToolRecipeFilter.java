package net.celsiusqc.create_weaponry.crafting;

import net.celsiusqc.create_weaponry.CreateWeaponry;
import net.celsiusqc.create_weaponry.config.CreateWeaponryConfig;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * When enableVanillaRecipeOverwrite is true, removes the vanilla crafting table recipes for iron, golden and
 * diamond tools after every data load, so they can only be made with a Handle plus a Head.
 *
 * The data/minecraft/recipes overrides alone are not enough: Forge ships its own copies of these recipe files,
 * and on a dedicated server the data pack order is not guaranteed, so Forge's copy can win and the vanilla
 * recipe stays craftable. Removing them by id here works whatever the pack order is.
 * Netherite is not touched: the vanilla smithing upgrade stays available with either setting.
 */
@Mod.EventBusSubscriber(modid = CreateWeaponry.MOD_ID)
public class VanillaToolRecipeFilter {
    private static final Set<ResourceLocation> VANILLA_TOOL_RECIPES = new HashSet<>();

    static {
        for (String material : new String[]{"iron", "golden", "diamond"}) {
            for (String tool : new String[]{"sword", "pickaxe", "axe", "shovel", "hoe"}) {
                VANILLA_TOOL_RECIPES.add(new ResourceLocation("minecraft", material + "_" + tool));
            }
        }
    }

    private static final Logger LOGGER = LogUtils.getLogger();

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
        if (!CreateWeaponryConfig.enableVanillaRecipeOverwrite.get()) {
            return;
        }
        List<Recipe<?>> kept = new ArrayList<>();
        int removed = 0;
        for (Recipe<?> recipe : recipeManager.getRecipes()) {
            if (VANILLA_TOOL_RECIPES.contains(recipe.getId())) {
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
