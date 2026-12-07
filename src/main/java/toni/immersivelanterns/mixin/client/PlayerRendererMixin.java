package toni.immersivelanterns.mixin.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.immersivelanterns.client.HipLanternLayer;
//? if >=26.1 {
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Unique;
//?} else {
/*import net.minecraft.client.renderer.entity.player.PlayerRenderer;
*///?}

/** Gives the player renderers (wide and slim arms) the hip lantern layer. */
//? if >=26.1 {
@Mixin(AvatarRenderer.class)
public abstract class PlayerRendererMixin {
    @Unique
    private BlockModelResolver immersiveLanterns$blocks;

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "<init>", at = @At("RETURN"))
    private void immersiveLanterns$addLayer(EntityRendererProvider.Context context, boolean slim, CallbackInfo ci) {
        immersiveLanterns$blocks = context.getBlockModelResolver();
        ((LivingEntityRendererAccessor) this).immersiveLanterns$addLayer(new HipLanternLayer((AvatarRenderer) (Object) this));
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("RETURN"))
    private void immersiveLanterns$extract(Avatar avatar, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        HipLanternLayer.extract(avatar, state, partialTick, immersiveLanterns$blocks);
    }
}
//?} else {
/*@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void immersiveLanterns$addLayer(EntityRendererProvider.Context context, boolean slim, CallbackInfo ci) {
        ((LivingEntityRendererAccessor) this).immersiveLanterns$addLayer(new HipLanternLayer((PlayerRenderer) (Object) this));
    }
}
*///?}
