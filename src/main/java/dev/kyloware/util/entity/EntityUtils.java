package dev.kyloware.util.entity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class EntityUtils {
    private EntityUtils() {
    }

    public static float getPlayerHealthWithAbsorption() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return 0;
        }
        return player.getHealth() + player.getAbsorptionAmount();
    }
}