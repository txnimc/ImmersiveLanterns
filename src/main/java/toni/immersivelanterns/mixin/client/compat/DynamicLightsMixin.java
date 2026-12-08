package toni.immersivelanterns.mixin.client.compat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.immersivelanterns.lantern.Lanterns;

/**
 * The light: Sodium Dynamic Lights and LambDynamicLights both ask which light the items a living entity holds or
 * wears give. A lantern on the belt or in the hotbar counts as one of them. (Their entity light handlers are not
 * used: in Sodium Dynamic Lights they are off by default.)
 */
@Pseudo
@Mixin(targets = {"toni.sodiumdynamiclights.SodiumDynamicLights", "dev.lambdaurora.lambdynlights.LambDynLights"}, remap = false)
public class DynamicLightsMixin {
    @Inject(method = "getLivingEntityLuminanceFromItems", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private static void immersiveLanterns$carriedLantern(LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
        if (entity instanceof Player player) {
            int lantern = Lanterns.luminance(player);
            if (lantern > cir.getReturnValue())
                cir.setReturnValue(lantern);
        }
    }
}
