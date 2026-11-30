package com.nasilk.createcrystallized.util.helper;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.joml.Quaternionf;
import org.joml.Vector3dc;
import org.joml.Vector3f;
//FIXME pickaxe orientation always tries to rotate ending up facing -Z north ish?????????????????????????????????
public final class AerolitePickaxeRendererHelper {
    public static void render (
        ItemRenderer itemRenderer,
        ItemStack itemStack,
        Vector3dc position,
        Vector3dc normal,
        PoseStack poseStack,
        MultiBufferSource buffer,
        Level level,
        int packedLight,
        int seed
    ) {
        // Validate stack and level
        if (itemStack.isEmpty() || level == null) return;

        // Get normal (front) direction
        Vector3f normalF = new Vector3f((float) normal.x(), (float) normal.y(), (float) normal.z());
        if (normal.lengthSquared() < 1e-7d) normalF.set(0.0f, 0.0f, 1.0f);
        normalF.normalize();

        // Apply rotation
        Quaternionf rotation = new Quaternionf();
        rotation.rotationTo(0.0f, 0.0f, 1.0f, normalF.x, normalF.y, normalF.z);
        // Correct the item's default orientation when leaving the hand
        rotation.rotateY((float) Math.toRadians(90));

        // Handle pose and render
        poseStack.pushPose();
        poseStack.translate(position.x(), position.y(), position.z());
        poseStack.mulPose(rotation);
        itemRenderer.renderStatic(
            itemStack,
            ItemDisplayContext.FIXED,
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
