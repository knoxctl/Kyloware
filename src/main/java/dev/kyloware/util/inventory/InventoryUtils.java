package dev.kyloware.util.inventory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

public final class InventoryUtils {
    private InventoryUtils() {
    }

    public static AbstractContainerMenu menu() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player == null ? null : player.containerMenu;
    }

    public static ItemStack getCarriedStack() {
        AbstractContainerMenu menu = menu();
        return menu == null ? ItemStack.EMPTY : menu.getCarried();
    }

    public static void clickSlot(int slot, int button, ClickType clickType) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.gameMode == null) {
            return;
        }
        mc.gameMode.handleInventoryMouseClick(player.containerMenu.containerId, slot, button, clickType, player);
    }

    public static void swapSlotsWithPickup(int slotA, int slotB) {
        AbstractContainerMenu menu = menu();
        if (menu == null) {
            return;
        }
        if (slotA < 0 || slotA >= menu.slots.size() || slotB < 0 || slotB >= menu.slots.size()) {
            return;
        }
        if (!menu.getCarried().isEmpty()) {
            return;
        }
        clickSlot(slotA, 0, ClickType.PICKUP);
        clickSlot(slotB, 0, ClickType.PICKUP);
        clickSlot(slotA, 0, ClickType.PICKUP);
    }

    public static boolean isInventoryFull() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return true;
        }
        for (int i = 0; i < 36; i++) {
            if (player.getInventory().getItem(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public static int findMenuSlot(Item item) {
        AbstractContainerMenu menu = menu();
        if (menu == null) {
            return -1;
        }
        for (int i = 0; i < menu.slots.size(); i++) {
            if (menu.getSlot(i).getItem().is(item)) {
                return i;
            }
        }
        return -1;
    }

    public static int countItems(Predicate<ItemStack> predicate) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return 0;
        }
        int count = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && predicate.test(stack)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    public static int getDurabilityPercent(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem()) {
            return 100;
        }
        int max = stack.getMaxDamage();
        if (max <= 0) {
            return 100;
        }
        int remaining = max - stack.getDamageValue();
        return (int) Math.round(remaining * 100.0 / max);
    }
}