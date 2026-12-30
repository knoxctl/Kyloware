package dev.kyloware.util.inventory;

import net.minecraft.world.entity.EquipmentSlot;

public enum ArmorSlot {
    HELMET(5, EquipmentSlot.HEAD),
    CHESTPLATE(6, EquipmentSlot.CHEST),
    LEGGINGS(7, EquipmentSlot.LEGS),
    BOOTS(8, EquipmentSlot.FEET);

    public final int menuSlot;
    public final EquipmentSlot equipmentSlot;

    ArmorSlot(int menuSlot, EquipmentSlot equipmentSlot) {
        this.menuSlot = menuSlot;
        this.equipmentSlot = equipmentSlot;
    }
}