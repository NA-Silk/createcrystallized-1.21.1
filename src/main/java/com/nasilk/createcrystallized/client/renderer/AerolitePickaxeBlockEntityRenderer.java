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
import org.joml.Vector3fc;

public class AerolitePickaxeBlockEntityRenderer implements BlockEntityRenderer<AerolitePickaxeBlockEntity> {
    private final ItemRenderer itemRenderer;
    private static final Vector3fc FORWARD_AXIS = new Vector3f(0, 1, 0);
    private static final Vector3fc ROLL_AXIS = new Vector3f(1, 0, 0);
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
        // Assign local-up axis (thanks sable)
        Vector3f localUp = entity.getLocalUp();

        // Safely normalize and get forward direction and relative position
        Vector3f direction = entity.getDirection();
        if (direction.lengthSquared() > 1e-7f) direction.normalize();
        else direction.set(FORWARD_AXIS);
        Vector3f position = entity.getPosition();

        // Compute forward rotation from local-up (alignment quaternion)
        Quaternionf alignment = new Quaternionf().rotationTo(FORWARD_AXIS, direction);

        // Compute current roll (perpendicular to forward, should point up)
        Vector3f currentRoll = new Vector3f(ROLL_AXIS).rotate(alignment);
        if (Math.abs(localUp.dot(direction)) > 0.999f) localUp.set(currentRoll); // Handle parallel world-up and direction

        // Compute angle between current roll and local-up (desired roll)
        float rollOffset = (float) Math.atan2(                       // atan2(0, 1) = 0
            direction.dot(new Vector3f(currentRoll).cross(localUp)), // 0 if localUp = currentRoll
            currentRoll.dot(localUp)                                 // 1 if localUp = currentRoll
        );
        Quaternionf roll = new Quaternionf().rotationAxis(rollOffset, direction);

        // Combine roll quaternion and alignment quaternion (Q_align := Q_roll * Q_align; premul order)
        alignment.premul(roll);

        // Render with translation and rotations
        poseStack.pushPose();
        poseStack.translate(position.x, position.y, position.z);
        poseStack.mulPose(alignment);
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
