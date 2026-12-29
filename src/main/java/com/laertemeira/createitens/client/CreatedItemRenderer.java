package com.laertemeira.createitens.client;

import com.laertemeira.createitens.item.CreatedItemData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class CreatedItemRenderer extends BlockEntityWithoutLevelRenderer {
    public CreatedItemRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet modelSet) {
        super(dispatcher, modelSet);
    }

    @Override
    public void renderByItem(
            ItemStack stack,
            ItemDisplayContext displayContext,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        int[] pixels = CreatedItemData.getPixels(stack);
        ResourceLocation texture = pixels.length == CreatedItemData.PIXEL_COUNT
                ? CreatedItemTextures.get(stack)
                : CreatedItemTextures.getFallback(stack);
        VertexConsumer vertices = bufferSource.getBuffer(RenderType.entityCutoutNoCull(texture));
        Matrix4f matrix = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        vertex(vertices, matrix, normal, 0.0F, 0.0F, 0.5F, 0.0F, 1.0F, packedLight, packedOverlay);
        vertex(vertices, matrix, normal, 1.0F, 0.0F, 0.5F, 1.0F, 1.0F, packedLight, packedOverlay);
        vertex(vertices, matrix, normal, 1.0F, 1.0F, 0.5F, 1.0F, 0.0F, packedLight, packedOverlay);
        vertex(vertices, matrix, normal, 0.0F, 1.0F, 0.5F, 0.0F, 0.0F, packedLight, packedOverlay);
    }

    private static void vertex(
            VertexConsumer consumer,
            Matrix4f matrix,
            Matrix3f normal,
            float x,
            float y,
            float z,
            float u,
            float v,
            int packedLight,
            int packedOverlay
    ) {
        consumer.vertex(matrix, x, y, z)
                .color(255, 255, 255, 255)
                .uv(u, v)
                .overlayCoords(packedOverlay)
                .uv2(packedLight)
                .normal(normal, 0.0F, 0.0F, 1.0F)
                .endVertex();
    }
}
