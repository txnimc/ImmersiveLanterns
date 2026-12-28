package toni.immersivelanterns.mixin.client.compat;

//? if fabric && <1.17 {
/*import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.immersivelanterns.lantern.Lanterns;

// LambDynamicLights 1.3, the version for 1.16.5, never asks a light handler about players (compat/LambDynamicLights has
// the later versions). Its own mixin gives players this method; applied after it, this one adds the carried lantern.
// Without that mod the method does not exist and nothing happens.
@Mixin(value = Player.class, priority = 1500)
public class LambDynamicLightsPlayerMixin {
    @Inject(method = "getLuminance()I", at = @At("RETURN"), cancellable = true, remap = false, require = 0, expect = 0)
    private void immersiveLanterns$carriedLantern(CallbackInfoReturnable<Integer> cir) {
        Player player = (Player) (Object) this;
        if (player.isSpectator())
            return;
        int lantern = Lanterns.luminance(player);
        if (lantern > cir.getReturnValue())
            cir.setReturnValue(lantern);
    }
}
*///?}
