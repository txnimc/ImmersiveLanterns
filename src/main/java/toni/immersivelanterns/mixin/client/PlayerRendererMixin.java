package toni.immersivelanterns.mixin.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.immersivelanterns.client.HipLanternLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;

/** Gives the player renderers (wide and slim arms) the hip lantern layer. */
@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void immersiveLanterns$addLayer(EntityRendererProvider.Context context, boolean slim, CallbackInfo ci) {
        ((LivingEntityRendererAccessor) this).immersiveLanterns$addLayer(new HipLanternLayer((PlayerRenderer) (Object) this));
    }
}
