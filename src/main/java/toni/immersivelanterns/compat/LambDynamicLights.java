package toni.immersivelanterns.compat;

//? if fabric && >=1.17 {
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import toni.immersivelanterns.ImmersiveLanterns;
import toni.immersivelanterns.lantern.Lanterns;
import toni.immersivelanterns.platform.Platform;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;

/**
 * The light with LambDynamicLights, whose versions for these Minecraft versions have no common place where the items
 * an entity wears are looked at (as mixin/client/compat/DynamicLightsMixin uses in Sodium Dynamic Lights). Their API
 * takes a light handler for an entity type instead. Asked by name, as the mod is optional. Its version for 1.16.5 has
 * another package and does not ask handlers about players: mixin/client/compat/LambDynamicLightsPlayerMixin.
 */
public final class LambDynamicLights {
    private LambDynamicLights() {
    }

    public static void register() {
        if (!Platform.get().isModLoaded("lambdynlights") || Platform.get().isModLoaded("sodium_dynamic_lights"))
            return;
        try {
            String api = "dev.lambdaurora.lambdynlights.api.";
            Class<?> handlerType = Class.forName(api + "DynamicLightHandler");
            var register = Class.forName(api + "DynamicLightHandlers").getMethod("registerDynamicLightHandler", EntityType.class, handlerType);
            InvocationHandler answers = (proxy, method, args) -> switch (method.getName()) {
                case "getLuminance" -> args[0] instanceof Player player ? Lanterns.luminance(player) : 0;
                case "isWaterSensitive" -> false;
                case "equals" -> proxy == args[0];
                case "hashCode" -> System.identityHashCode(proxy);
                default -> "Immersive Lanterns";
            };
            register.invoke(null, EntityType.PLAYER, Proxy.newProxyInstance(handlerType.getClassLoader(), new Class<?>[] {handlerType}, answers));
        } catch (Throwable e) {
            ImmersiveLanterns.LOG.warn("LambDynamicLights is installed, but its API is not the one {} knows: {}", ImmersiveLanterns.NAME, e.toString());
        }
    }
}
//?}
