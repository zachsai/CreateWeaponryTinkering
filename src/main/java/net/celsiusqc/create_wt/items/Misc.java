package net.celsiusqc.create_wt.items;

import net.celsiusqc.create_wt.CreateWeaponryTinkering;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class Misc {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateWeaponryTinkering.MOD_ID);

    public static final DeferredItem<Item> HANDLE = ITEMS.register("handle", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> DIAMOND_NUGGET = ITEMS.register("diamond_nugget", () -> new Item(new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
