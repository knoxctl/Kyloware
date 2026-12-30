package dev.kyloware.features.combat;

import dev.kyloware.feature.Feature;
import dev.kyloware.feature.FeatureCategory;
import dev.kyloware.option.BoolOption;
import dev.kyloware.option.ChoiceOption;
import dev.kyloware.option.RangeOption;
import dev.kyloware.signal.Subscribe;
import dev.kyloware.signals.GameTickSignal;
import dev.kyloware.util.ElapsedTimer;
import dev.kyloware.util.entity.EntityUtils;
import dev.kyloware.util.entity.PlayerStateUtils;
import dev.kyloware.util.inventory.InventoryUtils;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class OffhandFeature extends Feature {
    private final ChoiceOption<OffhandItemChoice> itemOption;
    private final RangeOption delayOption;
    private final RangeOption healthOption;
    private final BoolOption elytraOption;
    private final BoolOption directSwapOption;
    private final BoolOption containersOption;
    private final BoolOption crappleOption;
    private final ElapsedTimer swapDelayTimer = new ElapsedTimer();

    public OffhandFeature() {
        super("Offhand", "Manages your offhand automatically.", FeatureCategory.COMBAT);
        this.itemOption = this.add(new ChoiceOption<>("Item", OffhandItemChoice.TOTEM));
        this.delayOption = this.add(new RangeOption("Delay", 25, 0, 500, 5));
        this.healthOption = this.add(new RangeOption("Health", 16.0, 0.0, 36.0, 0.5));
        this.elytraOption = this.add(new BoolOption("Elytra", true));
        this.directSwapOption = this.add(new BoolOption("1.17+", true));
        this.containersOption = this.add(new BoolOption("Containers", true));
        this.crappleOption = this.add(new BoolOption("Crapple", false));
        this.crappleOption.addVisibilityPredicate(v -> this.itemOption.getValue() == OffhandItemChoice.GAPPLE);
    }

    @Override
    public void onEnable() {
        this.swapDelayTimer.reset();
    }

    @Override
    public String getInfo() {
        return this.itemOption.getValue().getName();
    }

    @Subscribe
    private void onTick(GameTickSignal signal) {
        if (!signal.getPhase().isPre()) {
            return;
        }
        if (this.isWorldUnavailable()) {
            return;
        }
        if (MC.player == null || MC.player.tickCount <= 1) {
            return;
        }
        this.updateOffhand();
    }

    private void updateOffhand() {
        if (!this.swapDelayTimer.hasElapsed(this.delayOption.getValue().longValue())) {
            return;
        }
        if (MC.screen instanceof ShulkerBoxScreen || MC.screen instanceof ContainerScreen) {
            if (!this.containersOption.getValue()) {
                return;
            }
        }
        OffhandItemChoice choice = this.selectChoice();
        int slot = choice.findContainerSlot(this.crappleOption.getValue());
        if (slot == -1) {
            return;
        }
        boolean swapped = false;
        if (this.directSwapOption.getValue() && InventoryUtils.getCarriedStack().isEmpty()) {
            InventoryUtils.clickSlot(slot, 40, ClickType.SWAP);
            swapped = true;
        } else if (MC.player.containerMenu == MC.player.inventoryMenu) {
            InventoryUtils.swapSlotsWithPickup(slot, 45);
            swapped = true;
        }
        if (swapped) {
            this.swapDelayTimer.reset();
        }
    }

    private OffhandItemChoice selectChoice() {
        float health = EntityUtils.getPlayerHealthWithAbsorption();
        boolean lowHealth = health <= this.healthOption.getValue().floatValue();
        boolean elytra = this.elytraOption.getValue() && PlayerStateUtils.isLocalWearingElytra();
        if (lowHealth || elytra) {
            return OffhandItemChoice.TOTEM;
        }
        if (!this.hasTotem()) {
            return this.itemOption.getValue();
        }
        OffhandItemChoice configured = this.itemOption.getValue();
        Item item = configured.getItem(this.crappleOption.getValue());
        if (item != null && InventoryUtils.countItems(stack -> stack.is(item)) > 0) {
            return configured;
        }
        return OffhandItemChoice.TOTEM;
    }

    private boolean hasTotem() {
        if (MC.player == null) {
            return false;
        }
        for (var slot : MC.player.inventoryMenu.slots) {
            if (slot.getItem().is(Items.TOTEM_OF_UNDYING)) {
                return true;
            }
        }
        return false;
    }
}