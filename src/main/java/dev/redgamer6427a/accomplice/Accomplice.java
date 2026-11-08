package dev.redgamer6427a.accomplice;

import dev.redgamer6427a.accomplice.commands.DumpAccInfo;
import dev.redgamer6427a.accomplice.commands.DumpDisplay;
import dev.redgamer6427a.accomplice.commands.ToggleDebug;
import dev.redgamer6427a.accomplice.commands.ToggleMinimessageView;
import dev.redgamer6427a.accomplice.feature.core.*;
import dev.redgamer6427a.accomplice.feature.impl.*;
import dev.redgamer6427a.accomplice.util.*;
import lombok.Getter;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;

public class Accomplice implements ModInitializer {

    public static final String MOD_ID = "accomplice";
    @Getter
    private static boolean enabled = false;

    @Getter
    private static GameState state = GameState.INACTIVE;

    @Override
    public void onInitialize() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ToggleMinimessageView.command());
            dispatcher.register(ToggleDebug.command());
            dispatcher.register(DumpDisplay.command());
            dispatcher.register(DumpAccInfo.command());
        });
        FeatureManager.registerFeature(new MiniMessageViewerFeature());
        FeatureManager.registerFeature(new StateManagerFeature());
        FeatureManager.registerFeature(new DisplayParserFeature());
        FeatureManager.registerFeature(new ChatColorFeature());
        FeatureManager.registerFeature(new TeleporterWaypointFeature());
        FeatureManager.registerFeature(new TNTWaypointFeature());

        ChatFeatureHook.init();
        ConnectionFeatureHook.init();
        TablistFeatureHook.init();
        WorldFeatureHook.init();


    }

    public static void disable() {
        if (!enabled) return;
        Messages.displayInfoMessage("Disabled Accomplice");
        enabled = false;
        state = GameState.INACTIVE;
        TeleporterWaypointFeature.setTeleporterPos(null);
        RoundDataManager.reset();

    }

    public static void enable() {
        if (enabled) return;
        Messages.displayInfoMessage("Enabled Accomplice");
        enabled = true;
        RoundDataManager.reset();
        updateStateUsingTitle(SidebarTitle.getCurrentTitle());
        TeleporterWaypointFeature.setTeleporterPos(null);
        TNTWaypointFeature.setTntPos(null);

    }

    public static void updateStateUsingTitle(Component component) {
        if (component == null) {
            SidebarTitle.onTitleUpdateSingle(Accomplice::updateStateUsingTitle);
        }

        if (MiniUtil.toMini(component).equals("<aqua>Starting")) {
            stateStarting();
        } else if (MiniUtil.toMini(component).equals("<aqua>Waiting")) {
            stateWaiting();
        } else if (MiniUtil.toMini(component).endsWith("win!") || MiniUtil.toMini(component).endsWith("wins!")) {
            stateEnd();
        } else {
            statePlaying();
        }
    }

    public static void stateWaiting() {
        state = GameState.WAITING;
        Messages.displayDebugMessage("Now in state WAITING");
    }

    public static void stateStarting() {
        state = GameState.STARTING;
        Messages.displayDebugMessage("Now in state STARTING");
        RoundDataManager.reset();
        TeleporterWaypointFeature.setTeleporterPos(null);
        TNTWaypointFeature.setTntPos(null);
    }

    public static void stateEnd() {
        state = GameState.END;
        Messages.displayDebugMessage("Now in state END");
        TeleporterWaypointFeature.setTeleporterPos(null);
        TNTWaypointFeature.setTntPos(null);


    }

    public static void statePlaying() {
        state = GameState.PLAYING;
        Messages.displayDebugMessage("Now in state PLAYING");

    }

}
