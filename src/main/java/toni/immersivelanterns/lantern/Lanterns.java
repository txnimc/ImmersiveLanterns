package toni.immersivelanterns.lantern;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import toni.immersivelanterns.compat.AccessorySlots;
import toni.immersivelanterns.foundation.config.AllConfigs;

/**
 * Which lantern a player carries. A lantern in a belt slot of Accessories or Curios comes first; without those mods,
 * or with the slot empty, the first lantern in the hotbar. Everything here is known to the client alone, so it works
 * on a server without the mod: there, the hotbar is only known for your own player.
 */
public final class Lanterns {
    private Lanterns() {
    }

    /** Lanterns, soul lanterns, copper lanterns, and any mod's block that is a lantern. */
    public static boolean isLantern(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof BlockItem item && item.getBlock() instanceof LanternBlock;
    }

    public static BlockState blockOf(ItemStack lantern) {
        return ((BlockItem) lantern.getItem()).getBlock().defaultBlockState();
    }

    /** The lantern the player carries, or an empty stack. */
    public static ItemStack carried(Player player) {
        return refresh(player).carried;
    }

    /** The lantern to draw on the player's hip, or an empty stack. */
    public static ItemStack shown(Player player) {
        return refresh(player).shown;
    }

    /** The light the carried lantern gives: that of its block (15 for a lantern, 10 for a soul lantern). */
    public static int luminance(Player player) {
        ItemStack lantern = carried(player);
        return lantern.isEmpty() ? 0 : blockOf(lantern).getLightEmission();
    }

    private static LanternData refresh(Player player) {
        LanternData data = LanternData.of(player);
        if (data.checkedTick == player.tickCount)
            return data;

        data.checkedTick = player.tickCount;
        data.carried = ItemStack.EMPTY;
        data.shown = ItemStack.EMPTY;

        ItemStack worn = AccessorySlots.findLantern(player);
        if (!worn.isEmpty()) {
            data.carried = worn;
            data.shown = worn;
            return data;
        }

        if (!AllConfigs.client().hotbarLanterns.get())
            return data;

        var inventory = player.getInventory();
        int selected = inventory.getSelectedSlot();
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!isLantern(stack))
                continue;

            if (data.carried.isEmpty())
                data.carried = stack;

            // the lantern in the selected slot is in the player's hand, not on the belt
            if (slot != selected) {
                data.shown = stack;
                break;
            }
        }
        return data;
    }
}
