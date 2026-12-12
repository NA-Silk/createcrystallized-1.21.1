package com.nasilk.createcrystallized.item.entity;

import com.nasilk.createcrystallized.block.ModBlocks;
import com.nasilk.createcrystallized.block.custom.AerolitePickaxeBlock;
import com.nasilk.createcrystallized.item.ModItemEntities;
import com.nasilk.createcrystallized.item.ModItems;
import com.nasilk.createcrystallized.item.embeddable.EmbeddableItemEntity;
import com.nasilk.createcrystallized.util.helper.AdvancementHelper;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class AerolitePickaxeItemEntity extends EmbeddableItemEntity<AerolitePickaxeBlock> {
    public AerolitePickaxeItemEntity(EntityType<? extends EmbeddableItemEntity> entityType, Level level) {
        super(entityType, level);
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

    @Override
    protected SoundEvent getHitBlockSound() {
        return SoundEvents.MACE_SMASH_AIR;
    }

    @Override
    protected Block getBlock() {
        return ModBlocks.AEROLITE_PICKAXE.get();
    }

    @Override
    protected DustParticleOptions getDust() {
        return new DustParticleOptions(new Vector3f(0.55f, 0.65f, 0.85f),1.2f);
    }

    /// HIT
    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(this.level() instanceof ServerLevel level)) return;
        level.broadcastEntityEvent(this, (byte) 3); // Triggers handleEntityEvent() on client
    }

    /// ENTITY HIT
    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!(this.level() instanceof ServerLevel level)) return;

        // Violence
        boolean imgonna = result.getEntity() instanceof Phantom;
        result.getEntity().hurt(
            this.damageSources().thrown(this, this.getOwner()),
            imgonna ? 20.0f : 7.0f // Additional Racism
        );

        // Handle awarding "Break the Ballot" advancement
        if (imgonna && this.getOwner() instanceof Player player) {
            AdvancementHelper.yoinkerSploinker(player, "break_the_ballot");
        }

        // Literally the dumbest line of code I have ever written
        Vec3 hitPosition = result.getLocation();
        level.playSound(
            null,
            hitPosition.x, hitPosition.y, hitPosition.z,
            imgonna ? SoundEvents.ANVIL_LAND : SoundEvents.HEAVY_CORE_BREAK, SoundSource.BLOCKS,
            imgonna ? 3.0f                   : 1.0f, // Funny volume
            imgonna ? 0.1f                   : 1.0f  // Funny pitch
        );

        // Cease
        this.drop();
    }

    /// RANGE
    @Override
    protected double getDefaultGravity() {
        return 4.0d * super.getDefaultGravity();
    }
}
