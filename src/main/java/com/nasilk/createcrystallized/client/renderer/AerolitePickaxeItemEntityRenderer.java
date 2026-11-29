package com.nasilk.createcrystallized.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nasilk.createcrystallized.item.entity.AerolitePickaxeItemEntity;
import com.nasilk.createcrystallized.util.helper.AerolitePickaxeRendererHelper;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;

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

    @Override
    public void render(AerolitePickaxeItemEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        AerolitePickaxeRendererHelper.render(
            itemRenderer,
            entity.getPickupItemStackOrigin().copy(),
            new Vector3d(),
            getNormal(entity.getDeltaMovement()),
            poseStack,
            buffer,
            entity.level(),
            packedLight,
            entity.getId()
        );
    }

    public static Vector3d getNormal(Vec3 hitDirection) {
        Vector3d normal = JOMLConversion.toJOML(hitDirection);
        if (normal.lengthSquared() > 1e-7d) return normal.normalize().negate(); // Opposite of hitDirection
        return normal.set(0.0d, 0.0d, 1.0d); // Default
    }
}
