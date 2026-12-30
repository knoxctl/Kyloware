package dev.kyloware.bootstrap;

import dev.kyloware.KyloWare;
import dev.kyloware.capes.CapeManager;
import dev.kyloware.client.ClientServices;
import dev.kyloware.config.ConfigManager;
import dev.kyloware.features.client.CapesFeature;
import dev.kyloware.features.client.ColorsFeature;
import dev.kyloware.features.client.KeybindsFeature;
import dev.kyloware.features.client.NotificationsFeature;
import dev.kyloware.features.client.UiFeature;
import dev.kyloware.features.combat.AutoArmorFeature;
import dev.kyloware.features.combat.OffhandFeature;
import dev.kyloware.features.hud.CoordsHud;
import dev.kyloware.features.hud.ModuleListHud;
import dev.kyloware.features.hud.TotemsHud;
import dev.kyloware.features.hud.WatermarkHud;
import dev.kyloware.features.movement.SprintFeature;
import dev.kyloware.features.render.AllVisionFeature;
import dev.kyloware.features.render.BlurFeature;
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

        ClientServices.uiFeature = new UiFeature();
        registry.register(ClientServices.uiFeature);
        ClientServices.uiFeature.enable();

        ClientServices.keybindsFeature = new KeybindsFeature();
        registry.register(ClientServices.keybindsFeature);
        ClientServices.keybindsFeature.enable();

        ClientServices.colorsFeature = new ColorsFeature();
        registry.register(ClientServices.colorsFeature);
        ClientServices.colorsFeature.enable();

        ClientServices.capesFeature = new CapesFeature();
        registry.register(ClientServices.capesFeature);
        ClientServices.capesFeature.enable();

        ClientServices.notificationsFeature = new NotificationsFeature();
        registry.register(ClientServices.notificationsFeature);
        ClientServices.notificationsFeature.enable();

        ClientServices.blurFeature = new BlurFeature();
        registry.register(ClientServices.blurFeature);
        ClientServices.blurFeature.enable();

        ClientServices.allVisionFeature = new AllVisionFeature();
        registry.register(ClientServices.allVisionFeature);

        registry.register(new SprintFeature());
        registry.register(new OffhandFeature());
        registry.register(new AutoArmorFeature());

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
        CapeManager.reload();

        this.clientBooted = true;
        KyloWare.LOGGER.info("KyloWare client initialization complete.");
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