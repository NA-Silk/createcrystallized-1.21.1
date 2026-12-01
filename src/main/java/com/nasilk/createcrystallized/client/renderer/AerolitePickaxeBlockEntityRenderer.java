package com.nasilk.createcrystallized.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nasilk.createcrystallized.block.entity.AerolitePickaxeBlockEntity;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;

public class AerolitePickaxeBlockEntityRenderer implements BlockEntityRenderer<AerolitePickaxeBlockEntity> {
    private final ItemRenderer itemRenderer;

    public AerolitePickaxeBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    // TODO
    @Override
    public void render(
        AerolitePickaxeBlockEntity entity,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        int packedOverlay
    ) {
        // Assign world-up axis
        Vector3f worldUp = new Vector3f(0, 1, 0);
        SubLevel subLevel = Sable.HELPER.getContaining(entity.getLevel(), entity.getBlockPos());
        if (subLevel instanceof ClientSubLevel clientSubLevel) {
            Quaternionf worldToLocal = new Quaternionf(clientSubLevel.renderPose().orientation()).invert();
            worldToLocal.transform(worldUp);
        }

        // Get forward
        Vector3d direction = entity.getDirection();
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

        // Render with translation and rotations
        poseStack.pushPose();
        poseStack.translate(entity.getRelPosition().x, entity.getRelPosition().y, entity.getRelPosition().z);
        poseStack.mulPose(rotation);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-70.0f));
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
