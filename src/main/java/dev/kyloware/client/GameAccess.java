package dev.kyloware.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.kyloware.signal.SignalBus;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface GameAccess {
    Logger LOGGER = LoggerFactory.getLogger("KyloWare");
    Minecraft MC = Minecraft.getInstance();
    Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    SignalBus SIGNALS = new SignalBus();

    default boolean isWorldUnavailable() {
        return MC.player == null || MC.level == null;
    }
}