package com.nasilk.createcrystallized.mixin;

import com.nasilk.createcrystallized.fluid.ModFluids;
import com.nasilk.createcrystallized.fluid.type.TransformBaseFlowingFluid;
import com.nasilk.createcrystallized.fluid.transform.FluidTransform;
import com.nasilk.createcrystallized.fluid.transform.FluidTransformTrigger;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.*;

@Mixin(AirCurrent.class)
public class AirCurrentFluidTransformationMixin {
    // Air currents remember Propulsite Suspension now
    @Unique private final Set<BlockPos> cc$propulsiteFlurryPositions = new HashSet<>();

    // Get fields from AirCurrent
    @Shadow @Final public IAirCurrentSource source;
    @Shadow public AABB bounds;
    @Shadow public Direction direction;

    @Inject(method = "findEntities", at = @At("HEAD"))
    private void findFluids(CallbackInfo ci) {
        // Clear old set
        cc$propulsiteFlurryPositions.clear();

        // Validate air current
        if (source.isSourceRemoved() || direction == null || Math.abs(source.getSpeed()) < 1e-4f) return;
        if (!(source.getAirCurrentWorld() instanceof ServerLevel level)) return;

        // Add matching fluid sources within bounds to positions set
        BlockPos.betweenClosedStream(bounds).forEach(pos -> {
            FluidState fluidState = level.getFluidState(pos);
            if (fluidState.isSource() &&
                ModFluids.PROPULSITE_FLURRY.get().isSame(fluidState.getType())
            ) cc$propulsiteFlurryPositions.add(pos.immutable());
        });
    }

    @Inject(method = "tickAffectedEntities", at = @At("TAIL"))
    private void tickAffectedFluids(Level world, CallbackInfo ci) {
        // Validate air current
        if (source.isSourceRemoved() || direction == null) return;
        float speed = Math.abs(source.getSpeed());
        if (speed < 1e-4f) return;
        if (!(world instanceof ServerLevel level)) return;

        // Iterate over fluid positions
        Iterator<BlockPos> iterator = cc$propulsiteFlurryPositions.iterator();
        while (iterator.hasNext()) {
            BlockPos pos = iterator.next();

            // Validate bounds
            if (!level.isLoaded(pos) || !bounds.intersects(new AABB(pos))) {
                iterator.remove();
                continue;
            }

            // Validate state
            FluidState state = level.getFluidState(pos);
            Fluid type = state.getType();
            if (!ModFluids.PROPULSITE_FLURRY.get().isSame(type)) {
                iterator.remove();
                continue;
            }

            // Trigger fluid transform context
            if (type instanceof TransformBaseFlowingFluid fluid) {
                // Try transformations for current TransformBaseFlowingFluid fluid
                fluid.tryTransform(new FluidTransform.Context(
                    level, pos, state, FluidTransformTrigger.AIR_CURRENT, source.getAirCurrentPos(), speed
                ));
            } else {
                iterator.remove();
            }
        }
    }
}
