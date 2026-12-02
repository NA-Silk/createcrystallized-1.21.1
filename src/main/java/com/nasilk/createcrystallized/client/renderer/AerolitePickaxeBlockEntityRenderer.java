package com.nasilk.createcrystallized.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nasilk.createcrystallized.block.entity.AerolitePickaxeBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class AerolitePickaxeBlockEntityRenderer implements BlockEntityRenderer<AerolitePickaxeBlockEntity> {
    private final ItemRenderer itemRenderer;
    private static final Quaternionf SHIFT = Axis.ZP.rotationDegrees(-70.0f);

    public AerolitePickaxeBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
        AerolitePickaxeBlockEntity entity,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        int packedOverlay
    ) {
        // Get relative position and orientation copies
        Vector3f position = entity.getPosition();
        Quaternionf orientation = entity.getOrientation();

        // Render with translation and rotations
        poseStack.pushPose();
        poseStack.translate(position.x, position.y, position.z);
        poseStack.mulPose(orientation);
        poseStack.mulPose(SHIFT);
        itemRenderer.renderStatic(
            entity.getStack(),
            ItemDisplayContext.NONE,
            packedLight,
            OverlayTexture.NO_OVERLAY,
            poseStack,
            buffer,
            entity.getLevel(),
            entity.hashCode()
        );
        poseStack.popPose();
    }
}
