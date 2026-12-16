package net.celsiusqc.create_wt.compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.celsiusqc.create_wt.CreateWeaponryTinkering;
import net.celsiusqc.create_wt.items.Buckets;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class JEIPlugin implements IModPlugin {

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(CreateWeaponryTinkering.MOD_ID, "enchantment");
    }

    @Override
    public void registerRecipes(IRecipeRegistration reg) {
        reg.addIngredientInfo(new ItemStack(Buckets.MOLTEN_GOLD_BUCKET.get()), VanillaTypes.ITEM_STACK, Component.translatable("info.celsiusqc.void_worm_gu"));
    }

    @Override
    public void onRuntimeAvailable(@NotNull IJeiRuntime jeiRuntime) {
        // Without Blue Skies, its heads, weapons, buckets and molten fluids cannot be made, so hide them from JEI.
        if (OptionalMods.isBlueSkiesLoaded()) {
            return;
        }
        List<ItemStack> items = new ArrayList<>();
        BuiltInRegistries.ITEM.entrySet().forEach(entry -> {
            if (OptionalMods.isBlueSkiesOnly(entry.getKey().location())) {
                items.add(new ItemStack(entry.getValue()));
            }
        });
        List<FluidStack> fluids = new ArrayList<>();
        BuiltInRegistries.FLUID.entrySet().forEach(entry -> {
            if (OptionalMods.isBlueSkiesOnly(entry.getKey().location())
                    && entry.getValue().isSource(entry.getValue().defaultFluidState())) {
                fluids.add(new FluidStack(entry.getValue(), FluidType.BUCKET_VOLUME));
            }
        });
        if (!items.isEmpty()) {
            jeiRuntime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, items);
        }
        if (!fluids.isEmpty()) {
            jeiRuntime.getIngredientManager().removeIngredientsAtRuntime(NeoForgeTypes.FLUID_STACK, fluids);
        }
    }
}
