package dev.redgamer6427a.accomplice.mixin;

import dev.redgamer6427a.accomplice.feature.core.FeatureManager;
import dev.redgamer6427a.accomplice.util.SidebarTitle;
import dev.redgamer6427a.accomplice.util.TabManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @Inject(method = "handleTabListCustomisation", at = @At("TAIL"))
    private void onHeaderFooter(ClientboundTabListPacket packet, CallbackInfo ci) {
        TabManager.handleTabUpdate(packet.header());
    }

    @Inject(method = "handleAddObjective", at = @At("TAIL"))
    private void onObjective(ClientboundSetObjectivePacket packet, CallbackInfo ci) {
        readTitle();
    }

    @Inject(method = "handleSetDisplayObjective", at = @At("TAIL"))
    private void onDisplay(ClientboundSetDisplayObjectivePacket packet, CallbackInfo ci) {
        if (packet.getSlot() == DisplaySlot.SIDEBAR) readTitle();
    }

    @Unique
    private void readTitle() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Objective obj = mc.level.getScoreboard().getDisplayObjective(DisplaySlot.SIDEBAR);
        Component title = obj != null ? obj.getDisplayName() : null;
        SidebarTitle.handleTitleUpdate(title);

    }

    @Unique
    private static boolean next = false;

    @Inject(method = "setActionBarText", at = @At("HEAD"))
    private void onActionBar(ClientboundSetActionBarTextPacket packet, CallbackInfo ci) {
        try {
            Component text = packet.text();

            next = !next;
            if (!next) return;

            FeatureManager.getFeatures().forEach(feature -> {
                feature.onActionBar(text);
            });
        } catch (Exception e ){
             e.printStackTrace();
        }
    }

}
