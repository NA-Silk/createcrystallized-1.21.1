package com.nasilk.createcrystallized.event;

import com.nasilk.createcrystallized.CreateCrystallized;
import com.nasilk.createcrystallized.fluid.transform.FluidTransform;
import com.nasilk.createcrystallized.fluid.type.TransformBaseFlowingFluid;
import com.nasilk.createcrystallized.fluid.transform.FluidTransformTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.GameEventTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.VanillaGameEvent;
import java.util.function.Predicate;

@EventBusSubscriber(modid = CreateCrystallized.MOD_ID)
public class VibrationEventListener {
    private static final Predicate<BlockState> FLUID_STATE_PREDICATE = blockState -> blockState.getFluidState().getType() instanceof TransformBaseFlowingFluid;
    private static final int MAX_RADIUS = 8;

    @SubscribeEvent
    public static void onVanillaGameEvent(VanillaGameEvent event) {
        // Skip off-thread worldgen events
        if (event.getLevel() instanceof ServerLevel level) {
            if (!level.getServer().isSameThread()) return;

            // Get the value from the Holder<GameEvent>
            Holder<GameEvent> gameEvent = event.getVanillaEvent();

            // Blacklist of unaccepted sounds, more robust than the previous frequency system
            if (
                !gameEvent.is(GameEventTags.VIBRATIONS) ||
                GameEvent.STEP.is(gameEvent) ||
                GameEvent.SWIM.is(gameEvent) ||
                GameEvent.FLAP.is(gameEvent) ||
                GameEvent.SPLASH.is(gameEvent) ||
                GameEvent.HIT_GROUND.is(gameEvent) ||
                GameEvent.ITEM_INTERACT_FINISH.is(gameEvent) ||
                GameEvent.ENTITY_ACTION.is(gameEvent) ||
                GameEvent.ENTITY_MOUNT.is(gameEvent) ||
                GameEvent.ENTITY_DISMOUNT.is(gameEvent) ||
                GameEvent.BLOCK_PLACE.is(gameEvent) ||
                GameEvent.FLUID_PLACE.is(gameEvent) ||
                GameEvent.FLUID_PICKUP.is(gameEvent) ||
                GameEvent.ENTITY_PLACE.is(gameEvent) ||
                GameEvent.BLOCK_DESTROY.is(gameEvent) ||
                GameEvent.ELYTRA_GLIDE.is(gameEvent)
            ) return;

            // Get vibration frequency
            int frequency = VibrationSystem.getGameEventFrequency(gameEvent);

            vibrationEventLevel(level, BlockPos.containing(event.getEventPosition()), frequency
            );
        }
    }

    private static void vibrationEventLevel(ServerLevel level, BlockPos vibrationPos, int frequency) {
        // Iterate over sections to find fluids
        boolean hasFluid = false;
        for (BlockPos sectionPos : BlockPos.betweenClosed(
            (vibrationPos.getX() - MAX_RADIUS) >> 4, (vibrationPos.getY() - MAX_RADIUS) >> 4, (vibrationPos.getZ() - MAX_RADIUS) >> 4,
            (vibrationPos.getX() + MAX_RADIUS) >> 4, (vibrationPos.getY() + MAX_RADIUS) >> 4, (vibrationPos.getZ() + MAX_RADIUS) >> 4
        )) {
            // Get chunk
            LevelChunk chunk = level.getChunkSource().getChunkNow(sectionPos.getX(), sectionPos.getZ());
            if (chunk == null) continue;

            // Get section
            int sectionY = sectionPos.getY();
            if (sectionY < level.getMinSection() || sectionY >= level.getMaxSection()) continue;
            LevelChunkSection section = chunk.getSections()[chunk.getSectionIndexFromSectionY(sectionY)];
            if (section == null) continue;

            // Confirm fluids
            if (section.maybeHas(FLUID_STATE_PREDICATE)) {
                hasFluid = true;
                break;
            }
        }

        // Run fluidState checks if correct fluids are found
        if (hasFluid) vibrationEventSection(level, vibrationPos, frequency);
    }

    private static void vibrationEventSection(ServerLevel level, BlockPos vibrationPos, int frequency) {
        // Iterate over blocks
        for (BlockPos pos : BlockPos.betweenClosed(
            vibrationPos.offset(-MAX_RADIUS, -MAX_RADIUS, -MAX_RADIUS),
            vibrationPos.offset(MAX_RADIUS, MAX_RADIUS, MAX_RADIUS)
        )) {
            // Get fluid state and run vibration logic
            FluidState state = level.getFluidState(pos);
            if (state.getType() instanceof TransformBaseFlowingFluid fluid) {

                // Try transformations for current TransformBaseFlowingFluid fluid
                fluid.tryTransform(new FluidTransform.Context(
                    level, pos, state, FluidTransformTrigger.VIBRATION, vibrationPos, frequency
                ));
            }
        }
    }
}
