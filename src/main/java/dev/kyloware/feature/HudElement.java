package dev.kyloware.feature;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.kyloware.signal.Subscribe;
import dev.kyloware.signals.HudDrawSignal;

public abstract class HudElement extends Feature {
    protected int x = 6;
    protected int y = 6;
    protected int width = 0;
    protected int height = 0;
    protected boolean customPosition = false;

    protected HudElement(String name, String description) {
        super(name, description, FeatureCategory.CLIENT);
    }

    public int getX() { return this.x; }
    public int getY() { return this.y; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public int getWidth() { return this.width; }
    public int getHeight() { return this.height; }
    public boolean isCustomPosition() { return this.customPosition; }
    public void setCustomPosition(boolean customPosition) { this.customPosition = customPosition; }

    @Subscribe
    private void onHudDraw(HudDrawSignal signal) {
        if (this.isToggled()) this.render(signal);
    }

    protected abstract void render(HudDrawSignal signal);

    @Override
    public void fromJson(JsonElement json) {
        super.fromJson(json);
        if (json instanceof JsonObject object) {
            if (object.has("x")) this.x = object.get("x").getAsInt();
            if (object.has("y")) this.y = object.get("y").getAsInt();
            if (object.has("customPosition")) this.customPosition = object.get("customPosition").getAsBoolean();
        }
    }

    @Override
    public JsonElement toJson() {
        JsonElement element = super.toJson();
        if (element instanceof JsonObject object) {
            object.addProperty("x", this.x);
            object.addProperty("y", this.y);
            object.addProperty("customPosition", this.customPosition);
        }
        return element;
    }
}