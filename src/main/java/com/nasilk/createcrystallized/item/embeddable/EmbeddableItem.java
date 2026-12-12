package com.nasilk.createcrystallized.item.embeddable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.ItemAbility;

// Charge with right click -> release right click -> embed as an entity into a block -> if on sublevel, apply drag at pos
public abstract class EmbeddableItem<IE extends EmbeddableItemEntity<?>> extends DiggerItem implements ProjectileItem {
    abstract public int getMaxCharge();

    public EmbeddableItem(Tier tier, TagKey<Block> blocks, Item.Properties properties) {
        super(tier, blocks, properties);
    }

    // EXAMPLE
//    public PickaxeItem(Tier tier, Item.Properties properties) {
//        super(tier, BlockTags.MINEABLE_WITH_PICKAXE, properties);
//    }

    @Override
    abstract public boolean canPerformAction(ItemStack stack, ItemAbility itemAbility);

    // EXAMPLE
//    public boolean canPerformAction(ItemStack stack, ItemAbility itemAbility) {
//        return ItemAbilities.DEFAULT_PICKAXE_ACTIONS.contains(itemAbility);
//    }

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
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (entity instanceof Player player) {
            int charge = Math.min(this.getMaxCharge(), getUseDuration(stack, entity) - timeLeft);
            if (level.isClientSide || charge < 30) return;

            // Get stack in current hand
            InteractionHand hand = player.getUsedItemHand();
            ItemStack heldStack = player.getItemInHand(hand);
            if (heldStack.isEmpty()) return;

            // Decrease item health
            heldStack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);

            // Create entity
            IE itemEntity = getItemEntity(level, player, heldStack.copyWithCount(1));
            itemEntity.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, 1.0f, 0.5f);
            itemEntity.pickup = AbstractArrow.Pickup.DISALLOWED;

            // Play effects
            if (level.addFreshEntity(itemEntity)) {
                player.getCooldowns().addCooldown(this, charge / 2);
                player.swing(InteractionHand.MAIN_HAND);
                heldStack.shrink(1);

                if (!(level instanceof ServerLevel serverLevel)) return;
                BlockPos pos = player.blockPosition();
                serverLevel.sendParticles(
                    this.getReleaseParticle(),
                    pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d, 8,
                    0.5d, 0.5d, 0.5d, 0.5d
                );
                serverLevel.playSound(
                    null,
                    pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d,
                    this.getReleaseSound(), SoundSource.PLAYERS,
                    0.6f, 1.0f
                );
            }
        }
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        IE itemEntity = getItemEntity(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1));
        itemEntity.pickup = AbstractArrow.Pickup.DISALLOWED;
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                this.getReleaseParticle(),
                pos.x() + 0.5d, pos.y() + 0.5d, pos.z() + 0.5d, 8,
                0.5d, 0.5d, 0.5d, 0.5d
            );
            serverLevel.playSound(
                null,
                pos.x() + 0.5d, pos.y() + 0.5d, pos.z() + 0.5d,
                this.getReleaseSound(), SoundSource.PLAYERS,
                0.6f, 1.0f
            );
        }
        return itemEntity;
    }

    abstract protected <T extends ParticleOptions> T getReleaseParticle();
    abstract protected SoundEvent getReleaseSound();

    abstract protected IE getItemEntity(Level level, LivingEntity shooter, ItemStack stack);
    abstract protected IE getItemEntity(Level level, double x, double y, double z, ItemStack stack);

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingTicks) {
        if (level.isClientSide) return;
        if (getUseDuration(stack, entity) - remainingTicks == this.getMaxCharge()) {
            level.playSound(
                null,
                entity.blockPosition(),
                this.getUseSound(), SoundSource.PLAYERS,
                1.0f, 1.0f
            );
        }
    }

    abstract protected SoundEvent getUseSound();
}
