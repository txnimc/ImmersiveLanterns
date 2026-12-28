package toni.immersivelanterns.compat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import toni.immersivelanterns.ImmersiveLanterns;
import toni.immersivelanterns.lantern.Lanterns;
import toni.immersivelanterns.platform.Platform;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.function.Predicate;
//? if fabric && <1.17 {
/*import java.util.function.BiFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
*///?}

/**
 * Lanterns worn in a slot of Trinkets (Fabric) or Curios (Forge). Both mods are optional and are asked by name, so
 * nothing here needs them to build or to run. If a mod's API is not the one expected, that is logged once and the mod
 * is ignored. Neither mod draws an item that has no renderer of its own, so only the hip lantern is seen.
 */
public final class AccessorySlots {
    private static boolean checked;
    private static Method trinketsGet, trinketsSearch;
    private static Object curiosHelper;
    private static Method curiosFind;

    private AccessorySlots() {
    }

    /** The lantern in an accessory slot of this player, or an empty stack. */
    public static ItemStack findLantern(Player player) {
        if (!checked) {
            checked = true;
            lookUp();
        }

        if (trinketsGet == null && curiosFind == null)
            return ItemStack.EMPTY;

        ItemStack[] found = {ItemStack.EMPTY};
        Predicate<ItemStack> lantern = stack -> {
            if (!Lanterns.isLantern(stack))
                return false;
            found[0] = stack;
            return true;
        };

        try {
            if (trinketsGet != null) {
                Object worn = trinketsGet.invoke(null, player);
                //? if fabric && <1.17 {
                /*if (worn != null) {
                    Container slots = (Container) trinketsSearch.invoke(worn);
                    for (int i = 0; i < slots.getContainerSize() && !lantern.test(slots.getItem(i)); i++);
                }
                *///?} else {
                if (worn instanceof Optional<?> optional && optional.isPresent())
                    trinketsSearch.invoke(optional.get(), lantern);
                //?}
            }
            if (curiosFind != null)
                curiosFind.invoke(curiosHelper, lantern, player);
        } catch (Throwable e) {
            trinketsGet = null;
            curiosFind = null;
            ImmersiveLanterns.LOG.warn("Accessory slots are not used: {}", e.toString());
        }
        return found[0];
    }

    private static void lookUp() {
        if (Platform.get().isModLoaded("trinkets")) {
            try {
                Class<?> api = Class.forName("dev.emi.trinkets.api.TrinketsApi");
                Class<?> component = Class.forName("dev.emi.trinkets.api.TrinketComponent");
                //? if fabric && <1.17 {
                /*trinketsSearch = component.getMethod("getInventory");
                trinketsGet = api.getMethod("getTrinketComponent", Player.class);
                *///?} else {
                trinketsSearch = component.getMethod("isEquipped", Predicate.class);
                trinketsGet = api.getMethod("getTrinketComponent", LivingEntity.class);
                //?}
            } catch (Throwable e) {
                trinketsGet = null;
                warn("Trinkets", e);
            }
        }
        if (Platform.get().isModLoaded("curios")) {
            try {
                curiosHelper = Class.forName("top.theillusivec4.curios.api.CuriosApi").getMethod("getCuriosHelper").invoke(null);
                curiosFind = Class.forName("top.theillusivec4.curios.api.type.util.ICuriosHelper")
                    .getMethod("findEquippedCurio", Predicate.class, LivingEntity.class);
            } catch (Throwable e) {
                curiosFind = null;
                warn("Curios", e);
            }
        }
    }

    //? if fabric && <1.17 {
    /*// Asks Trinkets for the belt slot and lets lanterns into it. Later versions read both from data/trinkets.
    public static void addTrinketsBelt() {
        if (!Platform.get().isModLoaded("trinkets"))
            return;
        try {
            Class<?> slots = Class.forName("dev.emi.trinkets.api.TrinketSlots");
            // does nothing when another mod has added the slot already
            slots.getMethod("addSlot", String.class, String.class, ResourceLocation.class)
                .invoke(null, "legs", "belt", new ResourceLocation("trinkets", "textures/item/empty_trinket_slot_belt.png"));
            Object belt = slots.getMethod("getSlotFromName", String.class, String.class).invoke(null, "legs", "belt");
            var canEquip = belt.getClass().getField("canEquip");
            @SuppressWarnings("unchecked")
            var others = (BiFunction<Object, ItemStack, Boolean>) canEquip.get(belt);
            BiFunction<Object, ItemStack, Boolean> withLanterns = (slot, stack) -> Lanterns.isLantern(stack) || others.apply(slot, stack);
            canEquip.set(belt, withLanterns);
        } catch (Throwable e) {
            warn("Trinkets", e);
        }
    }
    *///?}

    //? if forge {
    /*// The message that asks Curios for the belt slot (these versions have no data file for it).
    public static Object curiosBelt() {
        try {
            Class<?> preset = Class.forName("top.theillusivec4.curios.api.SlotTypePreset");
            Object builder = preset.getMethod("getMessageBuilder").invoke(preset.getField("BELT").get(null));
            return builder.getClass().getMethod("build").invoke(builder);
        } catch (Throwable e) {
            warn("Curios", e);
            return null;
        }
    }
    *///?}

    private static void warn(String mod, Throwable e) {
        ImmersiveLanterns.LOG.warn("{} is installed, but its API is not the one {} knows: {}", mod, ImmersiveLanterns.NAME, e.toString());
    }
}
