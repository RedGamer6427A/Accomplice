package dev.redgamer6427a.accomplice.mixin;

import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.model.GameState;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerTabOverlay.class)
public class PlayerTabOverlayMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void hideTabList(CallbackInfo ci) {
        if (Accomplice.isEnabled() && (Accomplice.getState() == GameState.END || Accomplice.getState() == GameState.PLAYING)) {
            ci.cancel();
        }
    }
}