package net.celsiusqc.create_weaponry.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import net.celsiusqc.create_weaponry.CreateWeaponry;
import net.celsiusqc.create_weaponry.fluid.BaseFluidType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderBlockScreenEffectEvent;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Client only: while you burn inside one of this mod's molten metals, the on-screen fire takes that metal's colour. */
@Mod.EventBusSubscriber(modid = CreateWeaponry.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class MoltenFireOverlay {
    /** How far the fluid colour is mixed toward white so the flames stay bright and readable. */
    private static final float LIGHTEN = 0.25f;

    /**
     * The last molten metal each player was in, kept while they are still burning from it, so the fire keeps its
     * colour after they climb out instead of flashing back to the orange vanilla fire. Client side only.
     */
    private static final Map<UUID, BaseFluidType> LAST_MOLTEN = new HashMap<>();

    private MoltenFireOverlay() {}

    @SubscribeEvent
    public static void onBlockScreenEffect(RenderBlockScreenEffectEvent event) {
        if (event.getOverlayType() != RenderBlockScreenEffectEvent.OverlayType.FIRE) return;
        BaseFluidType molten = moltenFireSource(event.getPlayer());
        if (molten == null) return; // normal fire and vanilla lava stay vanilla
        if (MoltenFireShader.get() == null) return; // shader failed to load: fall back to the normal fire
        event.setCanceled(true);
        renderFire(event.getPoseStack(), colourOf(molten));
    }

    /** Keeps the memory up to date every tick, so it is cleared as soon as the player stops burning. */
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = Minecraft.getInstance().player;
        if (player != null) moltenFireSource(player);
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        LAST_MOLTEN.clear();
    }

    /**
     * The molten metal whose colour the player's fire should take, or null for the normal fire. While the player is
     * in a molten metal that metal is used and remembered. Once out of it, the remembered metal is kept for as long as
     * the player is still burning, and forgotten when they stop burning, touch vanilla lava or fire, or get wet.
     */
    @Nullable
    static BaseFluidType moltenFireSource(Player player) {
        UUID id = player.getUUID();
        BaseFluidType now = findMoltenFluid(player);
        if (now != null) {
            LAST_MOLTEN.put(id, now);
            return now;
        }
        if (!player.isOnFire() || player.isInWaterOrBubble() || touchesVanillaFireLavaOrWater(player)) {
            LAST_MOLTEN.remove(id);
            return null;
        }
        return LAST_MOLTEN.get(id);
    }

    /** True when the player's body touches vanilla lava, a fire block (normal or soul fire) or water. */
    private static boolean touchesVanillaFireLavaOrWater(Player player) {
        if (player.isInLava()) return true;
        Level level = player.level;
        AABB box = player.getBoundingBox().deflate(1.0E-3);
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ),
                Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            if (level.getBlockState(pos).is(BlockTags.FIRE)) return true;
            FluidState fluid = level.getFluidState(pos);
            if (fluid.is(FluidTags.LAVA) || fluid.is(FluidTags.WATER)) return true;
        }
        return false;
    }

    /** The molten fluid at the player's eyes, feet or anywhere in their body box, or null. */
    @Nullable
    static BaseFluidType findMoltenFluid(Player player) {
        BaseFluidType eye = asMolten(player.getEyeInFluidType());
        if (eye != null) return eye;
        Level level = player.level;
        BaseFluidType feet = asMolten(level.getFluidState(player.blockPosition()).getFluidType());
        if (feet != null) return feet;
        AABB box = player.getBoundingBox();
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ),
                Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            BaseFluidType body = asMolten(level.getFluidState(pos).getFluidType());
            if (body != null) return body;
        }
        return null;
    }

    @Nullable
    private static BaseFluidType asMolten(FluidType type) {
        if (!(type instanceof BaseFluidType molten)) return null;
        ResourceLocation id = ForgeRegistries.FLUID_TYPES.get().getKey(type);
        return id != null && id.getNamespace().equals(CreateWeaponry.MOD_ID) ? molten : null;
    }

    /** The fluid's tint colour; the molten metals use a plain white tint, so their own fluid colour is used then. */
    static float[] colourOf(BaseFluidType type) {
        int tint = IClientFluidTypeExtensions.of(type).getTintColor();
        float r, g, b;
        if ((tint & 0xFFFFFF) == 0xFFFFFF) {
            Vector3f fog = type.getFogColor();
            r = fog.x();
            g = fog.y();
            b = fog.z();
        } else {
            r = (tint >> 16 & 0xFF) / 255f;
            g = (tint >> 8 & 0xFF) / 255f;
            b = (tint & 0xFF) / 255f;
        }
        return new float[] {Mth.lerp(LIGHTEN, r, 1f), Mth.lerp(LIGHTEN, g, 1f), Mth.lerp(LIGHTEN, b, 1f)};
    }

    /**
     * Same quads, sprite and render state as vanilla's fire overlay (ScreenEffectRenderer#renderFire in 1.19.2), but
     * drawn with this mod's molten_fire shader: transparent parts of the fire sprite are cut out like vanilla, and the
     * flames are recoloured from their brightness only, so the colour comes purely from the fluid.
     */
    private static void renderFire(PoseStack poseStack, float[] colour) {
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        try {
            RenderSystem.setShader(MoltenFireShader::get);
            RenderSystem.depthFunc(519);
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableTexture();

            TextureAtlasSprite sprite = ModelBakery.FIRE_1.sprite();
            RenderSystem.setShaderTexture(0, sprite.atlas().location());
            float uMid = (sprite.getU0() + sprite.getU1()) / 2f;
            float vMid = (sprite.getV0() + sprite.getV1()) / 2f;
            float shrink = sprite.uvShrinkRatio();
            float u0 = Mth.lerp(shrink, sprite.getU0(), uMid);
            float u1 = Mth.lerp(shrink, sprite.getU1(), uMid);
            float v0 = Mth.lerp(shrink, sprite.getV0(), vMid);
            float v1 = Mth.lerp(shrink, sprite.getV1(), vMid);

            for (int i = 0; i < 2; i++) {
                poseStack.pushPose();
                poseStack.translate((float) (-(i * 2 - 1)) * 0.24F, -0.3F, 0.0D);
                poseStack.mulPose(Vector3f.YP.rotationDegrees((float) (i * 2 - 1) * 10.0F));
                Matrix4f pose = poseStack.last().pose();
                builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX);
                vertex(builder, pose, -0.5F, -0.5F, u1, v1, colour);
                vertex(builder, pose, 0.5F, -0.5F, u0, v1, colour);
                vertex(builder, pose, 0.5F, 0.5F, u0, v0, colour);
                vertex(builder, pose, -0.5F, 0.5F, u1, v0, colour);
                BufferUploader.drawWithShader(builder.end());
                poseStack.popPose();
            }
        } finally {
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.depthFunc(515);
        }
    }

    private static void vertex(BufferBuilder builder, Matrix4f pose, float x, float y, float u, float v, float[] colour) {
        builder.vertex(pose, x, y, -0.5F).color(colour[0], colour[1], colour[2], 0.9F).uv(u, v).endVertex();
    }
}
