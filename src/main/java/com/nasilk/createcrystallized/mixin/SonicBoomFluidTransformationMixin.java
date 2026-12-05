package com.nasilk.createcrystallized.mixin;

import com.nasilk.createcrystallized.fluid.type.TransformBaseFlowingFluid;
import com.nasilk.createcrystallized.fluid.transform.FluidTransform;
import com.nasilk.createcrystallized.fluid.transform.FluidTransformTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.warden.SonicBoom;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SonicBoom.class)
public class SonicBoomFluidTransformationMixin {
    @Inject(method = "tick*", at = @At("HEAD"))
    private void sonicBoomMixin(ServerLevel level, Warden owner, long gameTime, CallbackInfo ci) {
        // Target the firing tick the same way as the parent method
        Brain<Warden> brain = owner.getBrain();
        if (!brain.hasMemoryValue(MemoryModuleType.SONIC_BOOM_SOUND_DELAY) && !brain.hasMemoryValue(MemoryModuleType.SONIC_BOOM_SOUND_COOLDOWN)) {
            // Validate target
            LivingEntity target = owner.getTarget();
            if (owner.canTargetEntity(target) && owner.closerThan(target, 15.0d, 20.0d)) {
                // Get beam values
                Vec3 start = owner.position().add(owner.getAttachments().get(EntityAttachment.WARDEN_CHEST, 0, owner.getYRot()));
                Vec3 end = target.getEyePosition();
                Vec3 beam = end.subtract(start);
                if (beam.lengthSqr() < 1e-7d) return;
                Vec3 direction = beam.normalize();

                // Step across beam TODO Use DDA
                int i = Mth.floor(beam.length()) + 7;
                BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
                for (int j = 1; j < i; j++) {
                    Vec3 step = start.add(direction.scale(j));
                    pos.set(step.x, step.y, step.z);

                    // Get fluid state and run hit logic
                    FluidState state = level.getFluidState(pos);
                    if (state.getType() instanceof TransformBaseFlowingFluid fluid) {
                        // Try transformations for current TransformBaseFlowingFluid fluid
                        fluid.tryTransform(new FluidTransform.Context(
                            level, pos, state, FluidTransformTrigger.WARDEN, owner.getOnPos(), 0
                        ));
                        return;
                    }
                }
            }
        }
    }
}
