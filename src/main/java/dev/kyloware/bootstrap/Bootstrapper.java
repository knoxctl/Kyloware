package dev.kyloware.bootstrap;

import dev.kyloware.KyloWare;
import dev.kyloware.client.ClientServices;
import dev.kyloware.config.ConfigManager;
import dev.kyloware.features.hud.CoordsHud;
import dev.kyloware.features.hud.ModuleListHud;
import dev.kyloware.features.hud.TotemsHud;
import dev.kyloware.features.hud.WatermarkHud;
import dev.kyloware.features.movement.SprintFeature;
import dev.kyloware.registry.FeatureRegistry;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

public final class Bootstrapper {
    private boolean clientBooted;

    public void bootClient() {
        verifyEnvironment();
        if (this.clientBooted) {
            return;
        }

        ClientServices.featureRegistry = new FeatureRegistry();
        FeatureRegistry registry = ClientServices.featureRegistry;

        registry.register(new SprintFeature());

        WatermarkHud watermark = new WatermarkHud();
        registry.register(watermark);
        watermark.enable();

        CoordsHud coords = new CoordsHud();
        registry.register(coords);
        coords.enable();

        TotemsHud totems = new TotemsHud();
        registry.register(totems);
        totems.enable();

        ModuleListHud moduleList = new ModuleListHud();
        registry.register(moduleList);
        moduleList.enable();

        ClientServices.configManager = new ConfigManager();
        ClientServices.configManager.load();

        this.clientBooted = true;
        KyloWare.LOGGER.info("KyloWare client initialization completed.");
    }

    private static void verifyEnvironment() {
        FabricLoader fabric = FabricLoader.getInstance();
        if (fabric.getEnvironmentType() != EnvType.CLIENT || Runtime.version().feature() < 21) {
            throw new IllegalStateException("KyloWare requires the Fabric client environment and Java 21 or newer.");
        }
        String minecraft = fabric.getModContainer("minecraft")
                .orElseThrow(() -> new IllegalStateException("Minecraft mod container is missing."))
                .getMetadata()
                .getVersion()
                .getFriendlyString();
        if (!"1.21.11".equals(minecraft)) {
            throw new IllegalStateException("KyloWare requires Minecraft 1.21.11; found " + minecraft);
        }
    }
}