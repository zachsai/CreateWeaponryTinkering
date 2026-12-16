package net.celsiusqc.create_wt.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.celsiusqc.create_wt.CreateWeaponryTinkering;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

/** Client only: loads the small shader used by {@link MoltenFireOverlay} (assets/create_wt/shaders/core/molten_fire.*). */
@Mod.EventBusSubscriber(modid = CreateWeaponryTinkering.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class MoltenFireShader {
    @Nullable
    private static ShaderInstance shader;

    private MoltenFireShader() {}

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) {
        shader = null;
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    new ResourceLocation(CreateWeaponryTinkering.MOD_ID, "molten_fire"),
                    DefaultVertexFormat.POSITION_COLOR_TEX), loaded -> shader = loaded);
        } catch (Exception e) {
            // Never break resource loading over a cosmetic effect: the normal fire is drawn instead.
            CreateWeaponryTinkering.LOGGER.warn("Could not load the molten fire shader, molten metals will show the normal fire", e);
        }
    }

    @Nullable
    static ShaderInstance get() {
        return shader;
    }
}
