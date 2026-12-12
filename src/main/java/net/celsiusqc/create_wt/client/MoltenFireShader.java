package net.celsiusqc.create_wt.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.celsiusqc.create_wt.CreateWeaponryTinkering;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

import java.io.IOException;

/** Client only: loads the small shader used by {@link MoltenFireOverlay} (assets/create_wt/shaders/core/molten_fire.*). */
@EventBusSubscriber(modid = CreateWeaponryTinkering.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class MoltenFireShader {
    private static ShaderInstance shader;

    private MoltenFireShader() {}

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.fromNamespaceAndPath(CreateWeaponryTinkering.MOD_ID, "molten_fire"),
                DefaultVertexFormat.POSITION_TEX_COLOR), loaded -> shader = loaded);
    }

    static ShaderInstance get() {
        return shader;
    }
}
