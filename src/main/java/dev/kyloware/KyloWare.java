package dev.kyloware;

import dev.kyloware.bootstrap.Bootstrapper;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class KyloWare implements ClientModInitializer {
    public static final String MOD_ID = "kyloware";
    public static final String NAME = "KyloWare";
    public static final String VERSION = FabricLoader.getInstance()
            .getModContainer(MOD_ID)
            .orElseThrow(() -> new IllegalStateException("KyloWare mod metadata is missing"))
            .getMetadata()
            .getVersion()
            .getFriendlyString();
    public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

    private static final Bootstrapper BOOTSTRAPPER = new Bootstrapper();

    @Override
    public void onInitializeClient() {
        BOOTSTRAPPER.bootClient();
    }
}