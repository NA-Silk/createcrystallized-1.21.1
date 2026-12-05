package com.nasilk.createcrystallized.event;

import com.nasilk.createcrystallized.CreateCrystallized;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;

@EventBusSubscriber(modid = CreateCrystallized.MOD_ID)
public class CompositeAdvancementEvent {
    private static final String CRITERION_KEY = "impossible";

    @SubscribeEvent
    public static void onAdvancementEarn(AdvancementEvent.AdvancementEarnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        /// Physics Cubed
        AdvancementHolder physicsCubed = player.server.getAdvancements().get(CreateCrystallized.getRL("physics_cubed"));
        if (physicsCubed != null && !player.getAdvancements().getOrStartProgress(physicsCubed).isDone()) {
            if (hasAdvancement(player, "createcrystallized", "a_stable_arrangement") && //and
                hasAdvancement(player, "createcrystallized", "mass_production") && //a n d
                hasAdvancement(player, "createcrystallized", "motion_made_manifest") && // 𝔞𝔫𝔡
                hasAdvancement(player, "aeronautics", "unidentified_floating_object")
            ) player.getAdvancements().award(physicsCubed, CRITERION_KEY);
        }

        /// Physics X
        AdvancementHolder physicsX = player.server.getAdvancements().get(CreateCrystallized.getRL("physics_x"));
        if (physicsX != null && !player.getAdvancements().getOrStartProgress(physicsX).isDone()) {
            if (hasAdvancement(player, "createcrystallized", "physics_cubed") && //คภ๔
                hasAdvancement(player, "createcrystallized", "a_change_of_frequency") && // åñÐ
                hasAdvancement(player, "createcrystallized", "did_you_drop_it_in_dirt") && // •°¯`•• Ã𝓷𝒹 ••´¯°•
                hasAdvancement(player, "createcrystallized", "motion_made_mauve") && // ᵃⁿᵈ
                hasAdvancement(player, "aeronautics", "now_available_in_pink")
            ) player.getAdvancements().award(physicsX, CRITERION_KEY);
        }
    }

    private static boolean hasAdvancement(ServerPlayer player, String namespace, String path) {
        AdvancementHolder advancement = player.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(namespace, path));
        return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
    }
}
