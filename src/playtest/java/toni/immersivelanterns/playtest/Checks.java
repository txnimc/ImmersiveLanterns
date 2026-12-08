package toni.immersivelanterns.playtest;

import toni.immersivelanterns.*;
import toni.immersivelanterns.platform.Platform;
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
                if (Platform.get().isModLoaded("sodium_dynamic_lights")) {
                    seen = (double) Class.forName("toni.immersivelanterns.compat.DynamicLights")
                        .getMethod("lightAt", net.minecraft.core.BlockPos.class).invoke(null, pos);
                } else {
                    Class<?> lamb = null;
                    try {
                        lamb = Class.forName("dev.lambdaurora.lambdynlights.LambDynLights");
                    } catch (ClassNotFoundException ignored) {
                    }
                    if (lamb != null) {
                        Object mod = lamb.getMethod("get").invoke(null);
                        seen = (double) lamb.getMethod("getDynamicLightLevel", net.minecraft.core.BlockPos.class).invoke(mod, pos);
                        detail += ", LambDynamicLights";
                    }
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
        // accessories_equip <item id>: puts that item in a free Accessories slot of the player (on the integrated server)
        ol1v3.comparator.api.Checks.registerWithArgument("accessories_equip", id -> {
            var minecraft = net.minecraft.client.Minecraft.getInstance();
            var server = minecraft.getSingleplayerServer();
            var player = server.getPlayerList().getPlayer(minecraft.player.getUUID());
            net.minecraft.world.item.Item item = null;
            for (var each : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
                if (net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(each).getPath().equals(id.trim())) item = each;
            }
            var stack = new net.minecraft.world.item.ItemStack(item);
            try {
                boolean equipped = server.submit(() -> {
                    try {
                        return toni.immersivelanterns.compat.AccessorySlots.equipWithAccessories(player, stack);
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
}
