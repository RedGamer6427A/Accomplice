package dev.redgamer6427a.accomplice.feature.impl;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;
import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.feature.core.Feature;
import dev.redgamer6427a.accomplice.service.RoundDataService;
import dev.redgamer6427a.accomplice.model.GameState;
import dev.redgamer6427a.accomplice.model.Role;
import dev.redgamer6427a.accomplice.model.RoundPlayer;
import dev.redgamer6427a.accomplice.util.MiniUtil;
import dev.redgamer6427a.accomplice.util.Utilities;
import lombok.extern.slf4j.Slf4j;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static dev.redgamer6427a.accomplice.util.Utilities.shiftHsv;

@Slf4j
public class CustomTabFeature extends Feature {

    private static final Map<Role, Integer> aliveColors = Map.of(
            Role.INNOCENT, 0xCC566D45, Role.DETECTIVE, 0xCC567688, Role.DOCTOR, 0xCC81546C, Role.ACCOMPLICE, 0xCC825726,
            Role.TRAITOR, 0xCC873232, Role.FIEND, 0xCC3A2D4F
    );
    private static final Map<Role, Integer> deadColors = Map.of(
            Role.INNOCENT, 0xCC293321, Role.DETECTIVE, 0xCC1C2327, Role.DOCTOR, 0xCC382530, Role.ACCOMPLICE, 0xCC332514,
            Role.TRAITOR, 0xCC260D0D, Role.FIEND, 0xCC16121B
    );
    private static final Pattern tpsPattern = Pattern.compile(
            "<gold>TPS from last 1m, 5m, 15m: </gold><[^>]+>(\\d+\\.\\d+)</[^>]+>, <[^>]+>\\d+\\.\\d+</[^>]+>, " +
                    "<[^>]+>\\d+\\.\\d+");

    private boolean isTpsCommandBotted = false;
    private double ticksPerSecond = -1;

    private static String lowerColorDead(String color) {
        return shiftHsv(color, 0, 0, -0.2510);
    }

    public void initHud() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.PLAYER_LIST, Accomplice.id("custom_tab"), this::extract);
    }

    @Override
    protected Set<GameState> enabledIn() {
        return Set.of(GameState.END, GameState.PLAYING);
    }

    private void extract(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {

        if (!Minecraft.getInstance().options.keyPlayerList.isDown() || Minecraft.getInstance().player == null || !this.shouldRun())
            return;

        // CALCULATE
        RoundDataService mgr = Accomplice.getRoundDataService();

        int playersPerColumn = 10;
        List<RoundPlayer> allPlayers = new ArrayList<>(mgr.getPlayers().values());
        allPlayers.sort(Comparator.comparing(RoundPlayer::getName));
        if (allPlayers.size() >= 15) {
            allPlayers.sort(
                    Comparator.comparing(RoundPlayer::getBodyStatus, Comparator.nullsLast(Comparator.naturalOrder()))
                              .thenComparing(RoundPlayer::getRole, Comparator.nullsLast(Comparator.naturalOrder()))
                              .thenComparing(RoundPlayer::getName, Comparator.nullsLast(Comparator.naturalOrder())));

        }


        int players = allPlayers.size();
        int cols = Math.ceilDiv(players, playersPerColumn);


        List<List<RoundPlayer>> colsData = new ArrayList<>();

        for (int i = 0; i < cols; i++) {

            List<RoundPlayer> col = new ArrayList<>();
            for (int j = 0; j < playersPerColumn; j++) {

                if (allPlayers.size() <= (j + playersPerColumn * i)) {

                    continue;
                }

                col.add(allPlayers.get(j + playersPerColumn * i));

            }
            colsData.add(col);
        }

        Font font = Minecraft.getInstance().font;

        int columnSpacing = 20;
        int bodyPrefixWidth = font.width(MiniUtil.fromMini("<dark_red>☠<b>\u200C\u200C</b><reset>"));
        int panelLeft = graphics.guiWidth() / 10;
        int panelWidth = graphics.guiWidth() * 8 / 10;
        int colWidth = Utilities.getMaxNameWidth(font, allPlayers) + bodyPrefixWidth;
        int topPadding = graphics.guiWidth() / 30;
        int n = colsData.size();
        int totalWidth = n * colWidth + (n - 1) * columnSpacing;
        int startX = panelLeft + (panelWidth - totalWidth) / 2;

        // RENDER

        RoundPlayer entry = mgr.getPlayers().get(Minecraft.getInstance().player.getPlainTextName());



        int colorStart = (entry == null || entry.getRole() == null) ? 0xff222222 : (entry.getBodyStatus()
                                                            .isDead() ? deadColors : aliveColors).getOrDefault(
                entry.getRole(), 0xff222222);


        int colorMid = Utilities.adjustColor(colorStart, 0.15f, 0.15f, 0.6f);

        int colorEnd = Utilities.adjustColor(colorMid, 0.15f, 0.15f, 0.0f);

        graphics.fillGradient(0, 0, graphics.guiWidth(), graphics.guiHeight() / 10 * 4, colorStart, colorMid);
        graphics.fillGradient(
                0, graphics.guiHeight() / 10 * 4, graphics.guiWidth(), graphics.guiHeight() / 2, colorMid, colorEnd);

        Component title = MiniUtil.fromMini("<u>Players");

        graphics.text(font, title, graphics.guiWidth() / 2 - font.width(title) / 2, topPadding + 7, 0xffffffff);

        int colsI = 0;
        for (List<RoundPlayer> col : colsData) {
            int i = 0;


            int x = startX + colsI * (colWidth + columnSpacing);
            for (RoundPlayer player : col) {
                String bodyPrefix = "";
                switch (player.getBodyStatus()) {
                    case FOUND -> bodyPrefix = "<dark_red>☠<b>\u200C\u200C</b><reset>";
                    case UNDISCOVERED -> bodyPrefix = "<gray>☠<b>\u200c\u200C</b><reset>";

                }

                String text = bodyPrefix + (player.getBodyStatus()
                                                  .isDead() && allPlayers.size() >= 15 ? "<gray>" : "") + "<head:" + player.getName() + "><b>\u200C\u200C\u200C</b>" + "<" + (player.getBodyStatus()
                                                                                                                                                                                    .isDead() && allPlayers.size() >= 15 ? lowerColorDead(
                        (player.getRole() == null ? "#cccccc" : player.getRole()
                                                                      .getColor())) : (player.getRole() == null ?
                                                                                       "#cccccc" : player.getRole()
                                                                                                                                    .getColor())) + ">" + player.getName();

                graphics.text(
                        font, MiniUtil.fromMini(text), x + (bodyPrefix.isEmpty() ? bodyPrefixWidth : 0),
                        i * (font.lineHeight + 1) + 8 + topPadding + 15, 0xffffffff
                );
                i++;
            }
            colsI++;
        }

        drawRoleCounts(graphics, font, topPadding);

        if (ticksPerSecond != 20 && ticksPerSecond != -1) {
            drawTps(graphics, font);
        }
    }

    private void drawRoleCounts(GuiGraphicsExtractor graphics, Font font, int topPadding) {

        RoundDataService mgr = Accomplice.getRoundDataService();

        Map<Role, Integer> roles = mgr.getRoleCounts();
        Map<Role, Integer> deadRoles = new EnumMap<>(Role.class);
        Map<Role, Integer> remaining = mgr.getRemaining();

        if (roles != null) {
            int i = 0;
            for (Map.Entry<Role, Integer> roleCount : roles.entrySet()) {
                int rem = remaining.get(roleCount.getKey());

                if (rem == 0) {
                    deadRoles.put(roleCount.getKey(), i);
                    continue;
                }

                String text = Utilities.properCase(
                        roleCount.getKey().name()) + (rem != 1 ? "s" : "") + "<" + roleCount.getKey()
                                                                                            .getColor() + "> █";
                Component comp = MiniUtil.fromMini(text);
                int x = graphics.guiWidth() / 10 * 9 - font.width(comp);

                if (rem != roleCount.getValue()) {
                    text += "<reset> " + rem + "<gray> / " + roleCount.getValue();
                } else {
                    text += " <reset>" + rem;
                }

                comp = MiniUtil.fromMini(text);

                int y = i * (font.lineHeight + 1) + 8 + topPadding + 15;

                graphics.text(font, comp, x, y, 0xffffffff);

                i++;
            }
            if (!deadRoles.isEmpty()) i++;
            for (Map.Entry<Role, Integer> roleCount : deadRoles.entrySet()) {
                int rem = remaining.get(roleCount.getKey());

                String text = "<gray>" + Utilities.properCase(roleCount.getKey().name()) + (rem != 1 ? "s" : "") + " █";
                Component comp = MiniUtil.fromMini(text);
                int x = graphics.guiWidth() / 10 * 9 - font.width(comp);

                text += " 0<dark_gray> / " + roles.getOrDefault(roleCount.getKey(), 0);
                comp = MiniUtil.fromMini(text);

                int y = i * (font.lineHeight + 1) + 8 + topPadding + 15;

                graphics.text(font, comp, x, y, 0xffffffff);

                i++;
            }
            i++;
            int y = i * (font.lineHeight + 1) + 8 + topPadding + 15;

            int remainingCount = 0;
            int allCount = 0;
            for (Integer count : remaining.values()) {
                remainingCount += count;
            }

            for (Integer count : roles.values()) {
                allCount += count;
            }

            Component comp = MiniUtil.fromMini(
                    "<white>= " + remainingCount + (allCount != remainingCount ? " <gray>/ " + allCount : ""));
            int x = graphics.guiWidth() / 10 * 9 - font.width("=");
            graphics.text(font, comp, x, y, 0xffffffff);
        }
    }

    private void drawTps(GuiGraphicsExtractor graphics, Font font) {
        String hex = getTpsStringColored();

        Component tps = MiniUtil.fromMini("<white>TPS: <" + hex + ">" + ticksPerSecond);

        int pad = 10;
        graphics.text(font, tps, pad, graphics.guiHeight() - pad - font.lineHeight + 2, 0xffffffff);
    }

    private @NonNull String getTpsStringColored() {
        float lerp;

        int col1 = 0x90FF3D; // green
        int col2 = 0xFF4242; // red

        if (ticksPerSecond >= 15) {
            lerp = (float) (1 - (ticksPerSecond - 15) / 5f);
            col2 = 0xFFD621; // yellow
        } else {
            lerp = (float) (1 - (ticksPerSecond - 5) / 15f);
            col1 = 0xFFD621; // yellow
        }

        int tpsColor = Utilities.lerpColor(col1, col2, lerp);

        return String.format("#%06X", tpsColor & 0xFFFFFF);
    }

    @Override
    public void tick(long ticks) {
        if (Minecraft.getInstance().player == null) return;

        if (ticks % 200 == 0) {
            AtomicBoolean tpsAvailable = new AtomicBoolean(false);
            ClientPacketListener conn = Minecraft.getInstance().getConnection();
            if (conn == null) return;
            CommandDispatcher<ClientSuggestionProvider> dispatcher = conn.getCommands();
            Collection<CommandNode<ClientSuggestionProvider>> nodes = dispatcher.getRoot().getChildren();
            nodes.forEach(node -> {
                if (node instanceof CommandNode<?> cmdNode) {
                    if (Objects.equals(cmdNode.getName(), "tps")) {
                        tpsAvailable.set(true);
                    }
                }
            });

            if (tpsAvailable.get()) {
                Minecraft.getInstance().player.connection.sendCommand("tps");
                isTpsCommandBotted = true;
            }
        }

    }

    @Override
    public boolean vetoMessage(Component message) {

        String text = MiniUtil.toMini(message);
        Matcher m = tpsPattern.matcher(text);
        if (m.find()) {
            try {
                ticksPerSecond = Double.parseDouble(m.group(1));

            } catch (NumberFormatException e) {
                log.error("Invalid tps in '{}'", text, e);
            }

            if (isTpsCommandBotted) {
                isTpsCommandBotted = false;
                return true;
            }

        }

        return false;
    }

}
