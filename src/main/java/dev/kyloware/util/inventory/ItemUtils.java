package dev.kyloware.util.inventory;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;

public final class ItemUtils {
    private ItemUtils() {
    }

    public static boolean isSword(ItemStack stack) {
        return stack.is(ItemTags.SWORDS);
    }
}