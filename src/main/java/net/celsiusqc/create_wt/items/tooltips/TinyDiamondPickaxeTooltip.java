package net.celsiusqc.create_wt.items.tooltips;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class TinyDiamondPickaxeTooltip extends PickaxeItem {
    public TinyDiamondPickaxeTooltip(Tier toolMaterial, Properties properties) {
        // 1.20.1: PickaxeItem(tier, 1, -2.8f, properties)
        super(toolMaterial, properties.attributes(PickaxeItem.createAttributes(toolMaterial, 1, -2.8f)));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable(getDescriptionId() + ".tooltip").withStyle(ChatFormatting.DARK_AQUA));
    }
}
