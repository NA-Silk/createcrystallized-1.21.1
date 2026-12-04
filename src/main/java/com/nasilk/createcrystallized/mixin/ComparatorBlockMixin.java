package com.nasilk.createcrystallized.mixin;

import com.nasilk.createcrystallized.block.ModBlocks;
import com.nasilk.createcrystallized.block.custom.DensiteBlock;
import com.nasilk.createcrystallized.block.custom.UmberDensiteBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ComparatorBlock.class)
public class ComparatorBlockMixin {
    @Inject(method = "getInputSignal", at = @At("HEAD"), cancellable = true)
    private void getInputSignalMixin(Level level, BlockPos pos, BlockState state, CallbackInfoReturnable<Integer> cir) {
        BlockPos facePos = pos.relative(state.getValue(BlockStateProperties.HORIZONTAL_FACING));
        BlockState faceState = level.getBlockState(facePos);
        if (ModBlocks.DENSITE_BLOCK.has(faceState))
            cir.setReturnValue(faceState.getValue(DensiteBlock.POWER));
        if (ModBlocks.UMBER_DENSITE_BLOCK.has(faceState))
            cir.setReturnValue(faceState.getValue(UmberDensiteBlock.POWER)); //I should add more densite versions so we can have a 100 line page of if statements

    }
}
