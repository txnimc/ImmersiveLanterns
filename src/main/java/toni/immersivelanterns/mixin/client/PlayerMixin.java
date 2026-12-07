package toni.immersivelanterns.mixin.client;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import toni.immersivelanterns.lantern.LanternData;

@Mixin(Player.class)
public class PlayerMixin implements LanternData.Holder {
    @Unique
    private final LanternData immersiveLanterns$lantern = new LanternData();

    @Override
    public LanternData immersiveLanterns$lantern() {
        return immersiveLanterns$lantern;
    }
}
