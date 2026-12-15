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
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderBlockScreenEffectEvent;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Client only: while you burn from one of this mod's molten metals, the on-screen fire takes that metal's colour.
 * The metal is remembered after you climb out, so the fire keeps its colour until it goes out, instead of
 * flashing back to the normal orange fire for the last moments of burning.
 */
@Mod.EventBusSubscriber(modid = CreateWeaponryTinkering.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class MoltenFireOverlay {
    /** How far the fluid colour is mixed toward white so the flames stay bright and readable. */
    private static final float LIGHTEN = 0.25f;

    /** The last molten metal each (client side) player burned in; weak keys so old player objects are dropped. */
    private static final Map<Player, BaseFluidType> LAST_MOLTEN = new WeakHashMap<>();

    private MoltenFireOverlay() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !event.player.level().isClientSide()) return;
        update(event.player);
    }

    @SubscribeEvent
    public static void onBlockScreenEffect(RenderBlockScreenEffectEvent event) {
        if (event.getOverlayType() != RenderBlockScreenEffectEvent.OverlayType.FIRE) return;
        BaseFluidType molten = update(event.getPlayer());
        if (molten == null) return; // normal fire and vanilla lava stay vanilla
        ShaderInstance shader = MoltenFireShader.get();
        if (shader == null) return; // shader failed to load: fall back to the normal fire
        event.setCanceled(true);
        renderFire(event.getPoseStack(), shader, colourOf(molten));
    }

    /**
     * Updates and returns the molten metal whose colour the fire should take for this player, or null for the
     * normal fire. Inside a molten metal that metal is used; after leaving it, it is kept while the player is
     * still burning, and forgotten once the fire goes out or the player touches lava, fire or water.
     */
    @Nullable
    private static BaseFluidType update(Player player) {
        BaseFluidType current = findMoltenFluid(player);
        if (current != null) {
            LAST_MOLTEN.put(player, current);
            return current;
        }
        BaseFluidType last = LAST_MOLTEN.get(player);
        if (last == null) return null;
        if (!player.isOnFire() || player.isInLava() || player.isInWater() || touchesFire(player)) {
            LAST_MOLTEN.remove(player);
            return null;
        }
        return last;
    }

    /** Same check vanilla uses to light entities from fire and lava blocks they stand in. */
    private static boolean touchesFire(Player player) {
        AABB box = player.getBoundingBox().deflate(1.0E-6D);
        return player.level().getBlockStatesIfLoaded(box)
                .anyMatch(state -> state.is(BlockTags.FIRE) || state.is(Blocks.LAVA));
    }

    /** The molten fluid at the player's eyes, feet or anywhere in their body box, or null. */
    @Nullable
    private static BaseFluidType findMoltenFluid(Player player) {
        BaseFluidType eye = asMolten(player.getEyeInFluidType());
        if (eye != null) return eye;
        BaseFluidType feet = asMolten(player.level().getFluidState(player.blockPosition()).getFluidType());
        if (feet != null) return feet;
        AABB box = player.getBoundingBox();
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ),
                BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
            BaseFluidType body = asMolten(player.level().getFluidState(pos).getFluidType());
            if (body != null) return body;
        }
        return null;
    }

    @Nullable
    private static BaseFluidType asMolten(FluidType type) {
        if (!(type instanceof BaseFluidType molten)) return null;
        ResourceLocation id = ForgeRegistries.FLUID_TYPES.get().getKey(type);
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
     * Same quads, sprite and render state as vanilla's fire overlay (ScreenEffectRenderer#renderFire), but drawn
     * with this mod's molten_fire shader: transparent parts of the fire sprite are cut out like vanilla, and the
     * flames are recoloured from their brightness only, so the colour comes purely from the fluid.
     */
    private static void renderFire(PoseStack poseStack, ShaderInstance shader, Vector3f colour) {
        try {
            BufferBuilder bufferbuilder = Tesselator.getInstance().getBuilder();
            RenderSystem.setShader(() -> shader);
            RenderSystem.depthFunc(519);
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            TextureAtlasSprite sprite = ModelBakery.FIRE_1.sprite();
            RenderSystem.setShaderTexture(0, sprite.atlasLocation());
            float f = sprite.getU0();
            float f1 = sprite.getU1();
            float f2 = (f + f1) / 2.0F;
            float f3 = sprite.getV0();
            float f4 = sprite.getV1();
            float f5 = (f3 + f4) / 2.0F;
            float f6 = sprite.uvShrinkRatio();
            float f7 = Mth.lerp(f6, f, f2);
            float f8 = Mth.lerp(f6, f1, f2);
            float f9 = Mth.lerp(f6, f3, f5);
            float f10 = Mth.lerp(f6, f4, f5);

            for (int i = 0; i < 2; ++i) {
                poseStack.pushPose();
                poseStack.translate((float) (-(i * 2 - 1)) * 0.24F, -0.3F, 0.0F);
                poseStack.mulPose(Axis.YP.rotationDegrees((float) (i * 2 - 1) * 10.0F));
                Matrix4f matrix4f = poseStack.last().pose();
                bufferbuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX);
                bufferbuilder.vertex(matrix4f, -0.5F, -0.5F, -0.5F).color(colour.x, colour.y, colour.z, 0.9F).uv(f8, f10).endVertex();
                bufferbuilder.vertex(matrix4f, 0.5F, -0.5F, -0.5F).color(colour.x, colour.y, colour.z, 0.9F).uv(f7, f10).endVertex();
                bufferbuilder.vertex(matrix4f, 0.5F, 0.5F, -0.5F).color(colour.x, colour.y, colour.z, 0.9F).uv(f7, f9).endVertex();
                bufferbuilder.vertex(matrix4f, -0.5F, 0.5F, -0.5F).color(colour.x, colour.y, colour.z, 0.9F).uv(f8, f9).endVertex();
                BufferUploader.drawWithShader(bufferbuilder.end());
                poseStack.popPose();
            }
        } finally {
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.depthFunc(515);
        }
    }
}
