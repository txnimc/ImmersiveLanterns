package toni.immersivelanterns.mixin.client.compat;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import toni.immersivelanterns.lantern.Lanterns;

/**
 * Shader packs with held-item light (Iris, and Oculus on Forge): the carried lantern is reported as the item in the
 * off hand, so the pack lights the world around the player as if the lantern were held. A lantern or another item
 * that is really in the off hand is left alone when it gives light itself.
 */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.uniforms.IdMapUniforms$HeldItemSupplier")
public class IrisHeldItemMixin {
    @Redirect(method = "update", remap = false, require = 0, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/client/player/LocalPlayer;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack immersiveLanterns$carriedLantern(LocalPlayer player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (hand != InteractionHand.OFF_HAND || Lanterns.isLantern(held))
            return held;

        ItemStack lantern = Lanterns.carried(player);
        return lantern.isEmpty() ? held : lantern;
    }
}
