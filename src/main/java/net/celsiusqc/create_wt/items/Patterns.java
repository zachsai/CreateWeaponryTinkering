package net.celsiusqc.create_wt.items;

import net.celsiusqc.create_wt.CreateWeaponryTinkering;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class Patterns {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateWeaponryTinkering.MOD_ID);

    public static final DeferredItem<Item> BLANK_PATTERN = ITEMS.register("blank_pattern", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> INGOT_PATTERN = ITEMS.register("ingot_pattern", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> GEM_PATTERN = ITEMS.register("gem_pattern", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PICKAXE_HEAD_PATTERN = ITEMS.register("pickaxe_head_pattern", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> AXE_HEAD_PATTERN = ITEMS.register("axe_head_pattern", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SWORD_HEAD_PATTERN = ITEMS.register("sword_head_pattern", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SHOVEL_HEAD_PATTERN = ITEMS.register("shovel_head_pattern", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> HOE_HEAD_PATTERN = ITEMS.register("hoe_head_pattern", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> MACE_HEAD_PATTERN = ITEMS.register("mace_head_pattern", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> KATANA_HEAD_PATTERN = ITEMS.register("katana_head_pattern", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> HAMMER_HEAD_PATTERN = ITEMS.register("hammer_head_pattern", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> GLAIVE_HEAD_PATTERN = ITEMS.register("glaive_head_pattern", () -> new Item(new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
