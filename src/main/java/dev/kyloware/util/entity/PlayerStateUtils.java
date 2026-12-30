package dev.kyloware.util.entity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;

public final class PlayerStateUtils {
    private PlayerStateUtils() {
    }

    public static boolean isFallFlying() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.isFallFlying();
    }

    public static boolean isWearingElytra(LocalPlayer player) {
        return player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA);
    }

    public static boolean isLocalWearingElytra() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && isWearingElytra(player);
    }

    public static boolean isInLiquid(LocalPlayer player) {
        return player.isInWater() || player.isInLava();
    }
}