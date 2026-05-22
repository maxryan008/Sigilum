package dev.maximus.sigilum.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maximus.sigilum.world.block.entity.RunestonePlateBlockEntity;
import dev.maximus.sigilum.world.circuit.mesh.EtchedQuad;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class RunestonePlateRenderer implements BlockEntityRenderer<RunestonePlateBlockEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.parse("block/calcite");

    public RunestonePlateRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            RunestonePlateBlockEntity plate,
            float tickDelta,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(TEXTURE);

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.solid());
        Matrix4f matrix = poseStack.last().pose();

        int blockLight = packedLight;

        if (plate.getLevel() != null) {
            blockLight = LevelRenderer.getLightColor(plate.getLevel(), plate.getBlockPos());
        }

        for (EtchedQuad quad : plate.mesh().quads()) {
            drawQuad(matrix, consumer, sprite, quad, blockLight);
        }
    }

    private static void drawQuad(
            Matrix4f matrix,
            VertexConsumer consumer,
            TextureAtlasSprite sprite,
            EtchedQuad quad,
            int light
    ) {
        Vector3f a = quad.a();
        Vector3f b = quad.b();
        Vector3f c = quad.c();
        Vector3f d = quad.d();

        float u0 = atlasU(sprite, quad.u0());
        float v0 = atlasV(sprite, quad.v0());
        float u1 = atlasU(sprite, quad.u1());
        float v1 = atlasV(sprite, quad.v1());

        float shade = shadeFor(quad.face());

        vertex(matrix, consumer, a, quad.color(), shade, u0, v0, light, quad.face());
        vertex(matrix, consumer, b, quad.color(), shade, u0, v1, light, quad.face());
        vertex(matrix, consumer, c, quad.color(), shade, u1, v1, light, quad.face());
        vertex(matrix, consumer, d, quad.color(), shade, u1, v0, light, quad.face());
    }

    private static float atlasU(TextureAtlasSprite sprite, float normalizedU) {
        return sprite.getU0() + (sprite.getU1() - sprite.getU0()) * normalizedU;
    }

    private static float atlasV(TextureAtlasSprite sprite, float normalizedV) {
        return sprite.getV0() + (sprite.getV1() - sprite.getV0()) * normalizedV;
    }

    private static float shadeFor(Direction face) {
        return switch (face) {
            case UP -> 1.0F;
            case DOWN -> 0.5F;
            case NORTH, SOUTH -> 0.8F;
            case EAST, WEST -> 0.6F;
        };
    }

    private static void vertex(
            Matrix4f matrix,
            VertexConsumer consumer,
            Vector3f pos,
            int color,
            float shade,
            float u,
            float v,
            int light,
            Direction normal
    ) {
        int a = color >>> 24 & 255;
        int r = (int) ((color >>> 16 & 255) * shade);
        int g = (int) ((color >>> 8 & 255) * shade);
        int b = (int) ((color & 255) * shade);

        consumer.addVertex(matrix, pos.x(), pos.y(), pos.z())
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(normal.getStepX(), normal.getStepY(), normal.getStepZ());
    }
}