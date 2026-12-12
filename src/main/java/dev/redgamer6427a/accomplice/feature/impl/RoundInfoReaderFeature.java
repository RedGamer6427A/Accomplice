package dev.redgamer6427a.accomplice.feature.impl;

import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.feature.core.Feature;
import dev.redgamer6427a.accomplice.model.*;
import dev.redgamer6427a.accomplice.service.SidebarService;
import dev.redgamer6427a.accomplice.util.Messages;
import dev.redgamer6427a.accomplice.util.MiniUtil;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class RoundInfoReaderFeature extends Feature {

    private static final Minecraft mc = Minecraft.getInstance();

    private static final Pattern timeRegex = Pattern.compile(
            "<underlined>Previous round information</underlined> \\((\\d\\d)m(\\d\\d)s\\) <br>");
    private static final Pattern aliveRegex = Pattern.compile("<#([A-Za-z0-9]{6})>([A-Za-z0-9_]+)");
    private static final Pattern undiscoveredRegex = Pattern.compile(
            "<#([A-Za-z0-9]{6})><hover:show_text:'<gray>([^']+)'>([A-Za-z0-9_]+) <#808080>☠");
    private static final Pattern foundRegex = Pattern.compile(
            "<#([A-Za-z0-9]{6})><hover:show_text:'<gray>([^']+)'>([A-Za-z0-9_]+) <dark_red>☠");
    private boolean lookForRoundInfo = false;
    private MutableGameData gameData;
    private int getIn = -1;
    private int disableIn = -1;


    @Override
    public void tick(long ticks) {
        if (mc.player == null) return;

        if (getIn != -1) getIn--;
        if (disableIn != -1) disableIn--;

        if (getIn == 0) {
            lookForRoundInfo = true;
            disableIn = 20;
            mc.player.connection.sendChat("@viewroundinfo");

            if (MiniUtil.getPlainText(Accomplice.getSidebarService().getCurrentTitle()).startsWith("Fiend")) {
                gameData.setWinningTeam(Team.FIENDS);
            } else if (MiniUtil.getPlainText(Accomplice.getSidebarService().getCurrentTitle()).startsWith("Criminal")) {
                gameData.setWinningTeam(Team.CRIMINALS);
            } else {
                gameData.setWinningTeam(Team.CIVILIANS);
            }

        }
        if (disableIn == 0) {
            lookForRoundInfo = false;
            finalizeRoundInfo();
        }

    }

    private void getRoundInfo() {

        if (mc.player == null) return;


        gameData = new MutableGameData();
        gameData.setEndedAt(Math.floorDiv(System.currentTimeMillis(), 1000));
        if (Accomplice.getRoundDataService().getGameID() != -1) {
            gameData.setId(Accomplice.getRoundDataService().getGameID());
        } else {
            if (SidebarService.getSidebarLines().getLast().getString().startsWith("#")) {
                try {
                    int gameId = Integer.parseInt(
                            MiniUtil.getPlainText(SidebarService.getSidebarLines().getLast()).substring(1));
                    Accomplice.getRoundDataService().setGameID(gameId);

                } catch (NumberFormatException e) {
                    log.warn("Unable to get a game ID for this game due to an invalid sidebar!");
                    gameData = null;
                    return;
                }
            }
        }
        getIn = 30;


    }

    private void finalizeRoundInfo() {
        if (gameData == null) {
            Messages.displayInfoMessage("Game data is null.");
            return;
        }
        lookForRoundInfo = false;
        GameData record = gameData.toRecord();
        gameData = null;
        Accomplice.getGameRecordsService().saveGame(record);


    }

    @Override
    public void stateChange(GameState oldState, GameState newState) {
        if (newState == GameState.END && oldState == GameState.PLAYING) {
            getRoundInfo();
        } else if (oldState == GameState.END) {
            if (gameData != null) {
                finalizeRoundInfo();
            }
        }/* else if (newState == GameState.PLAYING && oldState == GameState.STARTING) {

        } else if (newState == GameState.INACTIVE) {
        }*/
    }


    @Override
    public void onReceiveChat(Component component) {
        if (!lookForRoundInfo) return;
        try {
            String mini = MiniUtil.toMini(component);
            mini = mini.replace("\u200C", "").strip();
            Matcher timeMatcher = timeRegex.matcher(mini);
            if (timeMatcher.lookingAt()) {
                try {

                    int secs = Integer.parseInt(timeMatcher.group(2));
                    int mins = Integer.parseInt(timeMatcher.group(1));
                    gameData.setTime(mins * 60 + secs);
                    if (gameData.getEndedAt() != null) {
                        gameData.setStartedAt(gameData.getEndedAt() - gameData.getTime());
                    }

                    return;
                } catch (NumberFormatException _) {

                }
            }

            Matcher aliveMatcher = aliveRegex.matcher(mini);
            Matcher undiscoveredMatcher = undiscoveredRegex.matcher(mini);
            Matcher foundMatcher = foundRegex.matcher(mini);

            List<GameData.GameDataPlayer> players = new ArrayList<>();

            if (aliveMatcher.find()) {

                do {
                    String color = aliveMatcher.group(1);
                    String playerName = aliveMatcher.group(2);


                    GameData.GameDataPlayer p = new GameData.GameDataPlayer(
                            playerName, Role.byColor(color), null, null, BodyStatus.ALIVE);
                    players.add(p);
                } while (aliveMatcher.find());

            }
            if (undiscoveredMatcher.find()) {

                do {
                    String color = undiscoveredMatcher.group(1);
                    String deathMessage = undiscoveredMatcher.group(2);
                    String playerName = undiscoveredMatcher.group(3);
                    KillCauseResult result = getKillCauseResult(deathMessage);

                    GameData.GameDataPlayer p = new GameData.GameDataPlayer(
                            playerName, Role.byColor(color), result.deathCause(), result.killer(), BodyStatus.UNDISCOVERED);
                    players.add(p);
                } while (undiscoveredMatcher.find());

            }
            if (foundMatcher.find()) {
                do {
                    String color = foundMatcher.group(1);
                    String deathMessage = foundMatcher.group(2);
                    String playerName = foundMatcher.group(3);
                    String killer = null;
                    KillCauseResult result = getKillCauseResult(deathMessage);

                    GameData.GameDataPlayer p = new GameData.GameDataPlayer(
                            playerName, Role.byColor(color), result.deathCause(), result.killer(), BodyStatus.FOUND);
                    players.add(p);
                } while (foundMatcher.find());

            }

            if (gameData != null) gameData.getPlayers().addAll(players);
        } catch (Exception e) {
            log.error("Caught an exception while reading chat.", e);
        }
    }

    public static @NonNull KillCauseResult getKillCauseResult(String deathMessage) {
        String killer = null;
        DeathCause deathCause = DeathCause.UNKNOWN;
        for (DeathCause dC : DeathCause.values()) {
            if (dC.getPattern() == null) continue;
            Matcher matcher = dC.getPattern().matcher(deathMessage);
            if (matcher.lookingAt()) {
                if (dC.isKill()) {
                    killer = matcher.group(1);
                }
                deathCause = dC;
                break;
            }

        }

        if (deathCause == DeathCause.UNKNOWN) {
            killer = deathMessage;
            log.warn("Death Cause is unknown for '{}'.", deathMessage);
        }
        return new KillCauseResult(killer, deathCause);
    }

    public record KillCauseResult(String killer, DeathCause deathCause) {
    }
}
