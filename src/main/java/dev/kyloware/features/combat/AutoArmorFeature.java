package dev.kyloware.features.combat;

import dev.kyloware.feature.Feature;
import dev.kyloware.feature.FeatureCategory;
import dev.kyloware.option.BoolOption;
import dev.kyloware.option.ChoiceOption;
import dev.kyloware.option.RangeOption;
import dev.kyloware.signal.Subscribe;
import dev.kyloware.signals.GameTickSignal;
import dev.kyloware.ui.screens.ControlScreen;
import dev.kyloware.util.ElapsedTimer;
import dev.kyloware.util.inventory.ArmorSlot;
import dev.kyloware.util.inventory.EnchantmentUtils;
import dev.kyloware.util.inventory.InventoryUtils;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.Equippable;

import java.util.ArrayList;
import java.util.List;

public class AutoArmorFeature extends Feature {
    private final RangeOption frequencyOption;
    private final RangeOption delayOption;
    private final BoolOption safeOption;
    private final RangeOption safeAmountOption;
    private final BoolOption preferencesOption;
    private final ChoiceOption<HelmetChoice> helmetOption;
    private final BoolOption goldenBootsOption;
    private final ChoiceOption<BlastChoice> blastOption;
    private final BoolOption bindingCurseOption;
    private final BoolOption thornsOption;
    private final BoolOption elytraOption;
    private final ElapsedTimer swapDelayTimer = new ElapsedTimer();

    public AutoArmorFeature() {
        super("AutoArmor", "Equips the best armor in your inventory for you.", FeatureCategory.COMBAT);
        this.frequencyOption = this.add(new RangeOption("Frequency", 1, 1, 4, 1));
        this.delayOption = this.add(new RangeOption("Delay", 50, 0, 500, 10));
        this.safeOption = this.add(new BoolOption("Safe", false));
        this.safeAmountOption = this.add(new RangeOption("SafeAmount", 5, 1, 100, 1));
        this.preferencesOption = this.add(new BoolOption("Preferences", false));
        this.helmetOption = this.add(new ChoiceOption<>("Helmet", HelmetChoice.BEST));
        this.goldenBootsOption = this.add(new BoolOption("GoldenBoots", false));
        this.blastOption = this.add(new ChoiceOption<>("Blast", BlastChoice.LEGS));
        this.bindingCurseOption = this.add(new BoolOption("BindingCurse", false));
        this.thornsOption = this.add(new BoolOption("Thorns", false));
        this.elytraOption = this.add(new BoolOption("Elytra", false));

        this.safeAmountOption.addVisibilityPredicate(v -> this.safeOption.getValue());
        this.helmetOption.addVisibilityPredicate(v -> this.preferencesOption.getValue());
        this.goldenBootsOption.addVisibilityPredicate(v -> this.preferencesOption.getValue());
        this.blastOption.addVisibilityPredicate(v -> this.preferencesOption.getValue());
        this.bindingCurseOption.addVisibilityPredicate(v -> this.preferencesOption.getValue());
        this.thornsOption.addVisibilityPredicate(v -> this.preferencesOption.getValue());
        this.elytraOption.addVisibilityPredicate(v -> this.preferencesOption.getValue());
    }

    @Override
    public void onEnable() {
        this.swapDelayTimer.reset();
    }

    @Subscribe
    private void onTick(GameTickSignal signal) {
        if (!signal.getPhase().isPre()) {
            return;
        }
        if (this.isWorldUnavailable()) {
            return;
        }
        if (!this.swapDelayTimer.hasElapsed(this.delayOption.getValue().longValue())) {
            return;
        }
        if (MC.screen != null && !(MC.screen instanceof InventoryScreen) && !(MC.screen instanceof ControlScreen)) {
            return;
        }
        if (!InventoryUtils.getCarriedStack().isEmpty()) {
            return;
        }
        List<ArmorChange> changes = this.collectChanges();
        if (changes.isEmpty()) {
            return;
        }
        int applied = 0;
        int frequency = this.frequencyOption.getValue().intValue();
        for (ArmorChange change : changes) {
            InventoryUtils.swapSlotsWithPickup(change.fromMenuSlot(), change.toMenuSlot());
            applied++;
            if (applied >= frequency) {
                break;
            }
        }
        this.swapDelayTimer.reset();
    }

    private List<ArmorChange> collectChanges() {
        List<ArmorChange> changes = new ArrayList<>();
        AbstractContainerMenu menu = MC.player.inventoryMenu;
        for (ArmorSlot slot : ArmorSlot.values()) {
            ItemStack equipped = menu.getSlot(slot.menuSlot).getItem();
            if (EnchantmentUtils.hasEnchantment(Enchantments.BINDING_CURSE, equipped)) {
                continue;
            }
            double bestScore = this.scoreArmor(equipped, slot);
            int bestMenuSlot = slot.menuSlot;
            for (int menuSlot = 9; menuSlot <= 44; menuSlot++) {
                ItemStack candidate = menu.getSlot(menuSlot).getItem();
                double score = this.scoreArmor(candidate, slot);
                if (score > bestScore) {
                    bestScore = score;
                    bestMenuSlot = menuSlot;
                }
            }
            if (bestMenuSlot != slot.menuSlot && bestScore > -1) {
                changes.add(new ArmorChange(bestMenuSlot, slot.menuSlot));
            }
        }
        return changes;
    }

    private double scoreArmor(ItemStack stack, ArmorSlot slot) {
        if (stack.isEmpty()) {
            return -1;
        }
        if (stack.is(Items.SHIELD)) {
            return -1;
        }
        if (!this.bindingCurseOption.getValue() && EnchantmentUtils.hasEnchantment(Enchantments.BINDING_CURSE, stack)) {
            return -1;
        }
        int safeAmount = this.safeAmountOption.getValue().intValue();
        if (this.safeOption.getValue() && InventoryUtils.getDurabilityPercent(stack) < safeAmount) {
            return -1;
        }
        if (stack.is(Items.ELYTRA) && slot == ArmorSlot.CHESTPLATE) {
            if (InventoryUtils.getDurabilityPercent(stack) <= 1) {
                return -1;
            }
            double score = 1.0;
            if (this.elytraOption.getValue()) {
                score *= 9999.0;
            }
            if (stack.isEnchanted()) {
                score += EnchantmentUtils.getLevel(Enchantments.UNBREAKING, stack);
                score += EnchantmentUtils.getLevel(Enchantments.MENDING, stack);
            }
            return score;
        }
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null) {
            return -1;
        }
        if (!equippable.canBeEquippedBy(EntityType.PLAYER)) {
            return -1;
        }
        if (equippable.slot() != slot.equipmentSlot) {
            return -1;
        }
        if (stack.getItem() instanceof BlockItem) {
            return -1;
        }
        double score = 0.0;
        if (slot == ArmorSlot.HELMET) {
            HelmetChoice helmet = this.helmetOption.getValue();
            if (helmet == HelmetChoice.TURTLE && stack.is(Items.TURTLE_HELMET)) {
                score = 9999.0;
            }
            if (helmet == HelmetChoice.GOLD && stack.is(Items.GOLDEN_HELMET)) {
                score = 9999.0;
            }
        }
        if (slot == ArmorSlot.BOOTS && this.goldenBootsOption.getValue() && stack.is(Items.GOLDEN_BOOTS)) {
            score = 9999.0;
        }
        ItemAttributeModifiers modifiers = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (modifiers != null) {
            for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
                if (entry.attribute() == Attributes.ARMOR || entry.attribute() == Attributes.ARMOR_TOUGHNESS) {
                    score += entry.modifier().amount() * 10.0;
                }
            }
        }
        if (stack.isEnchanted()) {
            boolean blast = this.shouldUseBlastProtection(slot);
            for (var entry : stack.getEnchantments().entrySet()) {
                Holder<Enchantment> holder = entry.getKey();
                int level = entry.getIntValue();
                if (holder.is(EnchantmentTags.CURSE)) {
                    continue;
                }
                if (holder.is(blast ? Enchantments.BLAST_PROTECTION : Enchantments.PROTECTION)) {
                    score += level * 3;
                } else if (holder.is(Enchantments.THORNS)) {
                    if (!this.thornsOption.getValue()) {
                        score -= 1;
                    }
                } else {
                    score += level * 0.1;
                }
            }
        }
        return score;
    }

    private boolean shouldUseBlastProtection(ArmorSlot slot) {
        BlastChoice choice = this.blastOption.getValue();
        return switch (choice) {
            case NONE -> false;
            case ALL -> true;
            case LEGS -> slot == ArmorSlot.LEGGINGS;
            case SMART -> slot == ArmorSlot.LEGGINGS || slot == ArmorSlot.BOOTS;
        };
    }

    private record ArmorChange(int fromMenuSlot, int toMenuSlot) {
    }
}