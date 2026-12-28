package toni.immersivelanterns.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import toni.immersivelanterns.lantern.LanternData;
import toni.immersivelanterns.lantern.LanternPhysics;
import toni.immersivelanterns.lantern.Lanterns;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;

/** Draws the lantern a player carries on their hip. Added to the player renderers by PlayerRendererMixin. */
public class HipLanternLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public HipLanternLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack lantern = Lanterns.shown(player);
        if (lantern.isEmpty())
            return;

        LanternPhysics.update(player, partialTick);
        LanternData data = LanternData.of(player);
        PlayerModel<AbstractClientPlayer> model = this.getParentModel();
        pose.pushPose();
        HipTransform.apply(pose, model.body, model.rightLeg, HipTransform.wearsArmor(player), data.xAngle, data.zAngle);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(Lanterns.blockOf(lantern), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
