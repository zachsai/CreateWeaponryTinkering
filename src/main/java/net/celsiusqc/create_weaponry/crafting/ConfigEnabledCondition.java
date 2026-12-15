package net.celsiusqc.create_weaponry.crafting;

import com.google.gson.JsonObject;
import net.celsiusqc.create_weaponry.CreateWeaponry;
import net.celsiusqc.create_weaponry.config.CreateWeaponryConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;

/**
 * Recipe condition "create_weaponry:config", same JSON shape as on 1.20.1:
 * {"type": "create_weaponry:config", "config": "enableVanillaRecipeOverwrite", "value": false}
 * "value" is optional and defaults to true.
 */
public class ConfigEnabledCondition implements ICondition {
    private static final ResourceLocation ID = new ResourceLocation(CreateWeaponry.MOD_ID, "config");

    private final String configName;
    private final boolean expectedValue;

    public ConfigEnabledCondition(String configName, boolean expectedValue) {
        this.configName = configName;
        this.expectedValue = expectedValue;
    }

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    @Override
    public boolean test(IContext context) {
        String key = this.configName.substring(this.configName.lastIndexOf('.') + 1);
        Boolean configValue = null;
        if (key.equals("enableVanillaRecipeOverwrite")) {
            configValue = CreateWeaponryConfig.enableVanillaRecipeOverwrite.get();
        }
        if (configValue == null) {
            return true; // unknown name: keep the recipe rather than silently dropping content
        }
        // "value": false loads a recipe only when the setting is turned off, which is how the
        // vanilla tool recipes come back when enableVanillaRecipeOverwrite is false.
        return configValue == this.expectedValue;
    }

    public static class Serializer implements IConditionSerializer<ConfigEnabledCondition> {
        public static final Serializer INSTANCE = new Serializer();

        @Override
        public void write(JsonObject json, ConfigEnabledCondition value) {
            json.addProperty("config", value.configName);
            json.addProperty("value", value.expectedValue);
        }

        @Override
        public ConfigEnabledCondition read(JsonObject json) {
            boolean expected = !json.has("value") || json.getAsJsonPrimitive("value").getAsBoolean();
            return new ConfigEnabledCondition(json.getAsJsonPrimitive("config").getAsString(), expected);
        }

        @Override
        public ResourceLocation getID() {
            return ID;
        }
    }
}
