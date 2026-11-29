package dev.redgamer6427a.accomplice.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.feature.core.Feature;
import net.minecraft.client.renderer.entity.DisplayRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DisplayRenderer.TextDisplayRenderer.class)
public class MixinTextDisplayRenderer {

    @WrapOperation(
            method = "extractRenderState(Lnet/minecraft/world/entity/Display$TextDisplay;Lnet/minecraft/client/renderer/entity/state/TextDisplayEntityRenderState;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Display$TextDisplay;cacheDisplay(Lnet/minecraft/world/entity/Display$TextDisplay$LineSplitter;)Lnet/minecraft/world/entity/Display$TextDisplay$CachedInfo;")
    )
    private Display.TextDisplay.CachedInfo wrapCacheDisplay(
            Display.TextDisplay textDisplay,
            Display.TextDisplay.LineSplitter splitter,
            Operation<Display.TextDisplay.CachedInfo> original
    ) {
        if (!(textDisplay.getVehicle() instanceof Player)) return original.call(textDisplay, splitter);

        ((dev.redgamer6427a.accomplice.mixin.TextDisplayAccessor) textDisplay).setClientDisplayCache(null);

        final Component[] text = {textDisplay.getText()};

        Accomplice.getFeaturesService().getFeatures().stream().filter(Feature::shouldRun).forEach(feature -> text[0] = feature.onEditNameTag(text[0]));

        Display.TextDisplay.LineSplitter wrappedSplitter = (component, width) -> splitter.split(text[0], width);
        return original.call(textDisplay, wrappedSplitter);
    }
}