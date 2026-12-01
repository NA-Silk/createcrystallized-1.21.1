package com.nasilk.createcrystallized.item.embeddable;

import com.nasilk.createcrystallized.block.ModBlocks;
import com.nasilk.createcrystallized.block.custom.AerolitePickaxeBlock;
import com.nasilk.createcrystallized.block.entity.AerolitePickaxeBlockEntity;
import com.nasilk.createcrystallized.item.custom.AerolitePickaxeItem;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;

public abstract class EmbeddableItemEntity extends AbstractArrow {
    protected EmbeddableItemEntity(EntityType<? extends EmbeddableItemEntity> entityType, Level level) {
        super(entityType, level);
    }

    // HIT
    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(this.level() instanceof ServerLevel level)) return;
        level.broadcastEntityEvent(this, (byte) 3); // Triggers handleEntityEvent() on client
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        //super.onHitBlock(result);
        if (!(this.level() instanceof ServerLevel level)) return;
        this.setSoundEvent(this.getDefaultHitGroundSoundEvent()); // Don't use the arrow noise that the superclass forces here

        // Get hit position
        Vector3d hitPosition = JOMLConversion.toJOML(result.getLocation());

        // Get local hit direction
        Vector3d iePosition = JOMLConversion.toJOML(this.position());
        SubLevel subLevel = Sable.HELPER.getContaining(level, result.getLocation());
        if (subLevel != null) subLevel.logicalPose().transformPositionInverse(iePosition);
        Vector3d hitDirection = new Vector3d(hitPosition).sub(iePosition);

        // Get normal
        Direction face = result.getDirection();
        Vector3d normal = (hitDirection.lengthSquared() > 1e-7d) ?
                hitDirection.normalize().negate() : // Opposite of hitDirection
                JOMLConversion.toJOML(Vec3.atLowerCornerOf(face.getNormal())); // Default

        // Get relative attachment position
        BlockPos bePosition = result.getBlockPos().relative(face);
        if (!level.isLoaded(bePosition) || !level.getBlockState(bePosition).canBeReplaced()) {
            returnToSender();
            return;
        }
        Vector3d beRelPosition = new Vector3d(hitPosition).sub(JOMLConversion.toJOML(Vec3.atLowerCornerOf(bePosition)));

        // Drop dat hoe (pickaxe)
        BlockState state = ModBlocks.AEROLITE_PICKAXE.get()
                .defaultBlockState()
                .setValue(AerolitePickaxeBlock.FACING, face);
        if (!level.setBlock(bePosition, state, Block.UPDATE_ALL)) {
            returnToSender();
            return;
        }

        // Tell the entity he's the father
        if (!(level.getBlockEntity(bePosition) instanceof AerolitePickaxeBlockEntity be)) {
            returnToSender();
            return;
        }
        be.setStack(this.getPickupItem());
        be.setRelPosition(beRelPosition);
        be.setDirection(normal);
        be.setChanged();
        level.sendBlockUpdated(bePosition, state, state, Block.UPDATE_ALL);
        this.discard();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!this.level().isClientSide) result.getEntity().hurt(this.damageSources().thrown(this, this.getOwner()), 5.0f);
        returnToSender();
    }

    private void returnToSender() {
        if (!(this.getOwner() instanceof Player player)) return;
        player.getInventory().add(this.getPickupItem());
        player.getCooldowns().addCooldown(this.getPickupItem().getItem(), AerolitePickaxeItem.MAX_CHARGE / 2);
        this.discard();
    }


    // PARTICLES
    /**
     * Handles a client entity event received from a {@link net.minecraft.network.protocol.game.ClientboundEntityEventPacket}.
     */
    @Override
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            for (int i = 0; i < 8; i++)
                this.level().addParticle(
                        AerolitePickaxeItem.DUST,
                        nextPos(this.getX()), nextPos(this.getY()), nextPos(this.getZ()),
                        0.4d, 0.4d, 0.4d
                );
        } else super.handleEntityEvent(id);
    }

    private double nextPos(double a) {
        return a + getRandom().nextDouble() - 0.5d;
    }

}
