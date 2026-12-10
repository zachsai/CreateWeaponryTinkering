package net.celsiusqc.create_wt.items.custom.weapon_types;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.ItemAbilities;

public class KatanaItem extends TieredItem {
    private final float attackDamage;

    public KatanaItem(Tier tier, int damage, float speedIn, float reachIn, Properties properties) {
        // The vanilla sword tool rules match 1.20.1: cobweb 15x (and drops string), sword-efficient blocks 1.5x,
        // 2 durability per block broken.
        super(tier, properties
                .component(DataComponents.TOOL, SwordItem.createToolProperties())
                .attributes(WeaponAttributes.build(damage + tier.getAttackDamageBonus(), speedIn, reachIn, null)));
        this.attackDamage = damage + tier.getAttackDamageBonus();
    }

    public float getDamage() {
        return this.attackDamage;
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return !player.isCreative();
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility itemAbility) {
        return ItemAbilities.DEFAULT_SWORD_ACTIONS.contains(itemAbility);
    }
}
