package dev.redgamer6427a.accomplice.screen;

import dev.redgamer6427a.accomplice.feature.impl.VotingMenuFeature;
import dev.redgamer6427a.accomplice.model.MapData;
import dev.redgamer6427a.accomplice.rendering.IsoHeads;
import dev.redgamer6427a.accomplice.util.MiniUtil;
import dev.redgamer6427a.accomplice.util.Utilities;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class VotingScreen extends Screen {
    private static final int ICON = 12;
    private static final float SCALE = 1f;
    private static int TILE_W = Math.round(ICON * SCALE);
    private static int ROW_STEP = Math.round(12 * SCALE);
    boolean clicked = false;

    public VotingScreen() {
        super(Component.empty());
    }

    private static void reload() {
        TILE_W = 12;
        ROW_STEP = 10;
    }

    private static void drawHead(GuiGraphicsExtractor graphics, ResolvableProfile profile, int x0, int y0, int x1,
                                 int y1) {
        reload();
        ItemStack item = new ItemStack(Items.PLAYER_HEAD);
        item.set(DataComponents.PROFILE, profile);

        int rows = (y1 - y0) / ROW_STEP + 3;
        int cols = (x1 - x0) / TILE_W + 2;

        graphics.enableScissor(x0, y0, x1, y1);
        try {
            var pose = graphics.pose();
            for (int row = -1; row < rows; row++) {
                int offset = (row & 1) == 0 ? 0 : TILE_W / 2;
                for (int col = -1; col < cols; col++) {
                    int px = x0 + col * TILE_W + offset;
                    int py = y0 + row * ROW_STEP;

                    pose.pushMatrix();
                    int HALF = 8;
                    pose.translate(px + HALF, py + HALF); // move to icon center
                    float HEAD_SCALE = 1.125f;
                    pose.scale(HEAD_SCALE, HEAD_SCALE);
                    graphics.item(item, -HALF, -HALF);    // draw centered on origin
                    pose.popMatrix();
                }
            }
        } finally {
            graphics.disableScissor();
        }
    }

    @Override
    public boolean keyPressed(@NonNull KeyEvent event) {

        if (VotingMenuFeature.getToggleKey().matches(event)) {
            onClose();
        }
        return super.keyPressed(event);
    }

    @SuppressWarnings("SpellCheckingInspection")
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        List<MapData> mapData = VotingMenuFeature.getData();

        boolean isMapToken = mapData.stream().anyMatch(MapData::isMapToken);

        int mapCount = mapData.size();
        Component mapToken = MiniUtil.fromMini("<#D4AA2A>⧈ <#cccccc>Map Token");

        Component title = !isMapToken ? MiniUtil.fromMini("<#90FF3D>⏩ <white>Click to vote for a map.") : mapToken;

        int maxNameWidth = Utilities.getMaxMapTextWidth(font, mapData, font.width(title));

        int margin = 6;
        int padding = 3;
        int width = maxNameWidth + margin * 2;
        int rootX = graphics.guiWidth() / 2 - width / 2;

        int barHeight = 2;
        int barPadding = 3;

        int titleBoxHeight = font.lineHeight + 2 * margin;
        int voteBoxHeight = font.lineHeight * 2 + 2 * margin + 2 * padding + barHeight + barPadding * 2;

        int widgetHeight = voteBoxHeight * mapCount + titleBoxHeight + (mapCount - 1) + 1;

        int rootY = graphics.guiHeight() / 2 - widgetHeight / 2;

        int allVotesCombined = 0;

        for (MapData map : mapData) {
            if (!map.isMapToken()) {
                allVotesCombined += map.voteCount;
            }
        }

        // backgrounds
        graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), 0x55000000);
        graphics.fill(
                rootX, rootY, rootX + width, rootY + mapCount * (voteBoxHeight - 1) + (titleBoxHeight - 1), 0x55444444);

        // title box

        graphics.outline(rootX, rootY, width, titleBoxHeight, 0xff888888);
        graphics.text(font, title, rootX + margin, rootY - font.lineHeight / 2 + titleBoxHeight / 2 + 1, 0xffffffff);

        int i = 0;


        // map boxes

        int mouseSelectedSlot = -1;
        int mouseSelectedSlotNumber = -1;

        for (MapData map : mapData) {
            int boxY = rootY + i * (voteBoxHeight - 1) + (titleBoxHeight - 1);
            if (!map.selected() && !map.isMapToken()) {
                IsoHeads.drawHead(graphics, map.icon(), rootX + 1, boxY + 1, rootX + width, boxY + voteBoxHeight, 1f);
            } else {
                IsoHeads.drawHead(graphics, map.icon(), rootX + 1, boxY + 1, rootX + width, boxY + voteBoxHeight, 0f);
            }

            int color = Utilities.skinHeadColor(map.icon());
            int color2 = Utilities.adjustColor(color, 0.4f, 0.3f, 1);
            Component name = MiniUtil.fromMini(
                    (map.selected() || map.isMapToken() ? "<#90FF3D>⏵ " : "") + "<#" + (map.selected() || map.isMapToken() ? Utilities.toRgbHex(
                            color) : "aaaaaa") + ">" + map.name());

            int nameLen = font.width(name);

            Component author = MiniUtil.fromMini("<#999999>by <#cccccc>" + map.author()
                                                                              .replace("&", "<#999999>&<#cccccc>")
                                                                              .replace(",", "<#999999>,<#cccccc>"));

            int authorLen = font.width(author);

            int mapTokenLen = font.width(mapToken);

            float desaturation = map.selected() || map.isMapToken() ? 0f : 1f;
            graphics.fill(
                    rootX + margin - 2, boxY + margin - 2, rootX + nameLen + margin + 2,
                    boxY + margin + font.lineHeight + 2, Utilities.adjustColor(color2, desaturation, 0f, 0.7f)
            );
            graphics.fill(
                    rootX + margin - 2, boxY + margin + font.lineHeight + padding - 1, rootX + authorLen + margin + 2,
                    boxY + margin + padding + font.lineHeight * 2 + 3,
                    Utilities.adjustColor(color2, desaturation, 0f, 0.7f)
            );


            graphics.outline(rootX, boxY, width, voteBoxHeight, 0xff888888);
            boolean mouseSelected =
                    mouseX >= rootX && mouseY >= boxY && mouseX <= rootX + width && mouseY <= boxY + voteBoxHeight && !map.isMapToken();

            boolean isMapTokened = map.isMapToken();
            mouseSelectedSlot = !mouseSelected ? mouseSelectedSlot : map.slot();
            mouseSelectedSlotNumber = !mouseSelected ? mouseSelectedSlotNumber : i;

            graphics.text(font, name, rootX + margin, boxY + margin, 0xffffffff);
            graphics.text(font, author, rootX + margin, boxY + margin + font.lineHeight + padding, 0xffffffff);

            if (!isMapTokened) {
                float votePercent = map.voteCount / (float) allVotesCombined;

                int barY1 = boxY + margin + (font.lineHeight + padding) * 2 + barPadding;
                int barY2 = barY1 + barHeight;

                int color2percent = Utilities.adjustColor(color, 0.4f * votePercent, 0.3f * votePercent, 1);

                Component votesText = MiniUtil.fromMini(
                        "<" + (map.voteCount > 0 ? "white" : "gray") + ">" + map.voteCount);
                int voteTextLen = font.width(votesText);

                int x1 = rootX + (width - margin - barPadding) - voteTextLen;
                graphics.fill(

                        rootX + margin - 1, barY1 - 1, x1 + 1, barY2 + 1, 0xff444444

                );

                graphics.fill(rootX + margin, barY1, x1, barY2, 0xff333333);


                Utilities.fillGradientHorizontal(
                        graphics, rootX + margin, barY1,
                        rootX + (int) ((width - margin - barPadding) * votePercent) - voteTextLen, barY2,
                        (map.selected() ? color : 0xffcccccc), (map.selected() ? color2percent : 0xff777777)
                );


                graphics.fill(
                        rootX + width - margin + 2 - voteTextLen - 2, boxY + margin + font.lineHeight * 2 + padding + 1,
                        rootX + width - margin + 4, boxY + margin + padding * 2 + font.lineHeight * 3 + 1,
                        Utilities.adjustColor(color2, map.selected() ? 0f : 1f, 0f, 0.7f)
                );

                graphics.text(
                        font, votesText, rootX + width - margin + 2 - voteTextLen,
                        boxY + margin + font.lineHeight * 2 + padding + 3, 0xffffffff
                );


            } else {

                graphics.fill(
                        rootX + margin - 2, boxY + margin + font.lineHeight * 2 + padding + 3,
                        rootX + mapTokenLen + margin + 2, boxY + margin + padding * 2 + font.lineHeight * 3 + 2,
                        Utilities.adjustColor(color2, 0f, 0f, 0.7f)
                );


                graphics.text(
                        font, mapToken, rootX + margin, boxY + margin + (font.lineHeight + padding) * 2, 0xffffffff);


            }


            i++;


        }
        if (clicked) {
            clicked = false;

            if (mouseSelectedSlot != -1) {
                VotingMenuFeature.changeMapVote(mouseSelectedSlot);

            }
        }

        if (mouseSelectedSlotNumber != -1) {
            int boxY = (rootY + mouseSelectedSlotNumber * (voteBoxHeight - 1) + (titleBoxHeight - 1));
            graphics.outline(rootX, boxY, width, voteBoxHeight, 0xffeeeeee);
            graphics.fill(
                    rootX + 1, boxY + 1, rootX + width, boxY + voteBoxHeight,
                    Utilities.adjustColor(0xffffffff, 0f, 0f, 0.3f)
            );

        }
        super.extractRenderState(graphics, mouseX, mouseY, a);

    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {

        if (event.button() == 1 && !doubleClick) {
            clicked = true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }

    @Override
    public void onClose() {
        VotingMenuFeature.disable();
    }


}
