package com.nasilk.createcrystallized.fluid;

import com.nasilk.createcrystallized.block.ModBlocks;
import com.nasilk.createcrystallized.common.ModParticleTypes;
import com.nasilk.createcrystallized.fluid.transform.FluidTransform;
import com.nasilk.createcrystallized.fluid.transform.FluidTransformTrigger;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import java.util.Optional;
import java.util.Set;

@SuppressWarnings("resource")
public final class ModFluidTransforms {
    /// DENSITE EMULSION
    public static final FluidTransform DENSITE_SETTINGS = new FluidTransform(
        context ->
                context.trigger() == FluidTransformTrigger.RANDOM_TICK &&
                context.state().isSource() &&
                FluidTransform.isAdjacentTo(context, Set.of(() -> Blocks.ICE, () -> Blocks.PACKED_ICE, () -> Blocks.FROSTED_ICE)),
        ModBlocks.DENSITE_BLOCK,
        Optional.of(ModParticleTypes.DENSITE_PARTICLES),
        Optional.of(() -> SoundEvents.ENDER_EYE_DEATH),
        true,
        "mass_production"
    );

    public static final FluidTransform UMBER_DENSITE_SETTINGS = new FluidTransform(
        context ->
                context.trigger() == FluidTransformTrigger.RANDOM_TICK &&
                context.state().isSource() &&
                FluidTransform.isAdjacentTo(context, Set.of(() -> Blocks.BLUE_ICE)),
        ModBlocks.UMBER_DENSITE_BLOCK,
        Optional.of(ModParticleTypes.UMBER_DENSITE_PARTICLES),
        Optional.of(() -> SoundEvents.ENDER_EYE_DEATH),
        true,
        "did_you_drop_it_in_dirt"
    );

    /// PROPULSITE FLURRY
    public static final FluidTransform PROPULSITE_SETTINGS = new FluidTransform(
        context ->
                context.trigger() == FluidTransformTrigger.AIR_CURRENT && // Crystalize works on push AND pull, suppose its fine, just something to note.
                context.state().isSource() &&
                context.level().getRandom().nextFloat() < 0.1f &&
                context.value() >= 32 &&
                context.value() <= 257,
        ModBlocks.PROPULSITE_BLOCK,
        Optional.of(ModParticleTypes.PROPULSITE_PARTICLES),
        Optional.of(() -> SoundEvents.GLASS_PLACE),
        true,
        "motion_made_manifest" //FIXME does not pop advancement on innitial crystalize, chain crystalize still pops it
    );

    public static final FluidTransform LAVENDER_PROPULSITE_SETTINGS = new FluidTransform(
        context ->
                context.trigger() == FluidTransformTrigger.AIR_CURRENT &&
                context.state().isSource() &&
                context.level().getRandom().nextFloat() < 0.1f &&
                context.value() >= 258, //
            ModBlocks.LAVENDER_PROPULSITE_BLOCK,
        Optional.of(ModParticleTypes.LAVENDER_PROPULSITE_PARTICLES),
        Optional.of(() -> SoundEvents.GLASS_PLACE),
        true,
        "motion_made_mauve" //FIXME does not pop advancement  on innitial crystalize, chain crystalize still pops it
    );

    /// OSCILLITE SUSPENSION
    public static final FluidTransform OSCILLITE_SETTINGS = new FluidTransform(
        context ->
                context.trigger() == FluidTransformTrigger.VIBRATION &&
                context.state().isSource() &&
                context.level().getRandom().nextFloat() < 0.1f &&
                context.pos().closerThan(context.eventPos(), 6.0 + 0.5d) &&
                context.value() >= 10,
        ModBlocks.OSCILLITE_BLOCK,
        Optional.of(() -> ParticleTypes.SCULK_SOUL),
        Optional.of(() -> SoundEvents.GLASS_PLACE),
        true,
        "a_stable_arrangement"
    );

    public static final FluidTransform AMBER_OSCILLITE_SETTINGS = new FluidTransform(
        context ->
                context.trigger() == FluidTransformTrigger.WARDEN &&
                context.state().isSource(),
        ModBlocks.AMBER_OSCILLITE_BLOCK,
        Optional.of(() -> ParticleTypes.SCULK_SOUL),
        Optional.of(() -> SoundEvents.GLASS_PLACE),
        true,
        "a_change_of_frequency" //FIXME does not pop advancement on innitial crystalize, chain crystalize still pops it
    );
}
