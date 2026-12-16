package net.celsiusqc.create_weaponry.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.logging.LogUtils;
import net.celsiusqc.create_weaponry.CreateWeaponry;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

/** Client only: loads the small shader used by {@link MoltenFireOverlay} (assets/create_weaponry/shaders/core/molten_fire.*). */
@Mod.EventBusSubscriber(modid = CreateWeaponry.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class MoltenFireShader {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static ShaderInstance shader;

    private MoltenFireShader() {}

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) {
        shader = null;
        try {
            event.registerShader(new ShaderInstance(event.getResourceManager(),
                    new ResourceLocation(CreateWeaponry.MOD_ID, "molten_fire"),
                    DefaultVertexFormat.POSITION_COLOR_TEX), loaded -> {
                shader = loaded;
                LOGGER.info("Loaded molten fire shader {}", loaded.getName());
            });
        } catch (Exception e) {
            // Never crash over a cosmetic overlay: without the shader the normal fire is shown instead.
            LOGGER.error("Could not load the molten fire shader, the normal fire overlay will be used", e);
        }
    }

    static ShaderInstance get() {
        return shader;
    }
}
