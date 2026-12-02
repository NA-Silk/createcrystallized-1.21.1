package com.nasilk.createcrystallized.item.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nasilk.createcrystallized.item.entity.AerolitePickaxeItemEntity;
import com.nasilk.createcrystallized.util.api.IHaveClientItemExtensions;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.joml.Vector3f;

// Charge with right click -> release right click -> embed as an entity into a block -> if on sublevel, apply drag at pos
public class AerolitePickaxeItem extends PickaxeItem implements ProjectileItem, IHaveClientItemExtensions {
    public static final int MAX_CHARGE = 30;
    public static final DustParticleOptions DUST = new DustParticleOptions(new Vector3f(0.55f, 0.65f, 0.85f),1.2f);

    public AerolitePickaxeItem(Tier tier, Properties properties) {
        super(tier, properties);
        DispenserBlock.registerProjectileBehavior(this); // I thought this would be funny
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND) player.startUsingItem(hand);
        return super.use(level, player, hand);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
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
                    float FroggyAppleCrumbleThumpkin = Math.min((player.getUseItem().getUseDuration(player) - player.getUseItemRemainingTicks() + partialTick) / MAX_CHARGE, 1.0f);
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

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (entity instanceof Player player) {
            int charge = Math.min(MAX_CHARGE, getUseDuration(stack, entity) - timeLeft);
            if (level.isClientSide || charge < 30) return;

            // Get stack in current hand
            InteractionHand hand = player.getUsedItemHand();
            ItemStack heldStack = player.getItemInHand(hand);
            if (heldStack.isEmpty()) return;

            // Decrease item health
            heldStack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);

            // Create entity
            AerolitePickaxeItemEntity pickaxe = new AerolitePickaxeItemEntity(level, player, heldStack.copyWithCount(1));
            pickaxe.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, 1.0f, 0.5f);
            pickaxe.pickup = AbstractArrow.Pickup.DISALLOWED;

            // Play effects
            if (level.addFreshEntity(pickaxe)) {
                player.getCooldowns().addCooldown(this, charge / 2);
                player.swing(InteractionHand.MAIN_HAND);
                heldStack.shrink(1);

                if (!(level instanceof ServerLevel serverLevel)) return;
                BlockPos pos = player.blockPosition();
                serverLevel.sendParticles(
                    ParticleTypes.CLOUD,
                    pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d, 8,
                    0.5d, 0.5d, 0.5d, 0.5d
                );
                serverLevel.playSound(
                    null,
                    pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d,
                    SoundEvents.BREEZE_SHOOT, SoundSource.PLAYERS,
                    0.6f, 1.0f
                );
            }
        }
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        AerolitePickaxeItemEntity pickaxe = new AerolitePickaxeItemEntity(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1));
        pickaxe.pickup = AbstractArrow.Pickup.DISALLOWED;
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                ParticleTypes.CLOUD,
                pos.x() + 0.5d, pos.y() + 0.5d, pos.z() + 0.5d, 8,
                0.5d, 0.5d, 0.5d, 0.5d
            );
            serverLevel.playSound(
                null,
                pos.x() + 0.5d, pos.y() + 0.5d, pos.z() + 0.5d,
                SoundEvents.BREEZE_SHOOT, SoundSource.PLAYERS,
                0.6f, 1.0f
            );
        }
        return pickaxe;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingTicks) {
        if (level.isClientSide) return;
        if (getUseDuration(stack, entity) - remainingTicks == MAX_CHARGE) {
            level.playSound(
                null,
                entity.blockPosition(),
                SoundEvents.BREEZE_LAND, SoundSource.PLAYERS,
                1.0f, 1.0f
            );
        }
    }
}
