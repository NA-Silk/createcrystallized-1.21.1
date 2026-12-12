package com.nasilk.createcrystallized.block.entity;

import com.nasilk.createcrystallized.item.embeddable.EmbeddableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class AerolitePickaxeBlockEntity extends EmbeddableBlockEntity {
    public AerolitePickaxeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
