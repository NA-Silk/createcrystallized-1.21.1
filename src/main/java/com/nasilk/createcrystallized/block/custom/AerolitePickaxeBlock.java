package com.nasilk.createcrystallized.block.custom;

import com.mojang.serialization.MapCodec;
import com.nasilk.createcrystallized.block.ModBlockEntities;
import com.nasilk.createcrystallized.block.entity.AerolitePickaxeBlockEntity;
import com.nasilk.createcrystallized.item.embeddable.EmbeddableBlock;
import com.nasilk.createcrystallized.item.entity.AerolitePickaxeItemEntity;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class AerolitePickaxeBlock extends EmbeddableBlock<AerolitePickaxeBlockEntity, AerolitePickaxeItemEntity> {
    public AerolitePickaxeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<AerolitePickaxeBlockEntity> getBlockEntityClass() {
        return AerolitePickaxeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AerolitePickaxeBlockEntity> getBlockEntityType() {
        return ModBlockEntities.AEROLITE_PICKAXE.get();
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
    protected AerolitePickaxeItemEntity getItemEntity(Level level, double x, double y, double z, ItemStack stack) {
        return new AerolitePickaxeItemEntity(level, x, y, z, stack);
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return simpleCodec(AerolitePickaxeBlock::new);
    }
}
