package dev.redgamer6427a.accomplice.mixin;

import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.model.GameState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class HudMixin {

    @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    public void hideSidebar(GuiGraphicsExtractor graphics, Objective objective, CallbackInfo ci) {

        if (!Accomplice.isEnabled() || !Minecraft.getInstance().options.keyPlayerList.isDown() || Minecraft.getInstance().player == null || (Accomplice.getState() != GameState.PLAYING && Accomplice.getState() != GameState.END))
            return;
        ci.cancel();

    }

}
