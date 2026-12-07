package toni.immersivelanterns.foundation.config;

import toni.immersivelanterns.ImmersiveLanterns;
import toni.lib.config.ConfigBase;
import toni.lib.config.ConfigType;

/** config/immersivelanterns-client.toml, read and written by TxniLib's ConfigBase. */
public class AllConfigs {
    private static CClient client;

    public static CClient client() {
        return client;
    }

    public static void register() {
        if (client == null) client = ConfigBase.register(ImmersiveLanterns.MOD_ID, ConfigType.CLIENT, CClient::new);
    }
}
