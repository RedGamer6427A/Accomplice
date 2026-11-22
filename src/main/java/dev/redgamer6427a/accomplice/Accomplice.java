package dev.redgamer6427a.accomplice;

import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.redgamer6427a.accomplice.commands.*;
import dev.redgamer6427a.accomplice.feature.core.*;
import dev.redgamer6427a.accomplice.feature.impl.*;
import dev.redgamer6427a.accomplice.manager.FeatureManager;
import dev.redgamer6427a.accomplice.manager.RoundDataManager;
import dev.redgamer6427a.accomplice.manager.SidebarTitle;
import dev.redgamer6427a.accomplice.model.GameState;
import dev.redgamer6427a.accomplice.util.Messages;
import dev.redgamer6427a.accomplice.util.MiniUtil;
import lombok.Getter;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class Accomplice implements ModInitializer {

    public static final String MOD_ID = "accomplice";

    @Getter
    private static boolean enabled = false;

    @Getter
    private static GameState state = GameState.INACTIVE;

    @Getter
    private static YetAnotherConfigLib config;

    private static void publishStateChange(GameState state) {
        FeatureManager.getFeatures().forEach(feature -> {
            feature.stateChange(Accomplice.state, state);
        });

        Accomplice.state = state;
        Messages.displayDebugMessage("Now in state " + state.name());
    }

    public static void disable() {
        if (!enabled) return;
        Messages.displayInfoMessage("Disabled Accomplice");
        enabled = false;
        publishStateChange(GameState.INACTIVE);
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
        publishStateChange(GameState.WAITING);
        RoundDataManager.reset();
    }

    public static void stateStarting() {
        publishStateChange(GameState.STARTING);
        RoundDataManager.reset();
        TeleporterWaypointFeature.setTeleporterPos(null);
        TNTWaypointFeature.setTntPos(null);
    }

    public static void stateEnd() {
        publishStateChange(GameState.END);
        TeleporterWaypointFeature.setTeleporterPos(null);
        TNTWaypointFeature.setTntPos(null);
    }

    public static void statePlaying() {
        publishStateChange(GameState.PLAYING);

    }

    public static Identifier id(String path) {
        return Identifier.tryBuild(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            RootCommand.init();
            RootCommand.addNode(ToggleMinimessageViewerCommand.command());
            RootCommand.addNode(ToggleDebugCommand.command());
            RootCommand.addNode(DumpDisplayCommand.command());
            RootCommand.addNode(InfoCommand.command());
            dispatcher.register(RootCommand.get());

            dispatcher.register(SetRoleCommand.alias(dispatcher.register(SetRoleCommand.command())));

        });
        FeatureManager.registerFeature(new MiniMessageViewerFeature());
        FeatureManager.registerFeature(new StateManagerFeature());
        FeatureManager.registerFeature(new DisplayParserFeature());
        FeatureManager.registerFeature(new ChatColorFeature());
        FeatureManager.registerFeature(new TeleporterWaypointFeature());
        FeatureManager.registerFeature(new TNTWaypointFeature());
        FeatureManager.registerFeature(new NameTagRoleFeature());
        FeatureManager.registerFeature(new CustomTabFeature());
        FeatureManager.registerFeature(new VotingMenuFeature());


        ChatFeatureHook.init();
        ConnectionFeatureHook.init();
        TablistFeatureHook.init();
        WorldFeatureHook.init();
        SidebarFeatureHook.init();
        TickFeatureHook.init();

     //   config = ConfigMaker.make();

    }

}
