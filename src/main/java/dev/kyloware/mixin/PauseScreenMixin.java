package dev.kyloware.mixin;

import dev.kyloware.ui.screens.ControlScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public class PauseScreenMixin {
    @Inject(method = "init", at = @At("TAIL"))
    private void kyloware$addButton(CallbackInfo ci) {
        PauseScreen self = (PauseScreen) (Object) this;
        int w = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        int h = Minecraft.getInstance().getWindow().getGuiScaledHeight();
        int x = w / 2 - 100;
        int y = h - 40;
        Button button = Button.builder(Component.literal("KyloWare"), b -> Minecraft.getInstance().setScreen(new ControlScreen()))
                .bounds(x, y, 200, 20).build();
        ((ScreenInvoker) self).kyloware$addWidget(button);
    }
}