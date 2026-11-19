package dev.redgamer6427a.accomplice.mixin;

import net.minecraft.world.entity.Display;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Display.TextDisplay.class)
public interface TextDisplayAccessor {
    @Accessor("clientDisplayCache")
    void setClientDisplayCache(@Nullable Display.TextDisplay.CachedInfo info);
}