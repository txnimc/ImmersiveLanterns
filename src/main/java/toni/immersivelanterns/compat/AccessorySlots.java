package toni.immersivelanterns.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import toni.immersivelanterns.ImmersiveLanterns;
import toni.immersivelanterns.lantern.Lanterns;
import toni.immersivelanterns.platform.Platform;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Lanterns worn in a slot of Accessories or Curios. Both mods are optional and are asked by name, so nothing here
 * needs them to build or to run. If a mod's API is not the one expected, that is logged once and the mod is ignored.
 */
public final class AccessorySlots {
    private static boolean checked;
    private static Method accessoriesGet, accessoriesIsEquipped;
    private static Method curiosGet, curiosResolve, curiosIsEquipped;
    private static Method rendererOf, noRenderer, reloadRenderers;
    /** A renderer that a reload did not replace (Accessories' option to draw items with no renderer): left alone. */
    private static Object kept;

    private AccessorySlots() {
    }

    /** The lantern in an accessory slot of this player, or an empty stack. */
    public static ItemStack findLantern(Player player) {
        if (!checked) {
            checked = true;
            lookUp();
        }

        if (accessoriesGet == null && curiosGet == null)
            return ItemStack.EMPTY;

        ItemStack[] found = {ItemStack.EMPTY};
        Predicate<ItemStack> lantern = stack -> {
            if (!Lanterns.isLantern(stack))
                return false;
            found[0] = stack;
            return true;
        };

        try {
            if (accessoriesGet != null) {
                Object capability = accessoriesGet.invoke(null, player);
                if (capability != null)
                    accessoriesIsEquipped.invoke(capability, lantern);
            }
            if (found[0].isEmpty() && curiosGet != null) {
                Object inventory = curiosGet.invoke(null, player);
                if (curiosResolve != null)
                    inventory = curiosResolve.invoke(inventory);
                if (inventory instanceof Optional<?> optional && optional.isPresent())
                    curiosIsEquipped.invoke(optional.get(), lantern);
            }
        } catch (Throwable e) {
            accessoriesGet = null;
            curiosGet = null;
            ImmersiveLanterns.LOG.warn("Accessory slots are not used: {}", e.toString());
        }
        if (!found[0].isEmpty() && player.level().isClientSide())
            keepAccessoriesFromDrawing(found[0].getItem());
        return found[0];
    }

    /**
     * Accessories draws any item worn in a slot itself. The hip lantern is drawn by this mod, so lanterns are
     * registered there as items without a renderer. Accessories only reads its registrations on a resource reload,
     * and other mods (Accessorify) bind their own lantern renderer when a world is joined, so this is checked
     * whenever a worn lantern is drawn and the renderers are reloaded when another one has taken its place.
     */
    private static void keepAccessoriesFromDrawing(Item lantern) {
        if (rendererOf == null)
            return;
        try {
            Object renderer = rendererOf.invoke(null, lantern);
            // no renderer is an EmptyRenderer, or null in the 1.20.1 versions
            if (renderer == null || renderer == kept || renderer.getClass().getSimpleName().equals("EmptyRenderer"))
                return;
            for (Item item : BuiltInRegistries.ITEM) {
                if (Lanterns.isLantern(new ItemStack(item)))
                    noRenderer.invoke(null, item);
            }
            reloadRenderers.invoke(null);
            if (rendererOf.invoke(null, lantern) == renderer)
                kept = renderer;
        } catch (Throwable e) {
            rendererOf = null;
            ImmersiveLanterns.LOG.warn("Accessories may draw belt lanterns a second time: {}", e.toString());
        }
    }

    private static void lookUpAccessoriesRenderers() {
        try {
            Class<?> registry = Class.forName("io.wispforest.accessories.api.client.AccessoriesRendererRegistry");
            noRenderer = registry.getMethod("registerNoRenderer", Item.class);
            reloadRenderers = registry.getMethod("onReload");
            // getRender in the 1.20.1 versions
            try {
                rendererOf = registry.getMethod("getRenderer", Item.class);
            } catch (NoSuchMethodException e) {
                rendererOf = registry.getMethod("getRender", Item.class);
            }
        } catch (Throwable e) {
            rendererOf = null;
            ImmersiveLanterns.LOG.warn("Accessories may draw belt lanterns a second time: {}", e.toString());
        }
    }

    /** Puts a lantern in a free Accessories slot of this (server side) player. For the playtests. */
    public static boolean equipWithAccessories(Player player, ItemStack lantern) throws ReflectiveOperationException {
        Class<?> capability = Class.forName("io.wispforest.accessories.api.AccessoriesCapability");
        Object worn = capability.getMethod("get", LivingEntity.class).invoke(null, player);
        return worn != null && capability.getMethod("attemptToEquipAccessory", ItemStack.class).invoke(worn, lantern) != null;
    }

    private static void lookUp() {
        if (Platform.get().isModLoaded("accessories")) {
            try {
                Class<?> capability = Class.forName("io.wispforest.accessories.api.AccessoriesCapability");
                accessoriesIsEquipped = capability.getMethod("isEquipped", Predicate.class);
                accessoriesGet = capability.getMethod("get", LivingEntity.class);
                if (Platform.get().isClient())
                    lookUpAccessoriesRenderers();
            } catch (Throwable e) {
                accessoriesGet = null;
                ImmersiveLanterns.LOG.warn("Accessories is installed, but its API is not the one {} knows: {}", ImmersiveLanterns.NAME, e.toString());
            }
        }
        if (Platform.get().isModLoaded("curios")) {
            try {
                Class<?> api = Class.forName("top.theillusivec4.curios.api.CuriosApi");
                Method get = api.getMethod("getCuriosInventory", LivingEntity.class);
                // Forge 1.20.1 answers with its LazyOptional, later versions with an Optional
                curiosResolve = get.getReturnType() == Optional.class ? null : get.getReturnType().getMethod("resolve");
                curiosIsEquipped = Class.forName("top.theillusivec4.curios.api.type.capability.ICuriosItemHandler").getMethod("isEquipped", Predicate.class);
                curiosGet = get;
            } catch (Throwable e) {
                curiosGet = null;
                ImmersiveLanterns.LOG.warn("Curios is installed, but its API is not the one {} knows: {}", ImmersiveLanterns.NAME, e.toString());
            }
        }
    }
}
