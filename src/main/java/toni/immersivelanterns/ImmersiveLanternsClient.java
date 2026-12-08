package toni.immersivelanterns;

import toni.immersivelanterns.platform.Platform;

/** Client-only setup, called by each loader's client entry after {@link ImmersiveLanterns#init}. Never runs on a dedicated server. */
public final class ImmersiveLanternsClient {
    private ImmersiveLanternsClient() {
    }

    public static void init() {
        toni.immersivelanterns.foundation.config.AllConfigs.register();
        ImmersiveLanterns.LOG.info("{} client ready", ImmersiveLanterns.NAME);
    }
}
