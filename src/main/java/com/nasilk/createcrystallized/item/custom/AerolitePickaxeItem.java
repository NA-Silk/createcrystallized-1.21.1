package com.nasilk.createcrystallized.item.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nasilk.createcrystallized.item.embeddable.EmbeddableItem;
import com.nasilk.createcrystallized.item.entity.AerolitePickaxeItemEntity;
import com.nasilk.createcrystallized.util.api.IHaveClientItemExtensions;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

// Charge with right click -> release right click -> embed as an entity into a block -> if on sublevel, apply drag at pos
public class AerolitePickaxeItem extends EmbeddableItem<AerolitePickaxeItemEntity> implements IHaveClientItemExtensions {
    @Override
    public int getMaxCharge() {
        return 30;
    }

    public AerolitePickaxeItem(Tier tier, Properties properties) {
        super(tier, BlockTags.MINEABLE_WITH_PICKAXE, properties);
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility itemAbility) {
        return ItemAbilities.DEFAULT_PICKAXE_ACTIONS.contains(itemAbility);
    }

    @SuppressWarnings("unchecked")
    @Override
    protected <T extends ParticleOptions> T getReleaseParticle() {
        return (T) ParticleTypes.CLOUD; // TODO Make this safer
    }

    @Override
    protected SoundEvent getReleaseSound() {
        return SoundEvents.BREEZE_SHOOT;
    }

    @Override
    protected AerolitePickaxeItemEntity getItemEntity(Level level, LivingEntity shooter, ItemStack stack) {
        return new AerolitePickaxeItemEntity(level, shooter, stack);
    }

    @Override
    protected AerolitePickaxeItemEntity getItemEntity(Level level, double x, double y, double z, ItemStack stack) {
        return new AerolitePickaxeItemEntity(level, x, y, z, stack);
    }

    @Override
    protected SoundEvent getUseSound() {
        return SoundEvents.BREEZE_LAND;
    }
@Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    // First Person Animation
    public IClientItemExtensions getClientExtensions() {
        return new IClientItemExtensions() {
            @Override
            public boolean applyForgeHandTransform(
                PoseStack poseStack,
                LocalPlayer player,
                HumanoidArm arm,
                ItemStack itemInHand,
                float partialTick,
                float equipProcess,
                float swingProcess
            ) {
                // Charging animation poseStack, actual spaghetti I will not be labeling
                if (arm == player.getMainArm() && player.isUsingItem()) {
                    float FroggyAppleCrumbleThumpkin = Math.min((player.getUseItem().getUseDuration(player) - player.getUseItemRemainingTicks() + partialTick) / getMaxCharge(), 1.0f);
                    poseStack.translate(0.4f, -0.34, -0.64f);
                    poseStack.mulPose(Axis.XP.rotationDegrees(-30.0F));
                    poseStack.mulPose(Axis.XP.rotationDegrees(35.0F * FroggyAppleCrumbleThumpkin));
                    poseStack.translate(0.0f, 0.1f * FroggyAppleCrumbleThumpkin, 0.1f * FroggyAppleCrumbleThumpkin);

                    if (FroggyAppleCrumbleThumpkin >= 1.0f) {
                        poseStack.translate(
                            Mth.sin((player.tickCount + partialTick) * 0.85f) * 0.005f,
                            Mth.sin((player.tickCount + partialTick) * 0.55f) * 0.009f,
                            0.000f
                        );
                    }
                    return true;
                }
                return false;
            }
        };
    }

}
