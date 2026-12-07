package toni.immersivelanterns.lantern;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import toni.immersivelanterns.foundation.config.AllConfigs;

/**
 * The lantern is a pendulum hanging from the hip: walking, jumping, turning and crouching push it. Updated once per
 * frame and player, by real time, so it swings the same at any frame rate (the numbers are those of 60 frames a second).
 */
public final class LanternPhysics {
    private static final float MAX_ANGLE = Mth.PI / 3;

    private LanternPhysics() {
    }

    public static void update(Player player, float partialTick) {
        LanternData data = LanternData.of(player);
        if (!AllConfigs.client().enablePhysics.get()) {
            data.xAngle = data.zAngle = data.xVel = data.zVel = 0f;
            return;
        }

        long now = System.nanoTime();
        double frames = (now - data.lastUpdateNanos) / 1.0e9 * 60.0;
        // drawn twice in one frame (shadow passes, the inventory preview): one update is enough
        if (frames < 0.05)
            return;

        float yaw = Mth.lerp(partialTick, player.yBodyRotO, player.yBodyRot) * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
        Vec3 right = new Vec3(-Mth.cos(yaw), 0, -Mth.sin(yaw));
        Vec3 hip = player.getPosition(partialTick).add(right.scale(0.25));

        Vec3 old = data.lastHipPosition;
        data.lastHipPosition = hip;
        data.lastUpdateNanos = now;

        boolean isCrouching = player.isCrouching();
        if (!data.wasCrouching && isCrouching) {
            data.xAngle = Mth.PI / 8;
            data.zAngle = Mth.PI / 10;
        }
        data.wasCrouching = isCrouching;

        // not drawn for a while, or teleported: start again from rest instead of a wild swing
        Vec3 delta = old == null || frames > 12 ? Vec3.ZERO : hip.subtract(old).scale(1.0 / frames);
        if (delta.lengthSqr() > 1.0)
            delta = Vec3.ZERO;
        if (frames > 12)
            frames = 1;

        double strength = AllConfigs.client().bounciness.get();
        double moveForward = delta.dot(forward);
        double moveRight = delta.dot(right);
        double moveUp = delta.y;
        double step = 0.5 * frames / 20.0;
        float damping = (float) Math.pow(0.98, frames);

        double zForce = 9.81f * Math.sin(data.zAngle) + moveForward * strength * -50 + moveUp * strength * -20;
        data.zVel = Mth.clamp((float) (data.zVel - zForce * step) * damping, -3f, 3f);
        data.zAngle = Mth.clamp((float) (data.zAngle + data.zVel * step), -MAX_ANGLE, MAX_ANGLE);

        double xForce = 9.81f * Math.sin(data.xAngle) + moveRight * strength * -50 + moveUp * strength * -20;
        data.xVel = Mth.clamp((float) (data.xVel - xForce * step) * damping, -3f, 3f);
        data.xAngle = Mth.clamp((float) (data.xAngle + data.xVel * step), -MAX_ANGLE, MAX_ANGLE);
    }
}
