package toni.immersivelanterns.lantern;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import toni.immersivelanterns.foundation.config.AllConfigs;

/**
 * The lantern is a pendulum on a short chain, hung from the hip. What moves it is what moves a real one: the hip
 * speeding up, slowing down or changing direction (the lantern lags behind, then swings back), the hip rising and
 * falling (lighter in a fall, heavier on landing), and the body turning under it (the swing keeps its direction in
 * the world). Air and the chain slow it down, faster the harder it swings.
 *
 * Angles are in radians in the body's frame: z is forward and back (positive: behind), x is sideways. Updated once
 * per frame and player by real time, in small fixed steps, so it swings the same at any frame rate.
 */
public final class LanternPhysics {
    private static final float DEG_TO_RAD = (float) (Math.PI / 180), RAD_TO_DEG = (float) (180 / Math.PI);
    private static final float MAX_ANGLE = (float) Math.PI / 3;
    private static final float MAX_SPEED = 14f;
    /** Gravity over chain length: a swing of a little over a second. */
    private static final double GRAVITY = 9.81;
    private static final double CHAIN = 0.32;
    /** How quickly the measured hip speed follows the real one, in seconds: evens out the game's 20 ticks a second. */
    private static final double SMOOTHING = 0.07;
    private static final double MAX_ACCELERATION = 30.0;
    private static final double STEP = 1.0 / 240.0;

    private LanternPhysics() {
    }

    public static void update(Player player, float partialTick) {
        LanternData data = LanternData.of(player);
        if (!AllConfigs.client().enablePhysics.get()) {
            data.xAngle = data.zAngle = data.xVel = data.zVel = 0f;
            return;
        }

        long now = System.nanoTime();
        double seconds = (now - data.lastUpdateNanos) / 1.0e9;
        // drawn twice in one frame (shadow passes, the inventory preview): one update is enough
        if (seconds < 0.001)
            return;

        float yaw = Mth.lerp(partialTick, player.yBodyRotO, player.yBodyRot) * DEG_TO_RAD;
        Vec3 forward = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
        Vec3 right = new Vec3(-Mth.cos(yaw), 0, -Mth.sin(yaw));
        Vec3 hip = player.getPosition(partialTick).add(right.scale(0.25));

        Vec3 old = data.lastHipPosition;
        float oldYaw = data.lastYaw;
        data.lastHipPosition = hip;
        data.lastYaw = yaw;
        data.lastUpdateNanos = now;

        // not drawn for a while, or teleported: let it hang and settle instead of a wild swing
        if (old == null || seconds > 0.25 || hip.distanceToSqr(old) > 16.0) {
            data.hipVelocity = Vec3.ZERO;
            data.wasCrouching = player.isCrouching();
            return;
        }

        // the body turned: the swing stays where it was in the world
        float turn = Mth.wrapDegrees((yaw - oldYaw) * RAD_TO_DEG) * DEG_TO_RAD;
        if (Math.abs(turn) < 1.0f) {
            float cos = Mth.cos(turn), sin = Mth.sin(turn);
            float z = data.zAngle * cos + data.xAngle * sin;
            float x = data.xAngle * cos - data.zAngle * sin;
            float zVel = data.zVel * cos + data.xVel * sin;
            float xVel = data.xVel * cos - data.zVel * sin;
            data.zAngle = z;
            data.xAngle = x;
            data.zVel = zVel;
            data.xVel = xVel;
        }

        // how the hip speeds up, from its smoothed speed
        Vec3 measured = hip.subtract(old).scale(1.0 / seconds);
        double follow = 1.0 - Math.exp(-seconds / SMOOTHING);
        Vec3 velocity = data.hipVelocity.add(measured.subtract(data.hipVelocity).scale(follow));
        Vec3 acceleration = velocity.subtract(data.hipVelocity).scale(1.0 / seconds);
        data.hipVelocity = velocity;
        double length = acceleration.length();
        if (length > MAX_ACCELERATION)
            acceleration = acceleration.scale(MAX_ACCELERATION / length);

        double strength = AllConfigs.client().bounciness.get();
        double pushForward = acceleration.dot(forward) * strength / CHAIN;
        double pushRight = acceleration.dot(right) * strength / CHAIN;
        // rising faster presses the lantern down, falling leaves it nearly weightless
        double weight = Math.max(0.15, GRAVITY + acceleration.y * strength) / CHAIN;
        // a lantern never hangs perfectly balanced: a jolt up or down tips it a little too
        double jolt = acceleration.y * strength * 0.12 / CHAIN;

        boolean isCrouching = player.isCrouching();
        if (!data.wasCrouching && isCrouching) {
            data.zVel += 2.4f;
            data.xVel += 1.4f;
        }
        data.wasCrouching = isCrouching;

        int steps = Math.max(1, (int) Math.ceil(seconds / STEP));
        double dt = seconds / steps;
        double z = data.zAngle, x = data.xAngle, zVel = data.zVel, xVel = data.xVel;
        for (int i = 0; i < steps; i++) {
            // air and chain friction: a steady part, and one that grows with speed
            double speed = Math.sqrt(zVel * zVel + xVel * xVel);
            double drag = 0.9 + 0.35 * speed;

            zVel += (-weight * Math.sin(z) + (pushForward + jolt) * Math.cos(z) - drag * zVel) * dt;
            xVel += (-weight * Math.sin(x) + (pushRight + jolt * 0.6) * Math.cos(x) - drag * xVel) * dt;
            z += zVel * dt;
            x += xVel * dt;

            // as far as the chain lets it go: it knocks against the body and loses most of its swing
            if (Math.abs(z) > MAX_ANGLE) {
                z = Math.copySign(MAX_ANGLE, z);
                zVel *= -0.25;
            }
            if (Math.abs(x) > MAX_ANGLE) {
                x = Math.copySign(MAX_ANGLE, x);
                xVel *= -0.25;
            }
        }

        data.zAngle = (float) z;
        data.xAngle = (float) x;
        data.zVel = Math.clamp((float) zVel, -MAX_SPEED, MAX_SPEED);
        data.xVel = Math.clamp((float) xVel, -MAX_SPEED, MAX_SPEED);
    }
}
