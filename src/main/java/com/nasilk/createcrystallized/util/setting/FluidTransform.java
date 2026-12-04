package com.nasilk.createcrystallized.util.setting;

import com.nasilk.createcrystallized.util.type.FluidTransformTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

public record FluidTransform(
    FluidTransformCondition condition,
    Supplier<Block> transformBlock,
    Optional<Supplier<SimpleParticleType>> transformParticle,
    Optional<Supplier<SoundEvent>> transformSound,
    boolean chainCatalyzes,
    String advancementID
) {
    @FunctionalInterface
    public interface FluidTransformCondition {
        boolean test(Context context);
    }

    public record Context(ServerLevel level, BlockPos pos, FluidState state, FluidTransformTrigger trigger, BlockPos eventPos, int value) {}

    /// Helper(s)
    public static boolean isAdjacentTo(Context context, Set<Supplier<Block>> adjacentBlocks) {
        if (context.trigger != FluidTransformTrigger.RANDOM_TICK) return false;
        ServerLevel level = context.level;
        if (level.getRandom().nextFloat() < 0.25f) return false;
        for (Direction direction : Direction.values()) {
            BlockState adjacentState = context.level.getBlockState(context.pos.relative(direction));
            for (Supplier<Block> block : adjacentBlocks) if (adjacentState.is(block.get())) return true;
        }
        return false;
    }
}
