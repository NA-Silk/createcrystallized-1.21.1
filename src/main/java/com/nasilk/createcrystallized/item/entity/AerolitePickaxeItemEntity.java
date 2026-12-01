package com.nasilk.createcrystallized.item.entity;

import com.nasilk.createcrystallized.block.ModBlocks;
import com.nasilk.createcrystallized.block.custom.AerolitePickaxeBlock;
import com.nasilk.createcrystallized.block.entity.AerolitePickaxeBlockEntity;
import com.nasilk.createcrystallized.item.ModItemEntities;
import com.nasilk.createcrystallized.item.ModItems;
import com.nasilk.createcrystallized.item.custom.AerolitePickaxeItem;
import com.nasilk.createcrystallized.util.helper.AdvancementHelper;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;

public class AerolitePickaxeItemEntity extends AbstractArrow {
    // CONSTRUCTORS
    public AerolitePickaxeItemEntity(EntityType<AerolitePickaxeItemEntity> type, Level level) {
        super(type, level);
    }

    public AerolitePickaxeItemEntity(Level level, LivingEntity shooter, ItemStack stack) {
        super(ModItemEntities.AEROLITE_PICKAXE.get(), shooter, level, stack, null);
    }

    public AerolitePickaxeItemEntity(Level level, double x, double y, double z, ItemStack stack) {
        super(ModItemEntities.AEROLITE_PICKAXE.get(), x, y, z, level, stack, stack);
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return ModItems.AEROLITE_PICKAXE.get().getDefaultInstance();
    }

    // Block Hit
    @Override
    protected void onHitBlock(BlockHitResult result) {
        if (!(this.level() instanceof ServerLevel level)) return;

        level.broadcastEntityEvent(this, (byte) 3); // Triggers handleEntityEvent() on client

        // On-hit sound
        level.playSound(
            null,
            result.getLocation().x,
            result.getLocation().y,
            result.getLocation().z,
            SoundEvents.MACE_SMASH_AIR,
            SoundSource.BLOCKS,
            0.6F,
            2.0F
        );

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
        be.setNormal(normal);
        be.setChanged();
        level.sendBlockUpdated(bePosition, state, state, Block.UPDATE_ALL);
        this.discard();
    }

    // Entity Hit
    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!(this.level() instanceof ServerLevel level)) return; {

            //Violence
            result.getEntity().hurt(this.damageSources().thrown(this, this.getOwner()),
                result.getEntity() instanceof Phantom ? 20.0f : 7.0f); //Additional Racism

            // Handle Awarding "Break the ballet" Advancement
            if (result.getEntity() instanceof Phantom && this.getOwner() instanceof Player player) {
                AdvancementHelper.yoinkerSploinker(player, "break_the_ballot");
            }

            // Literally the dumbest line of code I have ever written.
            level.playSound(
                null,
                result.getLocation().x,
                result.getLocation().y,
                result.getLocation().z,
                result.getEntity() instanceof Phantom ? SoundEvents.ANVIL_LAND : SoundEvents.HEAVY_CORE_BREAK,
                SoundSource.BLOCKS,
                result.getEntity() instanceof Phantom ? 3.0F : 1.0F,
                result.getEntity() instanceof Phantom ? 0.1F : 1.0F
            );

            // Damage Durability and Drop the ᕮ◉ ͜つ◉ᕭ
            this.getPickupItem().hurtAndBreak(3, (ServerLevel) this.level(), null, item -> {});
            // I ran out of fucking redbull at this part
            this.level().addFreshEntity(
                new ItemEntity(
                    this.level(),
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    this.getPickupItem()
                )
            );
            level.broadcastEntityEvent(this, (byte) 3); // Triggers handleEntityEvent() on client
        }
        this.discard();
    }

    private void returnToSender() {
        if (!(this.getOwner() instanceof Player player)) return;
        player.getInventory().add(this.getPickupItem());
        player.getCooldowns().addCooldown(this.getPickupItem().getItem(), AerolitePickaxeItem.MAX_CHARGE / 2);
        this.discard();
    }

    //Having to reinvent interpolated because Sable has one tiny lil baby lil stupid bug in it
    private Vec3 SMOOTH;
    public Vec3 getPreviousVelocity() {
    return SMOOTH != null ? SMOOTH : getDeltaMovement();}

    // Used with the above for the thrown item rendering to look S m o o t h
    @Override
    public void tick() {
        if (this.level().isClientSide) {
        SMOOTH = this.getDeltaMovement();}
        super.tick();
    }

    // RANGE
    @Override
    protected double getDefaultGravity() {return 4.0d * super.getDefaultGravity();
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
