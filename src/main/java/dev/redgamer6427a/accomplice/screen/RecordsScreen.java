package dev.redgamer6427a.accomplice.screen;

import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.model.GameData;
import dev.redgamer6427a.accomplice.model.Team;
import dev.redgamer6427a.accomplice.util.MiniUtil;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

@Slf4j
public class RecordsScreen extends Screen {
    private EditBox input;
    private Integer id = -1;


    protected RecordsScreen() {
        super(Component.literal("Records"));
    }

    public static RecordsScreen create() {
        return new RecordsScreen();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }

    @Override
    protected void init() {
        super.init();
        int padding = 4;

        int searchTabWidth = width / 3 - padding / 2 * 3;
        int searchTabHeight = height - padding * 2;
        int searchTabX = padding;
        int searchTabY = padding;


        input = new FilteredEditBox(
                this.font, searchTabX + padding, searchTabY + padding, searchTabWidth - padding * 2, 20,
                Component.literal("Round"), s -> {

            if (input.getValue().length() + s.length() > Accomplice.getGameRecordsService()
                                                                   .getGames()
                                                                   .keySet()
                                                                   .stream()
                                                                   .min(Comparator.reverseOrder())
                                                                   .orElse(100000)
                                                                   .toString()
                                                                   .length()) {
                return "";
            }
            return s.replaceAll("[^0-9]", "");
        }
        );
        input.setMaxLength(16);
        input.setHint(Component.literal("Round ID (#XXXXXX)"));
        input.setValue("");
        input.setResponder(s -> {
            try {
                if (s.isEmpty()) {
                    this.id = -1;
                } else {
                    this.id = Integer.parseInt(s);

                }
            } catch (NumberFormatException e) {
                log.error("Invalid Round ID!", e);
            }
        });


        addRenderableWidget(input);
    }

    private @Nullable GameData currentlySelectedGame = null;



    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        int padding = 4;

        int searchTabWidth = width / 3 - padding / 2 * 3;
        int searchTabHeight = height - padding * 2;

        int resultsTabWidth = width - padding * 3 - searchTabWidth;
        int resultsTabHeight = height - padding * 2;

        int searchTabX = padding;
        int searchTabY = padding;

        int resultsTabX = searchTabX + searchTabWidth + padding;
        int resultsTabY = padding;

        g.fill(resultsTabX, resultsTabY, resultsTabX + resultsTabWidth, resultsTabY + resultsTabHeight, 0x88000000);
        g.fill(searchTabX, searchTabY, searchTabX + searchTabWidth, searchTabY + searchTabHeight, 0x88000000);

        super.extractRenderState(g, mouseX, mouseY, a);
        List<GameData> games = new java.util.ArrayList<>(Accomplice.getGameRecordsService().getGames().values());
        if (id == -1) {
            games.sort(Comparator.comparingInt(GameData::id).reversed());

        } else {
            games.sort(Comparator.comparingInt(n -> Math.abs(n.id() - id)));

        }
        int itemCount = 20;

        games = games.subList(0, itemCount);


        int itemWidth = resultsTabWidth - padding * 2;
        int itemHeight = 16;
        int i = 0;
        int lenTeam = font.width("CRIMINALS");
        int lenID = font.width("#000000");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yy HH:mm");
        currentlySelectedGame = null;
        for (GameData game : games) {
            int x = resultsTabX + padding;
            int y = resultsTabY + padding + i * itemHeight + i * 3;

            boolean isMouseInArea = mouseX > x && mouseX < x + itemWidth && mouseY > y && mouseY < y + itemHeight;

            if (y + itemHeight > resultsTabHeight + padding) {
                break;
            }

            g.outline(x, y, itemWidth, itemHeight, isMouseInArea ? 0xffffffff: 0xff999999);

            if (isMouseInArea) {
                currentlySelectedGame = game;
                g.fill(x, y, x + itemWidth, y+ itemHeight, (game.winningTeam() != null ? game.winningTeam().getColor().getColor() + 0x77000000 : 0x77ffffff));
            }

            Team team = game.winningTeam();
            if (team != null) {
                g.text(
                        font, MiniUtil.fromMini("<#" + team.getColor().str() + ">" + team.name()), x + padding,
                        y + padding, 0xffffffff
                );
            } else {
                g.text(font, MiniUtil.fromMini("<unknown>UNKNOWN"), x + padding, y + padding, 0xffffffff);
            }

            g.text(font, MiniUtil.fromMini("<gray>#" + game.id()), x + padding * 2 + lenTeam, y + padding, 0xffffffff);

            if (game.endedAt() != null) {
                g.text(font, MiniUtil.fromMini("<gray>" + fmt.format(Instant.ofEpochSecond(game.endedAt()).atZone(
                        ZoneId.systemDefault()))), x + padding * 3 + lenTeam + lenID, y + padding, 0xffffffff);
            }

            i++;
        }


    }


}
