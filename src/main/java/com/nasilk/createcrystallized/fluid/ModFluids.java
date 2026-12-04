package com.nasilk.createcrystallized.fluid;

import com.nasilk.createcrystallized.CreateCrystallized;
import com.nasilk.createcrystallized.block.ModBlocks;
import com.nasilk.createcrystallized.common.ModParticleTypes;
import com.nasilk.createcrystallized.fluid.flowing.TransformBaseFlowingFluid;
import com.nasilk.createcrystallized.fluid.flowing.UpwardBaseFlowingFluid;
import com.nasilk.createcrystallized.util.setting.FluidTransform;
import com.nasilk.createcrystallized.util.type.FluidTransformTrigger;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.FluidEntry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import org.joml.Vector3f;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class ModFluids {
    private static final CreateRegistrate REGISTRATE = CreateCrystallized.getRegistrate();

    /// VOID SEA SLURRY
    public static final FluidEntry<BaseFlowingFluid.Flowing> VOID_SEA_SLURRY = REGISTRATE.fluid(
        "void_sea_slurry",
        fluidTexture("void_sea_slurry", true),
        fluidTexture("void_sea_slurry", false),
        (properties, stillTexture, flowTexture) ->
            new BaseFluidType(stillTexture, flowTexture, null, 0xE6FFFFFF, new Vector3f(0.20f, 0.086f, 0.322f), properties)
    ).properties(properties ->
        properties.lightLevel(2).viscosity(2500).density(2500).canSwim(false)
    ).fluidProperties(properties ->
        properties.slopeFindDistance(1).levelDecreasePerBlock(1).tickRate(15)
    ).source(
        BaseFlowingFluid.Source::new
    ).block().build().bucket().build().register();

    /// DENSITE EMULSION
    public static final FluidTransform DENSITE_SETTINGS = new FluidTransform(
        context -> FluidTransform.isAdjacentTo(context, Set.of(() -> Blocks.ICE, () -> Blocks.PACKED_ICE, () -> Blocks.FROSTED_ICE)),
        ModBlocks.DENSITE_BLOCK,
        Optional.of(ModParticleTypes.DENSITE_PARTICLES),
        Optional.of(() -> SoundEvents.ENDER_EYE_DEATH),
        true,
        "mass_production"
    );
    public static final FluidTransform UMBER_DENSITE_SETTINGS = new FluidTransform(
        context -> FluidTransform.isAdjacentTo(context, Set.of(() -> Blocks.BLUE_ICE)),
        ModBlocks.UMBER_DENSITE_BLOCK,
        Optional.of(ModParticleTypes.DENSITE_PARTICLES),
        Optional.of(() -> SoundEvents.ENDER_EYE_DEATH),
        true,
        "did_you_drop_it_in_dirt"
    );
    public static final FluidEntry<TransformBaseFlowingFluid.Flowing> DENSITE_EMULSION = REGISTRATE.fluid(
        "densite_emulsion",
        fluidTexture("densite_emulsion", true),
        fluidTexture("densite_emulsion", false),
        (properties, stillTexture, flowTexture) ->
            new BaseFluidType(stillTexture, flowTexture, null, null, new Vector3f(0.141f, 0.0f, 0.259f), properties),
        (properties) -> new TransformBaseFlowingFluid.Flowing(properties, List.of(DENSITE_SETTINGS, UMBER_DENSITE_SETTINGS))
    ).properties(properties ->
        properties.lightLevel(2).viscosity(5000).density(5000).canSwim(false)
            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)
            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
    ).fluidProperties(properties ->
        properties.slopeFindDistance(1).levelDecreasePerBlock(1).tickRate(25)
    ).source(properties ->
        new TransformBaseFlowingFluid.Source(properties, List.of(DENSITE_SETTINGS, UMBER_DENSITE_SETTINGS))
    ).block().build().bucket().build().register();

    /// DRIFT CONDENSATE
    public static final UpwardBaseFlowingFluid.AnimationSettings DRIFT_CONDENSATE_SETTINGS = new UpwardBaseFlowingFluid.AnimationSettings(10,3,1.0f,0.2d,0.4d,0.5d);
    public static final FluidEntry<UpwardBaseFlowingFluid.Flowing> DRIFT_CONDENSATE = REGISTRATE.fluid(
        "drift_condensate",
        fluidTexture("drift_condensate", true),
        fluidTexture("drift_condensate", false),
        (properties, stillTexture, flowTexture) ->
            new BaseFluidType(stillTexture, flowTexture, null, 0xAAFFFFFF, new Vector3f(1.0f, 0.867f, 0.729f), properties),
        (properties) -> new UpwardBaseFlowingFluid.Flowing(properties, DRIFT_CONDENSATE_SETTINGS)
    ).properties(properties ->
        properties.lightLevel(6).viscosity(200).density(-1000).motionScale(0.002d).temperature(250).canSwim(false)
    ).source(properties ->
        new UpwardBaseFlowingFluid.Source(properties, DRIFT_CONDENSATE_SETTINGS)
    ).block().build().bucket().build().register();

    /// PROPULSITE FLURRY
    public static final FluidTransform PROPULSITE_SETTINGS = new FluidTransform(
        context -> false, // TODO Fan/propeller
        ModBlocks.PROPULSITE_BLOCK,
        Optional.of(ModParticleTypes.PROPULSITE_PARTICLES),
        Optional.of(() -> SoundEvents.GLASS_PLACE),
        true,
        "motion_made_manifest"
    );
    public static final FluidTransform LAVENDER_PROPULSITE_SETTINGS = new FluidTransform(
        context -> false, // TODO Fan/propeller
        ModBlocks.LAVENDER_PROPULSITE_BLOCK,
        Optional.of(ModParticleTypes.PROPULSITE_PARTICLES),
        Optional.of(() -> SoundEvents.GLASS_PLACE),
        true,
        "motion_made_mauve"
    );
    public static final FluidEntry<TransformBaseFlowingFluid.Flowing> PROPULSITE_FLURRY = REGISTRATE.fluid(
        "propulsite_flurry",
        fluidTexture("propulsite_flurry", true),
        fluidTexture("propulsite_flurry", false),
        (properties, stillTexture, flowTexture) ->
            new BaseFluidType(stillTexture, flowTexture, null, 0xEEFFFFFF, new Vector3f(1.0f, 0.867f, 0.729f), properties),
        (properties) -> new TransformBaseFlowingFluid.Flowing(properties, List.of(PROPULSITE_SETTINGS, LAVENDER_PROPULSITE_SETTINGS))
    ).properties(properties ->
        properties.lightLevel(8).viscosity(300).density(0).motionScale(0.03d).temperature(250).canSwim(false)
    ).fluidProperties(properties ->
        properties.slopeFindDistance(8).levelDecreasePerBlock(1).tickRate(2)
    ).source(properties ->
        new TransformBaseFlowingFluid.Source(properties, List.of(PROPULSITE_SETTINGS, LAVENDER_PROPULSITE_SETTINGS))
    ).block().build().bucket().build().register();

    /// OSCILLITE SUSPENSION
    public static final FluidTransform OSCILLITE_SETTINGS = new FluidTransform(
        context ->
            context.trigger() == FluidTransformTrigger.VIBRATION &&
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
        context -> context.trigger() == FluidTransformTrigger.WARDEN,
        ModBlocks.AMBER_OSCILLITE_BLOCK,
        Optional.of(() -> ParticleTypes.SCULK_SOUL),
        Optional.of(() -> SoundEvents.GLASS_PLACE),
        true,
        "a_change_of_frequency"
    );
    public static final FluidEntry<TransformBaseFlowingFluid.Flowing> OSCILLITE_SUSPENSION = REGISTRATE.fluid(
        "oscillite_suspension",
        fluidTexture("oscillite_suspension", true),
        fluidTexture("oscillite_suspension", false),
        (properties, stillTexture, flowTexture) ->
            new BaseFluidType(stillTexture, flowTexture, null, 0xEEFFFFFF, new Vector3f(0.271f, 0.804f, 1.0f), properties),
        (properties) -> new TransformBaseFlowingFluid.Flowing(properties, List.of(OSCILLITE_SETTINGS, AMBER_OSCILLITE_SETTINGS))
    ).properties(properties ->
        properties.lightLevel(4).viscosity(1500).density(1500).canSwim(false)
            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)
            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
    ).fluidProperties(properties ->
        properties.slopeFindDistance(4).levelDecreasePerBlock(1).tickRate(8)
    ).source(properties ->
        new TransformBaseFlowingFluid.Source(properties, List.of(OSCILLITE_SETTINGS, AMBER_OSCILLITE_SETTINGS))
    ).block().build().bucket().build().register();

    public static final FluidEntry<?>[] FLUIDS = {
        VOID_SEA_SLURRY,
        DENSITE_EMULSION,
        DRIFT_CONDENSATE,
        PROPULSITE_FLURRY,
        OSCILLITE_SUSPENSION
    };

    private static ResourceLocation fluidTexture(String name, boolean source) {
        String suffix = source ? "_still" : "_flow";
        return CreateCrystallized.getRL("fluid/" + name + suffix);
    }

    public static void init() {
        CreateCrystallized.LOGGER.info("Fluids initialized");
    }
}
