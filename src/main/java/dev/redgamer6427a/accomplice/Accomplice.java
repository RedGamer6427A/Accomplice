package dev.redgamer6427a.accomplice;

import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.redgamer6427a.accomplice.commands.*;
import dev.redgamer6427a.accomplice.feature.core.*;
import dev.redgamer6427a.accomplice.feature.impl.*;
import dev.redgamer6427a.accomplice.model.GameState;
import dev.redgamer6427a.accomplice.service.*;
import dev.redgamer6427a.accomplice.util.Messages;
import dev.redgamer6427a.accomplice.util.MiniUtil;
import lombok.Getter;
import lombok.Setter;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class Accomplice implements ModInitializer {

    public static final String MOD_ID = "accomplice";
    @Getter
    private static FeaturesService featuresService;
    @Getter
    private static SidebarService sidebarService;
    @Getter
    private static PlayerListService playerListService;
    @Getter
    private static GameRecordsService gameRecordsService;
    @Getter
    @Setter
    private static RoundDataService roundDataService;
    @Getter
    private static boolean enabled = false;

    @Getter
    private static GameState state = GameState.INACTIVE;

    @Getter
    private static YetAnotherConfigLib config;

    private static void publishStateChange(GameState state) {
        Accomplice.getFeaturesService().getFeatures().forEach(feature -> {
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
        roundDataService = new RoundDataService();
    }

    public static void enable() {
        if (enabled) return;
        Messages.displayInfoMessage("Enabled Accomplice");
        enabled = true;
        roundDataService = new RoundDataService();
        updateStateUsingTitle(sidebarService.getCurrentTitle());
        TeleporterWaypointFeature.setTeleporterPos(null);
        TNTWaypointFeature.setTntPos(null);

    }

    public static void updateStateUsingTitle(Component component) {
        if (component == null) {
            sidebarService.onTitleUpdateSingle(Accomplice::updateStateUsingTitle);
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
        roundDataService = new RoundDataService();
    }

    public static void stateStarting() {
        publishStateChange(GameState.STARTING);
        roundDataService = new RoundDataService();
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

        featuresService = new FeaturesService();
        sidebarService = new SidebarService();
        playerListService = new PlayerListService();
        gameRecordsService = new GameRecordsService();
        gameRecordsService.load();
        roundDataService = new RoundDataService();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            RootCommand rootCommand = new RootCommand();
            rootCommand.init();
            rootCommand.addNode(ToggleMinimessageViewerCommand.command());
            rootCommand.addNode(ToggleDebugCommand.command());
            rootCommand.addNode(DumpDisplayCommand.command());
            rootCommand.addNode(InfoCommand.command());
            rootCommand.addNode(RefreshDataCommand.command());
            rootCommand.addNode(RecordsCommand.command());
            dispatcher.register(rootCommand.get());
            dispatcher.register(SetRoleCommand.alias(dispatcher.register(SetRoleCommand.command())));

        });
        featuresService.registerFeature(new MiniMessageViewerFeature());
        featuresService.registerFeature(new StateManagerFeature());
        featuresService.registerFeature(new DisplayParserFeature());
        featuresService.registerFeature(new ChatColorFeature());
        featuresService.registerFeature(new TeleporterWaypointFeature());
        featuresService.registerFeature(new TNTWaypointFeature());
        featuresService.registerFeature(new NameTagRoleFeature());
        featuresService.registerFeature(new CustomTabFeature());
        featuresService.registerFeature(new VotingMenuFeature());
        featuresService.registerFeature(new RoundInfoReaderFeature());


        ChatFeatureHook.init();
        ConnectionFeatureHook.init();
        TablistFeatureHook.init();
        WorldFeatureHook.init();
        SidebarFeatureHook.init();
        TickFeatureHook.init();

        //   config = ConfigMaker.make();

    }

}
