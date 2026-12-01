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

    // TODO Make this not super dumb
    @Override
    public void render(
            AerolitePickaxeBlockEntity entity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay
    ) {
        Vector3d direction = entity.getNormal();

        Vector3f forward = new Vector3f((float) direction.x(), (float) direction.y(), (float) direction.z());
        Quaternionf rotation = new Quaternionf().rotationTo(new Vector3f(0, 1, 0), forward);
        Vector3f currentUp = new Vector3f(1, 0, 0).rotate(rotation);
        Vector3f desiredUp = new Vector3f(0, 1, 0);

        SubLevel subLevel = Sable.HELPER.getContaining(
                entity.getLevel(),
                entity.getBlockPos()
        );

        if (subLevel instanceof ClientSubLevel clientSubLevel) {
            Quaternionf worldToLocal = new Quaternionf(
                clientSubLevel.renderPose().orientation()
            ).invert();
            worldToLocal.transform(desiredUp);
        }

        if (Math.abs(desiredUp.dot(forward)) > 0.999f) desiredUp.set(1, 0, 0); // The price is right ahh number

        rotation.premul(new Quaternionf().rotationAxis(
            (float) Math.atan2(
                forward.dot(new Vector3f(currentUp).cross(desiredUp)),
                currentUp.dot(desiredUp)
            ),
            forward
        ));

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
