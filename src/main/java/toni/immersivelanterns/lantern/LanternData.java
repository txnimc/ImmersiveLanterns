package toni.immersivelanterns.lantern;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** What the client remembers about one player's lantern: which one, and how it is swinging. */
public final class LanternData {
    /** The lantern this player carries (belt slot or hotbar), looked up once a tick. */
    public ItemStack carried = ItemStack.EMPTY;
    /** The lantern drawn on the hip: {@link #carried}, unless that one is in the player's hand. */
    public ItemStack shown = ItemStack.EMPTY;
    public int checkedTick = -1;

    public float xAngle, xVel, zAngle, zVel;
    public boolean wasCrouching;
    public Vec3 lastHipPosition;
    public long lastUpdateNanos;

    public interface Holder {
        LanternData immersiveLanterns$lantern();
    }

    public static LanternData of(net.minecraft.world.entity.player.Player player) {
        return ((Holder) player).immersiveLanterns$lantern();
    }
}
