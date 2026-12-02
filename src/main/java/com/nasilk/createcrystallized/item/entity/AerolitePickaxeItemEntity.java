package com.nasilk.createcrystallized.item.entity;

import com.nasilk.createcrystallized.block.ModBlocks;
import com.nasilk.createcrystallized.block.custom.AerolitePickaxeBlock;
import com.nasilk.createcrystallized.block.entity.AerolitePickaxeBlockEntity;
import com.nasilk.createcrystallized.item.ModItemEntities;
import com.nasilk.createcrystallized.item.ModItems;
import com.nasilk.createcrystallized.item.custom.AerolitePickaxeItem;
import com.nasilk.createcrystallized.util.helper.AdvancementHelper;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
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
import org.joml.Vector3f;

public class AerolitePickaxeItemEntity extends AbstractArrow {
    private Vector3f previousVelocity;


    /// CONSTRUCTORS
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


    /// HIT
    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(this.level() instanceof ServerLevel level)) return;
        level.broadcastEntityEvent(this, (byte) 3); // Triggers handleEntityEvent() on client
    }

    // Drop the ᕮ◉ ͜つ◉ᕭ
    private void drop() {
        // this.getPickupItem().hurtAndBreak(3, (ServerLevel) this.level(), null, item -> {}); // We already do this in the item class
        // I ran out of fucking redbull at this part
        this.level().addFreshEntity(
            new ItemEntity(
                this.level(),
                this.getX(), this.getY(), this.getZ(),
                this.getPickupItem()
            )
        );
        this.discard();
    }


    /// BLOCK HIT
    @Override
    protected void onHitBlock(BlockHitResult result) {
        if (!(this.level() instanceof ServerLevel level)) return;

        // Get hit position
        Vec3 hitPosition = result.getLocation(); // Local collision position

        // On-hit sound
        level.playSound(
            null,
            hitPosition.x, hitPosition.y, hitPosition.z,
            SoundEvents.MACE_SMASH_AIR, SoundSource.BLOCKS,
            0.6f, 2.0f
        );

        // Get local direction and roll
        Vec3 projectilePosition = this.position(); // Global projectile position
        Vector3f localUp = new Vector3f(0, 1, 0); // Global up axis
        SubLevel subLevel = Sable.HELPER.getContaining(level, hitPosition);
        if (subLevel != null) {
            projectilePosition = subLevel.logicalPose().transformPositionInverse(projectilePosition); // Local projectile position
            subLevel.logicalPose().orientation().transformInverseUnit(localUp); // Local up axis
        }
        Vec3 projectileDirection = hitPosition.subtract(projectilePosition); // Local (relative) direction
        localUp.normalize();

        // Get and validate face
        Direction face = result.getDirection();
        BlockPos supportPos = result.getBlockPos();
        BlockState supportState = level.getBlockState(supportPos);
        if (!supportState.isFaceSturdy(level, supportPos, face)) {
            this.drop();
            return;
        }

        // Get normalized direction
        Vector3f direction = (projectileDirection.lengthSqr() > 1e-7d) ? // Local (relative) direction
            projectileDirection.toVector3f().normalize() : // Normalized projectileDirection
            face.step().negate(); // Default

        // Get and validate relative placement position
        BlockPos bePos = supportPos.relative(face); // Global placement position
        if (!level.isLoaded(bePos) || !level.getBlockState(bePos).canBeReplaced()) {
            this.drop();
            return;
        }
        Vector3f position = hitPosition.subtract(bePos.getX(), bePos.getY(), bePos.getZ()).toVector3f(); // Local (relative) placement position

        // Drop dat hoe (pickaxe)
        BlockState state = ModBlocks.AEROLITE_PICKAXE.get()
            .defaultBlockState()
            .setValue(AerolitePickaxeBlock.FACING, face);
        if (!level.setBlock(bePos, state, Block.UPDATE_ALL)) {
            this.drop();
            return;
        }

        // Tell the entity he's the father
        if (!(level.getBlockEntity(bePos) instanceof AerolitePickaxeBlockEntity be)) {
            this.drop();
            return;
        }
        be.setStack(this.getPickupItem().copy());
        be.setPosition(position);
        be.setDirection(direction);
        be.setLocalUp(localUp);
        be.updateOrientation();
        be.setChanged();
        level.sendBlockUpdated(bePos, state, state, Block.UPDATE_ALL);
        this.discard();
    }


    /// ENTITY HIT
    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!(this.level() instanceof ServerLevel level)) return;

        // Violence
        boolean isPhantom = result.getEntity() instanceof Phantom;
        result.getEntity().hurt(
            this.damageSources().thrown(this, this.getOwner()),
            isPhantom ? 20.0f : 7.0f //Additional Racism
        );

        // Handle awarding "Break the Ballot" advancement
        if (isPhantom && this.getOwner() instanceof Player player) {
            AdvancementHelper.yoinkerSploinker(player, "break_the_ballot");
        }

        // Literally the dumbest line of code I have ever written
        Vec3 hitPosition = result.getLocation();
        level.playSound(
            null,
            hitPosition.x, hitPosition.y, hitPosition.z,
            isPhantom ? SoundEvents.ANVIL_LAND : SoundEvents.HEAVY_CORE_BREAK, SoundSource.BLOCKS,
            isPhantom ? 3.0f                   : 1.0f, // Funny volume
            isPhantom ? 0.1f                   : 1.0f  // Funny pitch
        );

        // Cease
        this.drop();
    }


    /// RENDERING
    // Having to reinvent interpolated because Sable has one tiny lil baby lil stupid bug in it
    public Vector3f getPreviousVelocity() {
        return this.previousVelocity != null ? new Vector3f(this.previousVelocity) : this.getVelocity();
    }

    public Vector3f getVelocity() {
        return this.getDeltaMovement().toVector3f();
    }

    // Used with the above for the thrown item rendering to look s m o o t h
    @Override
    public void tick() {
        if (this.level().isClientSide) this.previousVelocity = this.getVelocity();
        super.tick();
    }


    /// RANGE
    @Override
    protected double getDefaultGravity() {
        return 4.0d * super.getDefaultGravity();
    }


    /// PARTICLES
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
