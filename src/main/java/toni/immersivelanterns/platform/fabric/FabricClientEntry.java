package toni.immersivelanterns.platform.fabric;

//? fabric {
import toni.immersivelanterns.ImmersiveLanternsClient;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ImmersiveLanternsClient.init();
    }
}
//?}
