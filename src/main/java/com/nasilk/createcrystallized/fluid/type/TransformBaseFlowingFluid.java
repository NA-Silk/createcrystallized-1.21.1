package com.nasilk.createcrystallized.fluid.type;

import com.nasilk.createcrystallized.event.TaskEventScheduler;
import com.nasilk.createcrystallized.fluid.transform.FluidTransform;
import com.nasilk.createcrystallized.util.helper.AdvancementHelper;
import com.nasilk.createcrystallized.fluid.transform.FluidTransformTrigger;
import com.simibubi.create.foundation.utility.BlockHelper;
import dev.eriksonn.aeronautics.index.AeroTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import java.util.List;

public abstract class TransformBaseFlowingFluid extends BaseFlowingFluid {
    private final List<FluidTransform> transformations;
    private static final Direction[] DIRECTIONS = Direction.values();

    protected TransformBaseFlowingFluid(Properties properties, List<FluidTransform> transformations) {
        super(properties);
        this.transformations = List.copyOf(transformations);
    }

    // BEHAVIOR OVERRIDES
    @Override
    protected boolean isRandomlyTicking() {
        return true;
    }

    @Override
    public void randomTick(Level level, BlockPos pos, FluidState state, RandomSource random) {
        super.randomTick(level, pos, state, random);
        if (level instanceof ServerLevel serverLevel) {
            tryTransform(new FluidTransform.Context(
                serverLevel, pos, state, FluidTransformTrigger.RANDOM_TICK, pos, 0
            ));
        }
    }

    // TOOLS
    public void tryTransform(FluidTransform.Context context) {
        // Loop through settings
        for (FluidTransform transformation : this.transformations) {
            // Check transformation conditions
            if (transformation.condition().test(context)) {
                performTransformation(context.level(), context.pos(), transformation);
                return;
            }
        }
    }

    private void performTransformation(ServerLevel level, BlockPos pos, FluidTransform transformation) {
        // Verify current state
        FluidState currentState = level.getFluidState(pos);
        if (!currentState.is(this) || !currentState.isSource()) return;

        // Transform block
        level.setBlockAndUpdate(pos, transformation.transformBlock().get().defaultBlockState());

        // Break cast blocks (Levitite consistency)
        CAST:
        for (Direction castDirection : DIRECTIONS) {
            // Get cast block and validate tag
            BlockPos castPos = pos.relative(castDirection);
            if (!level.getBlockState(castPos).is(AeroTags.BlockTags.LEVITITE_BREAKABLE)) continue;

            // Skip current iteration if fluid would flow
            for (Direction freeFluidPos : DIRECTIONS) {
                if (level.getFluidState(castPos.relative(freeFluidPos)).is(this)) continue CAST;
            }

            // Break cast block
            BlockHelper.destroyBlock(level, castPos, 1.0f);
        }

        // Play effects
        transformation.transformParticle().ifPresent(
            particle -> level.sendParticles(
                particle.get(),
                pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d, 8,
                0.5d,0.5d,0.5d,0.5d
            )
        );
        transformation.transformSound().ifPresent(
            sound -> level.playSound(
                null, pos,
                sound.get(), SoundSource.BLOCKS,
                1.0f, 1.0f
            )
        );

        // Tell nearby same-type fluids to begin catalyzing
        if (transformation.chainCatalyzes()) {
            for (Direction direction : DIRECTIONS) {
                BlockPos targetPos = pos.relative(direction);
                FluidState targetState = level.getFluidState(targetPos);

                // Check if the nearby fluid is valid and apply catalysis on a later tick
                if (!targetState.isEmpty() && targetState.isSource() && targetState.is(this)) {
                    TaskEventScheduler.schedule(
                        level.getServer(),
                        level.random.nextInt(20,200),
                        () -> {
                            if (level.isLoaded(targetPos)) {
                                performTransformation(level, targetPos, transformation);
                                AdvancementHelper.hitEmWithTheOlSwitcheroo(level, targetPos, transformation.advancementID());
                            }
                        }
                    );
                }
            }
        }
    }

    // INNER CLASSES
    public static class Flowing extends TransformBaseFlowingFluid {
        public Flowing(Properties properties, List<FluidTransform> transformations) { super(properties, transformations); }
        @Override public boolean isSource(FluidState state) { return false; }
        @Override public int getAmount(FluidState state) { return state.getValue(LEVEL); }
        @Override protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }
    }

    public static class Source extends TransformBaseFlowingFluid {
        public Source(Properties properties, List<FluidTransform> transformations) { super(properties, transformations); }
        @Override public boolean isSource(FluidState state) { return true; }
        @Override public int getAmount(FluidState state) { return 8; }
    }
}
