package net.celsiusqc.create_wt.items.custom.weapon_types;

import net.celsiusqc.create_wt.CreateWeaponryTinkering;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * Builds the main-hand attribute modifiers for the weapons. Values are the same as 1.20.1:
 * damage and speed use the vanilla weapon modifier ids (so tooltips show the usual green numbers),
 * reach uses the vanilla 1.21 "entity interaction range" attribute (was forge:entity_reach).
 */
final class WeaponAttributes {
    static final ResourceLocation REACH_ID = ResourceLocation.fromNamespaceAndPath(CreateWeaponryTinkering.MOD_ID, "weapon_reach");
    static final ResourceLocation KNOCKBACK_ID = ResourceLocation.fromNamespaceAndPath(CreateWeaponryTinkering.MOD_ID, "weapon_knockback");

    private WeaponAttributes() {}

    static ItemAttributeModifiers build(float attackDamage, float speed, Float reach, Float knockback) {
        ItemAttributeModifiers.Builder b = ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Holder.DAMAGE_ID, attackDamage, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Holder.SPEED_ID, speed, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        if (reach != null) {
            b.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(REACH_ID, reach, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        }
        if (knockback != null) {
            b.add(Attributes.ATTACK_KNOCKBACK, new AttributeModifier(KNOCKBACK_ID, knockback, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        }
        return b.build();
    }

    // Item.BASE_ATTACK_DAMAGE_ID / BASE_ATTACK_SPEED_ID are protected; read them through a subclass.
    private static final class Holder extends Item {
        static final ResourceLocation DAMAGE_ID = BASE_ATTACK_DAMAGE_ID;
        static final ResourceLocation SPEED_ID = BASE_ATTACK_SPEED_ID;
        private Holder() { super(new Item.Properties()); }
    }
}
