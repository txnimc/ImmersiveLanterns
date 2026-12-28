package toni.immersivelanterns.playtest;

import toni.immersivelanterns.*;
import ol1v3.comparator.api.CheckSet;

/** Olive's Immersive Lanterns's playtest checks (`java <name>` in dev/playtest scripts). Only part of dev runs, never of the release jar. */
public final class Checks implements CheckSet {
    @Override
    public void register() {
        // shown <item id | none>: the lantern drawn on the local player's hip
        ol1v3.comparator.api.Checks.registerWithArgument("shown", expected -> {
            var player = net.minecraft.client.Minecraft.getInstance().player;
            var shown = toni.immersivelanterns.lantern.Lanterns.shown(player);
            String id = shown.isEmpty() ? "none" : net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(shown.getItem()).getPath();
            return ol1v3.comparator.api.Checks.result(id.equals(expected.trim()), "hip lantern: " + id);
        });
        // light <level>: the light the local player's lantern gives, and that Sodium Dynamic Lights shows it
        ol1v3.comparator.api.Checks.registerWithArgument("light", expected -> {
            var player = net.minecraft.client.Minecraft.getInstance().player;
            int level = Integer.parseInt(expected.trim());
            int luminance = toni.immersivelanterns.lantern.Lanterns.luminance(player);
            String detail = "lantern light " + luminance;
            boolean ok = luminance == level;
            try {
                var pos = player.blockPosition().above();
                Double seen = null;
                Class<?> mod = null;
                for (String name : new String[] {"toni.sodiumdynamiclights.SodiumDynamicLights", "dev.lambdaurora.lambdynlights.LambDynLights",
                    "me.lambdaurora.lambdynlights.LambDynLights"}) {
                    try {
                        if (mod == null) mod = Class.forName(name);
                    } catch (ClassNotFoundException ignored) {
                    }
                }
                if (mod != null) {
                    seen = (double) mod.getMethod("getDynamicLightLevel", net.minecraft.core.BlockPos.class).invoke(mod.getMethod("get").invoke(null), pos);
                    detail += ", " + mod.getSimpleName();
                }
                if (seen == null) {
                    detail += ", no dynamic lights mod";
                } else {
                    detail += ", dynamic light at the player " + seen;
                    ok &= Math.abs(seen - level) < 2.5;
                }
            } catch (Throwable e) {
                ok = false;
                detail += ", " + e;
            }
            return ol1v3.comparator.api.Checks.result(ok, detail);
        });
        // settled: standing still, the lantern hangs straight down (and the physics gave real numbers)
        ol1v3.comparator.api.Checks.register("settled", () -> {
            var data = toni.immersivelanterns.lantern.LanternData.of(net.minecraft.client.Minecraft.getInstance().player);
            boolean ok = Float.isFinite(data.xAngle) && Float.isFinite(data.zAngle) && Float.isFinite(data.xVel) && Float.isFinite(data.zVel)
                && Math.abs(data.xAngle) < 0.15f && Math.abs(data.zAngle) < 0.15f;
            return ol1v3.comparator.api.Checks.result(ok, "angles " + data.xAngle + " " + data.zAngle + ", speeds " + data.xVel + " " + data.zVel);
        });
        // iris_light <level>: the light Iris / Oculus reports to shader packs for the off hand; passes without them
        ol1v3.comparator.api.Checks.registerWithArgument("iris_light", expected -> {
            try {
                Class<?> supplier;
                try {
                    supplier = Class.forName("net.coderbot.iris.uniforms.IdMapUniforms$HeldItemSupplier");
                } catch (ClassNotFoundException e) {
                    return ol1v3.comparator.api.Checks.result(true, "no Iris");
                }
                var constructor = supplier.getDeclaredConstructors()[0];
                constructor.setAccessible(true);
                Object held = constructor.newInstance(net.minecraft.world.InteractionHand.OFF_HAND, new it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap<Object>(), false);
                var update = supplier.getMethod("update");
                update.setAccessible(true);
                update.invoke(held);
                var value = supplier.getMethod("getLightValue");
                value.setAccessible(true);
                int light = (int) value.invoke(held);
                return ol1v3.comparator.api.Checks.result(light == Integer.parseInt(expected.trim()), "off hand light for shaders " + light);
            } catch (Throwable e) {
                return ol1v3.comparator.api.Checks.result(false, e.toString());
            }
        });
        // back <true | false>, left <true | false>: the config's options
        ol1v3.comparator.api.Checks.registerWithArgument("back", on -> {
            toni.immersivelanterns.foundation.config.AllConfigs.client().backLanterns.set(Boolean.parseBoolean(on.trim()));
            return ol1v3.comparator.api.Checks.result(true, on);
        });
        ol1v3.comparator.api.Checks.registerWithArgument("left", on -> {
            toni.immersivelanterns.foundation.config.AllConfigs.client().leftHandedLanterns.set(Boolean.parseBoolean(on.trim()));
            return ol1v3.comparator.api.Checks.result(true, on);
        });
        // trinkets_equip <item id>: puts that item in the belt slot of Trinkets, if the slot takes it (on the integrated server)
        ol1v3.comparator.api.Checks.registerWithArgument("trinkets_equip", id -> {
            var minecraft = net.minecraft.client.Minecraft.getInstance();
            var server = minecraft.getSingleplayerServer();
            var player = server.getPlayerList().getPlayer(minecraft.player.getUUID());
            var stack = new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation(id.trim())));
            try {
                boolean equipped = server.submit(() -> {
                    try {
                        return equipTrinket(player, stack);
                    } catch (ReflectiveOperationException e) {
                        throw new RuntimeException(e);
                    }
                }).get();
                return ol1v3.comparator.api.Checks.result(equipped, equipped ? "equipped " + id : "no free slot takes " + id);
            } catch (Exception e) {
                return ol1v3.comparator.api.Checks.result(false, e.toString());
            }
        });
    }

    private static boolean equipTrinket(net.minecraft.world.entity.player.Player player, net.minecraft.world.item.ItemStack stack) throws ReflectiveOperationException {
        Class<?> api = Class.forName("dev.emi.trinkets.api.TrinketsApi");
        Class<?> component = Class.forName("dev.emi.trinkets.api.TrinketComponent");
        //? if >=1.17 {
        var worn = ((java.util.Optional<?>) api.getMethod("getTrinketComponent", net.minecraft.world.entity.LivingEntity.class).invoke(null, player)).get();
        var groups = (java.util.Map<?, ?>) component.getMethod("getInventory").invoke(worn);
        var belt = (net.minecraft.world.Container) ((java.util.Map<?, ?>) groups.get("legs")).get("belt");
        // the tag the belt slot goes by
        var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.Registry.ITEM_REGISTRY, new net.minecraft.resources.ResourceLocation("trinkets", "legs/belt"));
        if (!stack.is(tag) || !belt.getItem(0).isEmpty()) return false;
        belt.setItem(0, stack);
        return true;
        //?} else {
        /*var worn = api.getMethod("getTrinketComponent", net.minecraft.world.entity.player.Player.class).invoke(null, player);
        return (boolean) component.getMethod("equip", net.minecraft.world.item.ItemStack.class).invoke(worn, stack);
        *///?}
    }
}
