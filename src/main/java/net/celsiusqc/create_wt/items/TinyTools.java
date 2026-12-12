package net.celsiusqc.create_wt.items;

import net.celsiusqc.create_wt.CreateWeaponryTinkering;
import net.celsiusqc.create_wt.items.tiers.ToolTiers;
import net.celsiusqc.create_wt.items.tooltips.TinyDiamondPickaxeTooltip;
import net.celsiusqc.create_wt.items.tooltips.TinyIronPickaxeTooltip;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class TinyTools {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateWeaponryTinkering.MOD_ID);

    public static final DeferredItem<Item> TINY_IRON_PICKAXE = ITEMS.register("tiny_iron_pickaxe",
            () -> new TinyIronPickaxeTooltip(ToolTiers.TINY_IRON_PICKAXE, new Item.Properties()));
    public static final DeferredItem<Item> TINY_DIAMOND_PICKAXE = ITEMS.register("tiny_diamond_pickaxe",
            () -> new TinyDiamondPickaxeTooltip(ToolTiers.TINY_DIAMOND_PICKAXE, new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
