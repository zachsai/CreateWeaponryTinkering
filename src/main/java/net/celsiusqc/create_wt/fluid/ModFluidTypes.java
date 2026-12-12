package net.celsiusqc.create_wt.fluid;

import net.celsiusqc.create_wt.CreateWeaponryTinkering;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FastColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundAction;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.joml.Vector3f;

public class ModFluidTypes {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, CreateWeaponryTinkering.MOD_ID);

    public static final DeferredHolder<FluidType, FluidType> MOLTEN_GOLD_TYPE = FLUID_TYPES.register("molten_gold_fluid",
            () -> new BaseFluidType(tex("gold", "still"), tex("gold", "flowing"), tex("gold", "flowing"),
                    0xFFFFFFFF, colorVecFromHex(0xeac528), props()));

    public static final DeferredHolder<FluidType, FluidType> MOLTEN_IRON_TYPE = FLUID_TYPES.register("molten_iron_fluid",
            () -> new BaseFluidType(tex("iron", "still"), tex("iron", "flowing"), tex("iron", "flowing"),
                    0xFFFFFFFF, colorVecFromHex(0x832c04), props()));

    public static final DeferredHolder<FluidType, FluidType> MOLTEN_AQUITE_TYPE = FLUID_TYPES.register("molten_aquite_fluid",
            () -> new BaseFluidType(tex("aquite", "still"), tex("aquite", "flowing"), tex("aquite", "flowing"),
                    0xFFFFFFFF, colorVecFromHex(0x84c0cd), props()));

    public static final DeferredHolder<FluidType, FluidType> MOLTEN_CHAROITE_TYPE = FLUID_TYPES.register("molten_charoite_fluid",
            () -> new BaseFluidType(tex("charoite", "still"), tex("charoite", "flowing"), tex("charoite", "flowing"),
                    0xFFFFFFFF, colorVecFromHex(0xcabccf), props()));

    public static final DeferredHolder<FluidType, FluidType> MOLTEN_DIOPSIDE_TYPE = FLUID_TYPES.register("molten_diopside_fluid",
            () -> new BaseFluidType(tex("diopside", "still"), tex("diopside", "flowing"), tex("diopside", "flowing"),
                    0xFFFFFFFF, colorVecFromHex(0x80d380), props()));

    public static final DeferredHolder<FluidType, FluidType> MOLTEN_PYROPE_TYPE = FLUID_TYPES.register("molten_pyrope_fluid",
            () -> new BaseFluidType(tex("pyrope", "still"), tex("pyrope", "flowing"), tex("pyrope", "flowing"),
                    0xFFFFFFFF, colorVecFromHex(0xdaafbc), props()));

    public static final DeferredHolder<FluidType, FluidType> MOLTEN_HORIZONITE_TYPE = FLUID_TYPES.register("molten_horizonite_fluid",
            () -> new BaseFluidType(tex("horizonite", "still"), tex("horizonite", "flowing"), tex("horizonite", "flowing"),
                    0xFFFFFFFF, colorVecFromHex(0xd5be80), props()));

    public static final DeferredHolder<FluidType, FluidType> MOLTEN_BRASS_TYPE = FLUID_TYPES.register("molten_brass_fluid",
            () -> new BaseFluidType(tex("brass", "still"), tex("brass", "flowing"), tex("brass", "flowing"),
                    0xFFFFFFFF, colorVecFromHex(0xc6b29a), props()));

    public static final DeferredHolder<FluidType, FluidType> MOLTEN_COPPER_TYPE = FLUID_TYPES.register("molten_copper_fluid",
            () -> new BaseFluidType(tex("copper", "still"), tex("copper", "flowing"), tex("copper", "flowing"),
                    0xFFFFFFFF, colorVecFromHex(0xe4af9d), props()));

    public static final DeferredHolder<FluidType, FluidType> MOLTEN_DIAMOND_TYPE = FLUID_TYPES.register("molten_diamond_fluid",
            () -> new BaseFluidType(tex("diamond", "still"), tex("diamond", "flowing"), tex("diamond", "flowing"),
                    0xFFFFFFFF, colorVecFromHex(0xa2e0db), props()));

    public static final DeferredHolder<FluidType, FluidType> MOLTEN_NETHERITE_TYPE = FLUID_TYPES.register("molten_netherite_fluid",
            () -> new BaseFluidType(tex("netherite", "still"), tex("netherite", "flowing"), tex("netherite", "flowing"),
                    0xFFFFFFFF, colorVecFromHex(0xa6a5a6), props()));

    public static final DeferredHolder<FluidType, FluidType> MOLTEN_STEEL_TYPE = FLUID_TYPES.register("molten_steel_fluid",
            () -> new BaseFluidType(tex("steel", "still"), tex("steel", "flowing"), tex("steel", "flowing"),
                    0xFFFFFFFF, colorVecFromHex(0xb4b5b7), props()));

    public static final DeferredHolder<FluidType, FluidType> MOLTEN_ZINC_TYPE = FLUID_TYPES.register("molten_zinc_fluid",
            () -> new BaseFluidType(tex("zinc", "still"), tex("zinc", "flowing"), tex("zinc", "flowing"),
                    0xFFFFFFFF, colorVecFromHex(0xb4b6ae), props()));

    public static final DeferredHolder<FluidType, FluidType> MOLTEN_CALORITE_TYPE = FLUID_TYPES.register("molten_calorite_fluid",
            () -> new BaseFluidType(tex("calorite", "still"), tex("calorite", "flowing"), tex("calorite", "flowing"),
                    0xFFFFFFFF, colorVecFromHex(0xc8989b), props()));

    public static final DeferredHolder<FluidType, FluidType> MOLTEN_DESH_TYPE = FLUID_TYPES.register("molten_desh_fluid",
            () -> new BaseFluidType(tex("desh", "still"), tex("desh", "flowing"), tex("desh", "flowing"),
                    0xFFFFFFFF, colorVecFromHex(0xd9bd9d), props()));

    private static ResourceLocation tex(String metal, String kind) {
        return ResourceLocation.fromNamespaceAndPath(CreateWeaponryTinkering.MOD_ID, "block/fluid/" + metal + "/" + kind);
    }

    private static FluidType.Properties props() {
        return FluidType.Properties.create()
                .lightLevel(15)
                .density(15)
                .viscosity(1)
                .canSwim(false)
                .canHydrate(false)
                .canConvertToSource(false)
                .canPushEntity(true)
                .temperature(9000)
                .supportsBoating(false)
                .canDrown(false)
                .sound(SoundAction.get("drink"), SoundEvents.HONEY_DRINK);
    }

    static Vector3f colorVecFromHex(int color) {
        return new Vector3f(FastColor.ARGB32.red(color) / 255f, FastColor.ARGB32.green(color) / 255f, FastColor.ARGB32.blue(color) / 255f);
    }

    public static void register(IEventBus eventBus) {
        FLUID_TYPES.register(eventBus);
    }
}
