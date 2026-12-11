package net.celsiusqc.create_wt.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.celsiusqc.create_wt.CreateWeaponryTinkering;
import net.celsiusqc.create_wt.fluid.BaseFluidType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Client only: while you burn inside one of this mod's molten metals, the on-screen fire takes that metal's colour. */
@EventBusSubscriber(modid = CreateWeaponryTinkering.MOD_ID, value = Dist.CLIENT)
public final class MoltenFireOverlay {
    /** How far the fluid colour is mixed toward white so the flames stay bright and readable. */
    private static final float LIGHTEN = 0.25f;

    private MoltenFireOverlay() {}

    @SubscribeEvent
    public static void onBlockScreenEffect(RenderBlockScreenEffectEvent event) {
        if (event.getOverlayType() != RenderBlockScreenEffectEvent.OverlayType.FIRE) return;
        BaseFluidType molten = findMoltenFluid(event.getPlayer());
        if (molten == null) return; // normal fire and vanilla lava stay vanilla
        event.setCanceled(true);
        renderFire(event.getPoseStack(), colourOf(molten));
    }

    /** The molten fluid at the player's eyes, feet or anywhere in their body box, or null. */
    @Nullable
    private static BaseFluidType findMoltenFluid(Player player) {
        BaseFluidType eye = asMolten(player.getEyeInFluidType());
        if (eye != null) return eye;
        BaseFluidType feet = asMolten(player.level().getFluidState(player.blockPosition()).getFluidType());
        if (feet != null) return feet;
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(player.getBoundingBox().minX, player.getBoundingBox().minY, player.getBoundingBox().minZ),
                BlockPos.containing(player.getBoundingBox().maxX, player.getBoundingBox().maxY, player.getBoundingBox().maxZ))) {
            BaseFluidType body = asMolten(player.level().getFluidState(pos).getFluidType());
            if (body != null) return body;
        }
        return null;
    }

    @Nullable
    private static BaseFluidType asMolten(FluidType type) {
        if (!(type instanceof BaseFluidType molten)) return null;
        ResourceLocation id = NeoForgeRegistries.FLUID_TYPES.getKey(type);
        return id != null && id.getNamespace().equals(CreateWeaponryTinkering.MOD_ID) ? molten : null;
    }

    /** The fluid's tint colour; the molten metals use a plain white tint, so their own fluid colour is used then. */
    private static Vector3f colourOf(BaseFluidType type) {
        int tint = IClientFluidTypeExtensions.of(type).getTintColor();
        Vector3f colour = (tint & 0xFFFFFF) == 0xFFFFFF
                ? new Vector3f(type.getFogColor())
                : new Vector3f((tint >> 16 & 0xFF) / 255f, (tint >> 8 & 0xFF) / 255f, (tint & 0xFF) / 255f);
        return colour.lerp(new Vector3f(1f, 1f, 1f), LIGHTEN);
    }

    /**
     * Same quads and sprite as vanilla's fire overlay (ScreenEffectRenderer#renderFire). It uses vanilla's
     * luminance shader, which reads the flame's brightness only, so the colour comes purely from the fluid.
     */
    private static void renderFire(PoseStack poseStack, Vector3f colour) {
        Minecraft mc = Minecraft.getInstance();
        float fogStart = RenderSystem.getShaderFogStart();
        try {
            RenderSystem.setShader(GameRenderer::getRendertypeTextIntensityShader);
            RenderSystem.setShaderFogStart(Float.MAX_VALUE);
            RenderSystem.depthFunc(519);
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            mc.gameRenderer.lightTexture().turnOnLightLayer();

            TextureAtlasSprite sprite = ModelBakery.FIRE_1.sprite();
            RenderSystem.setShaderTexture(0, sprite.atlasLocation());
            float uMid = (sprite.getU0() + sprite.getU1()) / 2f;
            float vMid = (sprite.getV0() + sprite.getV1()) / 2f;
            float shrink = sprite.uvShrinkRatio();
            float u0 = Mth.lerp(shrink, sprite.getU0(), uMid);
            float u1 = Mth.lerp(shrink, sprite.getU1(), uMid);
            float v0 = Mth.lerp(shrink, sprite.getV0(), vMid);
            float v1 = Mth.lerp(shrink, sprite.getV1(), vMid);

            for (int i = 0; i < 2; i++) {
                poseStack.pushPose();
                poseStack.translate((float) (-(i * 2 - 1)) * 0.24F, -0.3F, 0.0F);
                poseStack.mulPose(Axis.YP.rotationDegrees((float) (i * 2 - 1) * 10.0F));
                Matrix4f pose = poseStack.last().pose();
                BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP);
                vertex(buffer, pose, -0.5F, -0.5F, u1, v1, colour);
                vertex(buffer, pose, 0.5F, -0.5F, u0, v1, colour);
                vertex(buffer, pose, 0.5F, 0.5F, u0, v0, colour);
                vertex(buffer, pose, -0.5F, 0.5F, u1, v0, colour);
                BufferUploader.drawWithShader(buffer.buildOrThrow());
                poseStack.popPose();
            }
        } finally {
            mc.gameRenderer.lightTexture().turnOffLightLayer();
            RenderSystem.setShaderFogStart(fogStart);
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.depthFunc(515);
        }
    }

    private static void vertex(BufferBuilder buffer, Matrix4f pose, float x, float y, float u, float v, Vector3f colour) {
        buffer.addVertex(pose, x, y, -0.5F).setColor(colour.x, colour.y, colour.z, 0.9F).setUv(u, v).setLight(LightTexture.FULL_BRIGHT);
    }
}
