package dev.redgamer6427a.accomplice.mixin;

import dev.redgamer6427a.accomplice.feature.core.Feature;
import dev.redgamer6427a.accomplice.manager.FeatureManager;
import dev.redgamer6427a.accomplice.manager.SidebarTitle;
import dev.redgamer6427a.accomplice.manager.TabManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.*;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @Shadow @Final private Map<UUID, PlayerInfo> playerInfoMap;

    @Inject(method = "handleTabListCustomisation", at = @At("TAIL"))
    private void onHeaderFooter(ClientboundTabListPacket packet, CallbackInfo ci) {
        TabManager.handleTabUpdate(packet.header());
        Minecraft.getInstance().gui.hud.getTabList().setHeader(packet.header().getString().isEmpty() ? null : TabManager.edit());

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

            FeatureManager.getFeatures().stream().filter(Feature::shouldRun).forEach(feature -> feature.onActionBar(text));
        } catch (Exception _){

        }
    }

    @Inject(method = "handlePlayerInfoRemove", at = @At("HEAD"))
    private void onPlayerLeave(ClientboundPlayerInfoRemovePacket packet, CallbackInfo ci) {
        new HashSet<>(packet.profileIds()).forEach(id -> {
            if (playerInfoMap.get(id) == null) return;

            FeatureManager.getFeatures().forEach(feature -> feature.onPlayerLeave(playerInfoMap.get(id).getProfile().name()));
        });
    }

}
