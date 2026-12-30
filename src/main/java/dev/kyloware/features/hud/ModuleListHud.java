package dev.kyloware.features.hud;

import dev.kyloware.client.ClientServices;
import dev.kyloware.client.LabeledEntry;
import dev.kyloware.feature.Feature;
import dev.kyloware.feature.HudElement;
import dev.kyloware.option.BoolOption;
import dev.kyloware.option.ChoiceOption;
import dev.kyloware.signals.HudDrawSignal;
import dev.kyloware.ui.UiStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ModuleListHud extends HudElement {
    public enum Position implements LabeledEntry {
        TOP_LEFT("TopLeft"), TOP_CENTER("TopCenter"), TOP_RIGHT("TopRight"),
        CENTER_LEFT("CenterLeft"), CENTER("Center"), CENTER_RIGHT("CenterRight"),
        BOTTOM_LEFT("BottomLeft"), BOTTOM_CENTER("BottomCenter"), BOTTOM_RIGHT("BottomRight");

        private final String name;
        Position(String name) { this.name = name; }
        @Override public String getName() { return name; }
        @Override public String toString() { return name; }
    }

    public enum Sort implements LabeledEntry {
        LENGTH("Length"), ALPHABET("Alphabet"), ENABLE_ORDER("EnableOrder"), NONE("None");

        private final String name;
        Sort(String name) { this.name = name; }
        @Override public String getName() { return name; }
        @Override public String toString() { return name; }
    }

    public enum Align implements LabeledEntry {
        LEFT("Left"), CENTER("Center"), RIGHT("Right");

        private final String name;
        Align(String name) { this.name = name; }
        @Override public String getName() { return name; }
        @Override public String toString() { return name; }
    }

    private final ChoiceOption<Position> positionOption;
    private final ChoiceOption<Sort> sortOption;
    private final BoolOption reverseOption;
    private final BoolOption autoAlignOption;
    private final ChoiceOption<Align> alignOption;

    public ModuleListHud() {
        super("ModuleList", "Displays enabled features.");
        this.positionOption = this.add(new ChoiceOption<>("Position", Position.TOP_RIGHT));
        this.sortOption = this.add(new ChoiceOption<>("Sort", Sort.LENGTH));
        this.reverseOption = this.add(new BoolOption("Reverse", false));
        this.autoAlignOption = this.add(new BoolOption("AutoAlign", true));
        this.alignOption = this.add(new ChoiceOption<>("Align", Align.CENTER));
        this.alignOption.addVisibilityPredicate(v -> !this.autoAlignOption.getValue());
    }

    private static boolean isLeft(Position p) {
        return p == Position.TOP_LEFT || p == Position.CENTER_LEFT || p == Position.BOTTOM_LEFT;
    }

    private static boolean isRight(Position p) {
        return p == Position.TOP_RIGHT || p == Position.CENTER_RIGHT || p == Position.BOTTOM_RIGHT;
    }

    private static boolean isTop(Position p) {
        return p == Position.TOP_LEFT || p == Position.TOP_CENTER || p == Position.TOP_RIGHT;
    }

    private static boolean isBottom(Position p) {
        return p == Position.BOTTOM_LEFT || p == Position.BOTTOM_CENTER || p == Position.BOTTOM_RIGHT;
    }

    @Override
    protected void render(HudDrawSignal signal) {
        if (ClientServices.featureRegistry == null) return;
        GuiGraphics g = signal.getGraphics();
        List<Feature> active = new ArrayList<>();
        for (Feature f : ClientServices.featureRegistry.getAll()) {
            if (!f.isToggled() || !f.isDrawn() || f == this || f instanceof HudElement) continue;
            active.add(f);
        }
        if (active.isEmpty()) { this.width = 0; this.height = 0; return; }

        Sort sort = this.sortOption.getValue();
        switch (sort) {
            case LENGTH -> active.sort(Comparator.comparingInt((Feature f) -> -MC.font.width(f.getName())).thenComparing(Feature::getName));
            case ALPHABET -> active.sort(Comparator.comparing(Feature::getName));
            case ENABLE_ORDER -> active.sort(Comparator.comparingLong(Feature::getLastEnabledAt).reversed());
            case NONE -> {}
        }

        Position pos = this.positionOption.getValue();
        boolean bottom = isBottom(pos);
        boolean verticalCenter = pos == Position.CENTER_LEFT || pos == Position.CENTER || pos == Position.CENTER_RIGHT;

        if (!this.customPosition && (bottom || verticalCenter)) {
            Collections.reverse(active);
        }
        if (this.reverseOption.getValue()) {
            Collections.reverse(active);
        }

        int maxWidth = 0;
        for (Feature f : active) maxWidth = Math.max(maxWidth, MC.font.width(f.getName()));
        this.width = maxWidth;
        this.height = active.size() * 12;

        int baseX;
        if (isLeft(pos)) baseX = 4;
        else if (isRight(pos)) baseX = g.guiWidth() - maxWidth - 4;
        else baseX = (g.guiWidth() - maxWidth) / 2;

        int baseY;
        if (isTop(pos)) baseY = 4;
        else if (bottom) baseY = g.guiHeight() - this.height - 4;
        else baseY = (g.guiHeight() - this.height) / 2;

        if (!this.customPosition) {
            this.x = baseX;
            this.y = baseY;
        }
        baseX = this.x;
        baseY = this.y;

        Align align;
        if (this.autoAlignOption.getValue()) {
            align = isLeft(pos) ? Align.LEFT : (isRight(pos) ? Align.RIGHT : Align.CENTER);
        } else {
            align = this.alignOption.getValue();
        }

        int rowY = baseY;
        for (Feature f : active) {
            String text = f.getName();
            int textW = MC.font.width(text);
            int textX;
            if (align == Align.LEFT) textX = baseX;
            else if (align == Align.RIGHT) textX = baseX + maxWidth - textW;
            else textX = baseX + (maxWidth - textW) / 2;
            g.drawString(MC.font, Component.literal(text), textX, rowY, UiStyle.text(), true);
            rowY += 12;
        }
    }
}