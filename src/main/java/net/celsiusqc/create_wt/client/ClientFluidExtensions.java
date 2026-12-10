package net.celsiusqc.create_wt.client;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import net.celsiusqc.create_wt.CreateWeaponryTinkering;
import net.celsiusqc.create_wt.fluid.BaseFluidType;
import net.celsiusqc.create_wt.fluid.ModFluidTypes;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

/** Client only: textures, tint and fog for the molten metal fluids (was FluidType#initializeClient on 1.20.1). */
@EventBusSubscriber(modid = CreateWeaponryTinkering.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientFluidExtensions {
    private ClientFluidExtensions() {}

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        for (DeferredHolder<FluidType, ? extends FluidType> holder : ModFluidTypes.FLUID_TYPES.getEntries()) {
            if (holder.get() instanceof BaseFluidType type) {
                event.registerFluidType(extensionsFor(type), type);
            }
        }
    }

    private static IClientFluidTypeExtensions extensionsFor(BaseFluidType type) {
        return new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return type.getStillTexture();
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return type.getFlowingTexture();
            }

            @Override
            public ResourceLocation getOverlayTexture() {
                return type.getOverlayTexture();
            }

            @Override
            public int getTintColor() {
                return type.getTintColor();
            }

            @Override
            public @NotNull Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level,
                                                    int renderDistance, float darkenWorldAmount, Vector3f fluidFogColor) {
                return type.getFogColor();
            }

            @Override
            public void modifyFogRender(Camera camera, FogRenderer.FogMode mode, float renderDistance, float partialTick,
                                        float nearDistance, float farDistance, FogShape shape) {
                RenderSystem.setShaderFogStart(1f);
                RenderSystem.setShaderFogEnd(1.5f); // distance when the fog starts
            }
        };
    }
}
