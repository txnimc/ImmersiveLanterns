package toni.immersivelanterns.platform.forge;

// Forge (javafml).
//? forge {
/*import toni.immersivelanterns.ImmersiveLanterns;
import toni.immersivelanterns.compat.AccessorySlots;
import toni.immersivelanterns.ImmersiveLanternsClient;
import toni.immersivelanterns.platform.Platform;
import java.nio.file.Path;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod(ImmersiveLanterns.MOD_ID)
public final class ForgeEntry implements Platform {
    public ForgeEntry() {
        // the same as displayTest = "IGNORE_ALL_VERSION" in mods.toml, which only the last builds of these versions read
        //? if >=1.17 {
        net.minecraftforge.fml.ModLoadingContext.get().registerExtensionPoint(net.minecraftforge.fml.IExtensionPoint.DisplayTest.class,
            () -> new net.minecraftforge.fml.IExtensionPoint.DisplayTest(() -> net.minecraftforge.network.NetworkConstants.IGNORESERVERONLY, (version, network) -> true));
        //?} else {
        /^net.minecraftforge.fml.ModLoadingContext.get().registerExtensionPoint(net.minecraftforge.fml.ExtensionPoint.DISPLAYTEST,
            () -> org.apache.commons.lang3.tuple.Pair.of(() -> net.minecraftforge.fml.network.FMLNetworkConstants.IGNORESERVERONLY, (version, network) -> true));
        ^///?}
        ImmersiveLanterns.init(this);
        FMLJavaModLoadingContext.get().getModEventBus().addListener((InterModEnqueueEvent event) -> {
            if (isModLoaded("curios")) InterModComms.sendTo("curios", "register_type", AccessorySlots::curiosBelt);
        });
        if (isClient()) ImmersiveLanternsClient.init();
    }

    @Override
    public String loader() {
        return "forge";
    }

    @Override
    public boolean isClient() {
        return FMLEnvironment.dist == Dist.CLIENT;
    }

    @Override
    public Path gameDir() {
        return FMLPaths.GAMEDIR.get();
    }

    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }
}
*///?}
