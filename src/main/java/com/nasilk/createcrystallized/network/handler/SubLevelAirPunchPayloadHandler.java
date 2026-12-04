package com.nasilk.createcrystallized.network.handler;

import com.nasilk.createcrystallized.network.payload.SubLevelAirPunchPayload;
import com.nasilk.createcrystallized.util.helper.ServerSubLevelPunchHelper;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.companion.math.Pose3d;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.joml.Vector3d;

public class SubLevelAirPunchPayloadHandler {
    public static void handleDataOnMain(final SubLevelAirPunchPayload data, final IPayloadContext context) {
        // Push code to the main server thread
        context.enqueueWork(() -> {
            // Check player
            Player player = context.player();
            if (player.getCooldowns().isOnCooldown(player.getMainHandItem().getItem())) return;
            if (!(player.onGround() || player.isInWater() || player.getAbilities().flying || player.onClimbable())) return;

            // Check hit position
            Vector3d hitPosition = new Vector3d(data.hitPosition());
            if (!Double.isFinite(hitPosition.lengthSquared())) return;

            // Check sublevels
            ServerLevel level = (ServerLevel) player.level();
            SubLevel targetSubLevel = Sable.HELPER.getContaining(level, hitPosition);
            SubLevel trackingSubLevel = Sable.HELPER.getTrackingSubLevel(player);
            if (!(trackingSubLevel instanceof ServerSubLevel standingSubLevel) || // Make sure the player is on a sublevel
                targetSubLevel == trackingSubLevel                                // Make sure the player didn't just hit their own sublevel
            ) return;

            // Transform local vectors
            Pose3d pose = standingSubLevel.logicalPose();
            Vector3d localPosition = pose.transformPositionInverse(JOMLConversion.toJOML(player.position()));
            Vector3d localDirection = new Vector3d(data.hitDirection());
            double neverEndingPastaBowl = localDirection.lengthSquared();
            if (neverEndingPastaBowl > 1e-7d && Double.isFinite(neverEndingPastaBowl)) localDirection.normalize();
            else return;
            pose.transformNormalInverse(localDirection);

            // Send to helper
            ServerSubLevelPunchHelper.serverTryAirPunch(level, standingSubLevel, player, localPosition, localDirection);
        });
    }
}
