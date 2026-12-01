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

    // TODO Make this not super dumb
    @Override
    public void render(
            AerolitePickaxeItemEntity entity,
            float entityYaw,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight
    ) {
        Vector3d direction = entity.getPreviousVelocity()
            .lerp(entity.getVelocity(), partialTicks)
            .normalize();

        Vector3f forward = new Vector3f((float) direction.x(), (float) direction.y(), (float) direction.z());
        Quaternionf rotation = new Quaternionf().rotationTo(new Vector3f(0, 1, 0), forward);
        Vector3f currentUp = new Vector3f(1, 0, 0).rotate(rotation);
        Vector3f desiredUp = new Vector3f(0, 1, 0);
        if (Math.abs(desiredUp.dot(forward)) > 0.999f) desiredUp.set(1, 0, 0); // The price is right ahh number

        rotation.premul(new Quaternionf().rotationAxis(
            (float) Math.atan2(
                forward.dot(new Vector3f(currentUp).cross(desiredUp)),
                currentUp.dot(desiredUp)
            ),
            forward
        ));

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
