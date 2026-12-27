package dev.kyloware.mixin;

import dev.kyloware.client.GameAccess;
import dev.kyloware.signal.Phase;
import dev.kyloware.signals.GameTickSignal;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void kyloware$tickHead(CallbackInfo ci) {
        GameAccess.SIGNALS.dispatch(new GameTickSignal(Phase.PRE));
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void kyloware$tickReturn(CallbackInfo ci) {
        GameAccess.SIGNALS.dispatch(new GameTickSignal(Phase.POST));
    }
}