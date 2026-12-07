package toni.immersivelanterns.platform.forge;

// Forge 1.20.1 (ModDevGradle Legacy). Later versions are NeoForge only.
//? forge {
/*import toni.immersivelanterns.ImmersiveLanterns;
import toni.immersivelanterns.ImmersiveLanternsClient;
import toni.immersivelanterns.platform.Platform;
import java.nio.file.Path;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod(ImmersiveLanterns.MOD_ID)
public final class ForgeEntry implements Platform {
    public ForgeEntry() {
        ImmersiveLanterns.init(this);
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
