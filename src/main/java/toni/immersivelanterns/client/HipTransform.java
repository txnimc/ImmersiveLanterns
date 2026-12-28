package toni.immersivelanterns.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import toni.immersivelanterns.foundation.config.AllConfigs;
import toni.immersivelanterns.mixin.client.ModelPartAccessor;

import java.util.ArrayList;

/** Where the lantern hangs: from the hip of the player model's body, a full block model at half size. */
public final class HipTransform {
    private static final float LANTERN_TOP = 11f / 16f;

    private HipTransform() {
    }

    /** Armor on the legs or chest pushes the lantern out a little, so it does not sink into the armor. */
    public static boolean wearsArmor(Player player) {
        var chest = player.getItemBySlot(EquipmentSlot.CHEST);
        return !player.getItemBySlot(EquipmentSlot.LEGS).isEmpty() || (!chest.isEmpty() && chest.getItem() != Items.ELYTRA);
    }

    /** Moves the pose from the model's origin to the lantern block's origin, swing included. */
    public static void apply(PoseStack pose, ModelPart body, ModelPart rightLeg, boolean wearsArmor, float xAngle, float zAngle) {
        boolean back = AllConfigs.client().backLanterns.get();
        float xOffset = AllConfigs.client().leftHandedLanterns.get() ? 0.1f : 2f;
        float zOffset = back ? (wearsArmor ? -3.1f : -3f) : -1f;
        float nudge = wearsArmor ? 0.05f : -0.1f;

        toModelPart(pose, body, xOffset + nudge, -1.25f, zOffset + nudge);

        pose.translate(0.5f, LANTERN_TOP, 0.5f);
        float xRot = zAngle + Math.min(0, rightLeg.xRot / 3) - (back ? -0.1f : 0.1f) - body.xRot;
        pose.mulPose(Vector3f.ZP.rotation(xAngle));
        pose.mulPose(Vector3f.XP.rotation(xRot));
        pose.translate(-0.5f, -LANTERN_TOP, -0.5f);
    }

    /** A point of a model part, given as a share of its box on each axis (-1 to 1 and beyond). */
    private static void toModelPart(PoseStack pose, ModelPart part, float xPercent, float yPercent, float zPercent) {
        part.translateAndRotate(pose);
        float[] box = boxOf(part);
        pose.scale(1 / 16f, 1 / 16f, 1 / 16f);
        pose.translate(
            Mth.lerp((-xPercent + 1) / 2, box[0], box[3]),
            Mth.lerp((-yPercent + 1) / 2, box[1], box[4]),
            Mth.lerp((-zPercent + 1) / 2, box[2], box[5]));
        pose.scale(8, 8, 8);
        pose.mulPose(Vector3f.XP.rotation((float) Math.PI));
    }

    /** The vanilla player body: 8 wide, 12 tall, 4 deep, hanging down from the neck. */
    private static final float[] VANILLA_BODY = {-4, 0, -2, 4, 12, 2};

    /**
     * min x, y, z and max x, y, z of a part's cubes (with the origin always inside, as the 1.x versions had it).
     * A body with no cubes of its own (seen with Customizable Player Models bridged into Fresh Animations) gets the vanilla body box:
     * an empty box would put the lantern at the neck, beside the head.
     */
    private static float[] boxOf(ModelPart part) {
        float[] box = new float[6];
        boolean found = false;
        // Entity Model Features replaces the body with a part whose cubes are in its children
        if (part.getClass().getSimpleName().contains("EMFModelPart")) {
            var parts = new ArrayList<ModelPart>();
            parts.add(part);
            //? if >=1.17 {
            parts.addAll(((ModelPartAccessor) (Object) part).immersiveLanterns$children().values());
            //?} else {
            /*parts.addAll(((ModelPartAccessor) (Object) part).immersiveLanterns$children());
            *///?}
            for (ModelPart each : parts) {
                for (ModelPart.Cube cube : ((ModelPartAccessor) (Object) each).immersiveLanterns$cubes()) {
                    grow(box, cube, each.x, each.y, each.z);
                    found = true;
                }
            }
        } else {
            for (ModelPart.Cube cube : ((ModelPartAccessor) (Object) part).immersiveLanterns$cubes()) {
                grow(box, cube, 0, 0, 0);
                found = true;
            }
        }
        return found && box[4] - box[1] >= 1 ? box : VANILLA_BODY.clone();
    }

    private static void grow(float[] box, ModelPart.Cube cube, float x, float y, float z) {
        box[0] = Math.min(box[0], Math.min(cube.minX, cube.maxX) + x);
        box[1] = Math.min(box[1], Math.min(cube.minY, cube.maxY) + y);
        box[2] = Math.min(box[2], Math.min(cube.minZ, cube.maxZ) + z);
        box[3] = Math.max(box[3], Math.max(cube.minX, cube.maxX) + x);
        box[4] = Math.max(box[4], Math.max(cube.minY, cube.maxY) + y);
        box[5] = Math.max(box[5], Math.max(cube.minZ, cube.maxZ) + z);
    }
}
