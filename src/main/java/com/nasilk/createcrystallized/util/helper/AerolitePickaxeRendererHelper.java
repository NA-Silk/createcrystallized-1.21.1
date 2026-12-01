
package com.nasilk.createcrystallized.util.helper;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.joml.Quaternionf;
import org.joml.Vector3dc;
import org.joml.Vector3f;

public final class AerolitePickaxeRendererHelper {

    // This ENTIRE slopstack only exists because Sable transforms AbstractArrows incorrectly in sublevels
    // if that bug ever gets fixed, we are removing this entire section
    // and replacing it with the 2 lines that a regular AbstractArrow would have used
    public static void render(
        ItemRenderer itemRenderer,
        ItemStack itemStack,
        Vector3dc position,
        Vector3dc normal,
        PoseStack poseStack,
        MultiBufferSource buffer,
        Level level,
        int packedLight,
        int seed
    )
    {
        Vector3f forward = new Vector3f((float) normal.x(), (float) normal.y(), (float) normal.z());

        if (forward.lengthSquared() < 1e-7f) forward.set(0, 0, 1);
        forward.normalize();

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
        poseStack.translate(position.x(), position.y(), position.z());
        poseStack.mulPose(rotation);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-70.0f));
        itemRenderer.renderStatic(
            itemStack,
            ItemDisplayContext.NONE,
            packedLight,
            OverlayTexture.NO_OVERLAY,
            poseStack,
            buffer,
            level,
            seed
        );
        poseStack.popPose();
    }
}
