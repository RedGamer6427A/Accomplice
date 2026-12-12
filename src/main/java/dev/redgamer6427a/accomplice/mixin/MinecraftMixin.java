package dev.redgamer6427a.accomplice.mixin;

import dev.redgamer6427a.accomplice.util.Outlines;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Inject(method = "shouldEntityAppearGlowing", at = @At(value = "TAIL"), cancellable = true)
    public void shouldOutline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        Outlines.shouldOutline(entity, cir);
    }
}
