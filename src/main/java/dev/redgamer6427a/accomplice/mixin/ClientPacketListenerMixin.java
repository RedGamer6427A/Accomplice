package dev.redgamer6427a.accomplice.mixin;

import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.feature.core.Feature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.UUID;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @Shadow @Final private Map<UUID, PlayerInfo> playerInfoMap;

    @Inject(method = "handleTabListCustomisation", at = @At("TAIL"))
    private void onHeaderFooter(ClientboundTabListPacket packet, CallbackInfo ci) {
        Accomplice.getPlayerListService().handleTabUpdate(packet.header());
        Minecraft.getInstance().gui.hud.getTabList().setHeader(packet.header().getString().isEmpty() ? null : Accomplice.getPlayerListService().edit());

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
        Accomplice.getSidebarService().handleTitleUpdate(title);

    }

    @Unique
    private static boolean next = false;

    @Inject(method = "setActionBarText", at = @At("HEAD"))
    private void onActionBar(ClientboundSetActionBarTextPacket packet, CallbackInfo ci) {
        try {
            Component text = packet.text();
            next = !next;
            if (!next) return;

            Accomplice.getFeaturesService().getFeatures().stream().filter(Feature::shouldRun).forEach(feature -> feature.onActionBar(text));
        } catch (Exception _){

        }
    }
}
