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
import org.joml.Vector3d;
import org.joml.Vector3f;

public class AerolitePickaxeItemEntityRenderer extends EntityRenderer<AerolitePickaxeItemEntity> {
    private final ItemRenderer itemRenderer;

    @Override
    public ResourceLocation getTextureLocation(AerolitePickaxeItemEntity aerolitePickaxeItemEntity) {
        return InventoryMenu.BLOCK_ATLAS;
    }

    public AerolitePickaxeItemEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    // TODO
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
        Vector3f worldUp = new Vector3f(0, 1, 0);

        // Safely lerp and normalize the pickaxe direction to get forward
        Vector3d direction = new Vector3d(entity.getPreviousVelocity()).lerp(entity.getVelocity(), partialTicks);
        if (direction.lengthSquared() > 1e-7d) direction.normalize();
        else direction.set(worldUp);
        Vector3f forward = new Vector3f((float) direction.x(), (float) direction.y(), (float) direction.z());

        // Compute forward rotation from local-up (alignment quaternion)
        Quaternionf rotation = new Quaternionf().rotationTo(new Vector3f(0, 1, 0), forward);

        // Compute current roll (perpendicular to forward, should point up)
        Vector3f currentRoll = new Vector3f(1, 0, 0).rotate(rotation);
        if (Math.abs(worldUp.dot(forward)) > 0.999f) worldUp.set(1, 0, 0); // The price is right ahh number TODO Why?

        // Compute angle between current roll and world-up (desired roll)
        float rollOffset = (float) Math.atan2(
            forward.dot(new Vector3f(currentRoll).cross(worldUp)),
            currentRoll.dot(worldUp)
        );

        // Combine roll quaternion and alignment quaternion
        rotation.premul(new Quaternionf().rotationAxis(rollOffset, forward));

        // Render with rotations
        poseStack.pushPose();
        poseStack.mulPose(rotation);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-70.0f));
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
