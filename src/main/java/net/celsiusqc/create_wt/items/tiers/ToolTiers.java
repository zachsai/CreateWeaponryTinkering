package net.celsiusqc.create_wt.items.tiers;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.SimpleTier;

/**
 * Same numbers as 1.20.1. The old "harvest level" (0-4) is mapped to the matching vanilla
 * "incorrect blocks" tag: 0 wood/gold, 1 stone, 2 iron, 3 diamond, 4 netherite.
 * Repair items moved from forge:* tags to the 1.21 common c:* tags.
 */
public class ToolTiers {

    public static final Tier COPPER = tier(2, 131, 5, 2, 13, "ingots/copper");
    public static final Tier AQUITE = tier(2, 270, 5, 2, 20, "ingots/aquite");
    public static final Tier ZINC = tier(2, 250, 7, 2, 14, "ingots/zinc");
    public static final Tier BRASS = tier(2, 450, 7, 3, 12, "ingots/brass");
    public static final Tier STEEL = tier(2, 1000, 6, 3, 14, "ingots/steel");
    public static final Tier PYROPE = tier(0, 200, 8, 1, 22, "gems/pyrope");
    public static final Tier HORIZONITE = tier(3, 250, 8, 2, 15, "gems/horizonite");
    public static final Tier CHAROITE = tier(3, 1561, 8, 3, 10, "gems/charoite");
    public static final Tier DIOPSIDE = tier(3, 1661, 7, 5, 12, "gems/diopside");
    public static final Tier DESH = tier(4, 2189, 10, 7, 15, "ingots/desh");
    public static final Tier CALORITE = tier(4, 2354, 10, 8, 15, "ingots/calorite");

    public static final Tier TINY_IRON_PICKAXE = tier(2, 27, 6, -1.5f, 0, "nuggets/iron");
    public static final Tier TINY_DIAMOND_PICKAXE = tier(3, 174, 8, -1.5f, 0, "nuggets/diamond");

    private static Tier tier(int level, int uses, float speed, float damage, int enchantability, String repairTag) {
        TagKey<net.minecraft.world.item.Item> repair = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", repairTag));
        return new SimpleTier(incorrectFor(level), uses, speed, damage, enchantability, () -> Ingredient.of(repair));
    }

    private static TagKey<Block> incorrectFor(int level) {
        return switch (level) {
            case 0 -> BlockTags.INCORRECT_FOR_WOODEN_TOOL;
            case 1 -> BlockTags.INCORRECT_FOR_STONE_TOOL;
            case 2 -> BlockTags.INCORRECT_FOR_IRON_TOOL;
            case 3 -> BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
            default -> BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
        };
    }
}
