package net.celsiusqc.create_wt;

import net.celsiusqc.create_wt.config.CreateWeaponryTinkeringConfig;
import net.celsiusqc.create_wt.crafting.ModConditions;
import net.celsiusqc.create_wt.creative_tabs.ModCreativeModTab;
import net.celsiusqc.create_wt.creative_tabs.WeaponsCreativeModTab;
import net.celsiusqc.create_wt.fluid.ModFluidTypes;
import net.celsiusqc.create_wt.fluid.ModFluids;
import net.celsiusqc.create_wt.items.Buckets;
import net.celsiusqc.create_wt.items.Heads;
import net.celsiusqc.create_wt.items.Misc;
import net.celsiusqc.create_wt.items.MoltenModBlocks;
import net.celsiusqc.create_wt.items.Patterns;
import net.celsiusqc.create_wt.items.TinyTools;
import net.celsiusqc.create_wt.items.custom.Glaives;
import net.celsiusqc.create_wt.items.custom.Hammers;
import net.celsiusqc.create_wt.items.custom.Katanas;
import net.celsiusqc.create_wt.items.custom.Maces;
import net.celsiusqc.create_wt.loot.ModLootModifiers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(CreateWeaponryTinkering.MOD_ID)
public class CreateWeaponryTinkering {
    public static final String MOD_ID = "create_wt";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public CreateWeaponryTinkering(IEventBus modEventBus, ModContainer modContainer) {
        // Same file as 1.20.1: config/create_wt-common.toml
        modContainer.registerConfig(ModConfig.Type.COMMON, CreateWeaponryTinkeringConfig.CONFIG);

        ModCreativeModTab.register(modEventBus);
        WeaponsCreativeModTab.register(modEventBus);
        MoltenModBlocks.register(modEventBus);
        ModFluids.register(modEventBus);
        ModFluidTypes.register(modEventBus);
        Misc.register(modEventBus);
        Buckets.register(modEventBus);
        Heads.register(modEventBus);
        Patterns.register(modEventBus);
        TinyTools.register(modEventBus);
        Glaives.register(modEventBus);
        Hammers.register(modEventBus);
        Katanas.register(modEventBus);
        Maces.register(modEventBus);
        ModConditions.register(modEventBus);
        ModLootModifiers.register(modEventBus);
    }
}
