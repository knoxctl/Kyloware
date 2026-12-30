package dev.kyloware.features.combat;

import dev.kyloware.client.LabeledEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public enum OffhandItemChoice implements LabeledEntry {
    TOTEM("Totem", Items.TOTEM_OF_UNDYING),
    CRYSTAL("Crystal", Items.END_CRYSTAL),
    GAPPLE("Gapple", Items.GOLDEN_APPLE) {
        @Override
        public Item getItem(boolean useCrapple) {
            return useCrapple ? Items.GOLDEN_APPLE : Items.ENCHANTED_GOLDEN_APPLE;
        }
    };

    private final String displayName;
    private final Item defaultItem;

    OffhandItemChoice(String displayName, Item defaultItem) {
        this.displayName = displayName;
        this.defaultItem = defaultItem;
    }

    public Item getItem(boolean useCrapple) {
        return this.defaultItem;
    }

    @Override
    public String getName() {
        return this.displayName;
    }

    @Override
    public String toString() {
        return this.displayName;
    }

    public int findContainerSlot(boolean useCrapple) {
        Item item = this.getItem(useCrapple);
        if (item == null) {
            return -1;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return -1;
        }
        if (player.getOffhandItem().is(item)) {
            return -1;
        }
        AbstractContainerMenu menu = player.containerMenu;
        if (menu == null) {
            return -1;
        }
        for (int i = 0; i < menu.slots.size(); i++) {
            Slot slot = menu.getSlot(i);
            if (slot.getItem().is(item)) {
                if (menu == player.inventoryMenu && i >= 5 && i <= 8) {
                    continue;
                }
                return i;
            }
        }
        return -1;
    }
}