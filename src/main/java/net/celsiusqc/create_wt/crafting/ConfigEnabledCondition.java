package net.celsiusqc.create_wt.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.celsiusqc.create_wt.config.CreateWeaponryTinkeringConfig;
import net.neoforged.neoforge.common.conditions.ICondition;

/**
 * Recipe condition "create_wt:config". Same JSON shape as 1.20.1:
 * {"type": "create_wt:config", "config": "enableGlaives", "value": true}
 * "value" is optional and defaults to true.
 */
public record ConfigEnabledCondition(String configName, boolean expectedValue) implements ICondition {
    public static final MapCodec<ConfigEnabledCondition> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Codec.STRING.fieldOf("config").forGetter(ConfigEnabledCondition::configName),
            Codec.BOOL.optionalFieldOf("value", true).forGetter(ConfigEnabledCondition::expectedValue)
    ).apply(inst, ConfigEnabledCondition::new));

    @Override
    public boolean test(IContext context) {
        // Recipes historically reference these with section prefixes ("feature.enableVanillaRecipeOverwrite",
        // "items.enableGlaives"); compare on the bare name so both spellings resolve.
        String key = this.configName.substring(this.configName.lastIndexOf('.') + 1);
        Boolean configValue = switch (key) {
            case "enableTinyTools" -> CreateWeaponryTinkeringConfig.enableTinyTools.get();
            case "enableGlaives" -> CreateWeaponryTinkeringConfig.enableGlaives.get();
            case "enableMaces" -> CreateWeaponryTinkeringConfig.enableMaces.get();
            case "enableKatanas" -> CreateWeaponryTinkeringConfig.enableKatanas.get();
            case "enableHammers" -> CreateWeaponryTinkeringConfig.enableHammers.get();
            case "enableVanillaRecipeOverwrite" -> CreateWeaponryTinkeringConfig.enableVanillaRecipeOverwrite.get();
            default -> null;
        };
        if (configValue == null) {
            return true; // unknown name: keep the recipe rather than silently dropping content
        }
        // expectedValue lets data files load a recipe when a setting is DISABLED (value: false),
        // which is how the vanilla tool recipes get restored when enableVanillaRecipeOverwrite is off.
        return configValue == this.expectedValue;
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
