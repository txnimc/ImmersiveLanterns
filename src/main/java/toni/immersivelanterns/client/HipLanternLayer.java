package toni.immersivelanterns.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import toni.immersivelanterns.lantern.LanternData;
import toni.immersivelanterns.lantern.LanternPhysics;
import toni.immersivelanterns.lantern.Lanterns;
//? if >=26.1 {
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;

import java.util.Map;
import java.util.WeakHashMap;
//?} else {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
*///?}

/** Draws the lantern a player carries on their hip. Added to the player renderers by PlayerRendererMixin. */
//? if >=26.1 {
public class HipLanternLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final BlockDisplayContext DISPLAY_CONTEXT = BlockDisplayContext.create();
    /** What to draw for each render state: the game keeps one render state per drawn player and reuses it. */
    private static final Map<AvatarRenderState, Shown> SHOWN = new WeakHashMap<>();

    private static final class Shown {
        final BlockModelRenderState block = new BlockModelRenderState();
        boolean visible, wearsArmor;
        float xAngle, zAngle;
    }

    public HipLanternLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer) {
        super(renderer);
    }

    /** Called when the game copies a player into its render state, once a frame. */
    public static void extract(Avatar avatar, AvatarRenderState state, float partialTick, BlockModelResolver blocks) {
        ItemStack lantern = avatar instanceof Player player ? Lanterns.shown(player) : ItemStack.EMPTY;
        Shown shown = SHOWN.get(state);
        if (lantern.isEmpty()) {
            if (shown != null) shown.visible = false;
            return;
        }

        if (shown == null) {
            shown = new Shown();
            SHOWN.put(state, shown);
        }

        Player player = (Player) avatar;
        LanternPhysics.update(player, partialTick);
        LanternData data = LanternData.of(player);
        shown.visible = true;
        shown.wearsArmor = HipTransform.wearsArmor(player);
        shown.xAngle = data.xAngle;
        shown.zAngle = data.zAngle;
        blocks.update(shown.block, Lanterns.blockOf(lantern), DISPLAY_CONTEXT);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
        Shown shown = SHOWN.get(state);
        if (shown == null || !shown.visible || shown.block.isEmpty())
            return;

        PlayerModel model = this.getParentModel();
        pose.pushPose();
        HipTransform.apply(pose, model.body, model.rightLeg, shown.wearsArmor, shown.xAngle, shown.zAngle);
        shown.block.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
    }
}
//?} else {
/*public class HipLanternLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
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
*///?}
