package com.nasilk.createcrystallized.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nasilk.createcrystallized.item.entity.AerolitePickaxeItemEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class AerolitePickaxeItemEntityRenderer extends EntityRenderer<AerolitePickaxeItemEntity> {
    private final ItemRenderer itemRenderer;
    private static final Vector3fc UP = new Vector3f(0, 1, 0);
    private static final Vector3fc FORWARD_AXIS = new Vector3f(0, 1, 0);
    private static final Vector3fc ROLL_AXIS = new Vector3f(1, 0, 0);
    private static final Quaternionf SHIFT = Axis.ZP.rotationDegrees(-70.0f); // Breaks everything if removed ¯\_(ツ)_/¯

    @Override
    public ResourceLocation getTextureLocation(AerolitePickaxeItemEntity aerolitePickaxeItemEntity) {
        return InventoryMenu.BLOCK_ATLAS;
    }

    public AerolitePickaxeItemEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
        AerolitePickaxeItemEntity entity,
        float entityYaw,
        float partialTicks,
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight
    ) {
        // Assign world-up axis
        Vector3f worldUp = new Vector3f(UP);

        // Safely lerp and normalize the pickaxe velocity to get forward direction
        Vector3f direction = entity.getPreviousVelocity().lerp(entity.getVelocity(), partialTicks);
        if (direction.lengthSquared() > 1e-7f) direction.normalize();
        else direction.set(FORWARD_AXIS);

        // Compute forward rotation from forward axis (alignment quaternion)
        Quaternionf alignment = new Quaternionf().rotationTo(FORWARD_AXIS, direction);

        // Compute current roll (perpendicular to forward, roll should point to world-up)
        Vector3f currentRoll = new Vector3f(ROLL_AXIS).rotate(alignment);
        // Handle parallel world-up and direction
        if (Math.abs(worldUp.dot(direction)) > 0.999f) worldUp.set(currentRoll); // Price is right ahh number // Why??

        // Compute angle between current roll and world-up (desired roll)
        float rollOffset = (float) Math.atan2(                       // atan2(0, 1) = 0
            direction.dot(new Vector3f(currentRoll).cross(worldUp)), // 0 if worldUp = currentRoll
            currentRoll.dot(worldUp)                                 // 1 if worldUp = currentRoll
        );
        Quaternionf roll = new Quaternionf().rotationAxis(rollOffset, direction);

        // Combine roll quaternion and alignment quaternion (Q_align := Q_roll * Q_align; premul order)
        alignment.premul(roll);

        // Render with rotations
        poseStack.pushPose();
        poseStack.mulPose(alignment);
        poseStack.mulPose(SHIFT);
        itemRenderer.renderStatic(
            entity.getPickupItemStackOrigin(),
            ItemDisplayContext.NONE,
            packedLight,
            OverlayTexture.NO_OVERLAY,
            poseStack,
            buffer,
            entity.level(),
            entity.getId()
        );
        poseStack.popPose();
    }
}
