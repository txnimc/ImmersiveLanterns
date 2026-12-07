package toni.immersivelanterns.compat;

import net.minecraft.core.BlockPos;
import toni.sodiumdynamiclights.SodiumDynamicLights;

/** What Sodium Dynamic Lights shows, for the playtests. Only loaded (by name) when that mod is installed. */
public final class DynamicLights {
    private DynamicLights() {
    }

    /** The dynamic light at a position, 0 to 15. */
    public static double lightAt(BlockPos pos) {
        return SodiumDynamicLights.get().getDynamicLightLevel(pos);
    }
}
