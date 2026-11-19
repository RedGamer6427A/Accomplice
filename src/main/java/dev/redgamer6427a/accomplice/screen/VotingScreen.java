package dev.redgamer6427a.accomplice.screen;

import dev.redgamer6427a.accomplice.feature.impl.VotingMenuFeature;
import dev.redgamer6427a.accomplice.util.MapData;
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

import java.util.List;

public class VotingScreen extends Screen {
    boolean clicked = false;

    public VotingScreen() {
        super(Component.empty());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {

        if (VotingMenuFeature.getToggleKey().matches(event)) {
            VotingMenuFeature.disable();
        }
        return super.keyPressed(event);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {

        List<MapData> mapData = VotingMenuFeature.getData();
        graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), 0x55000000);

        int boxWidth = 100;
        int boxHeight = 40;

        int padding = 20;

        int startY = graphics.guiHeight() / 2 - boxHeight / 2;

        int border = 1;

        int mapCount = Math.clamp(mapData.size(), 0, 5);

        if (mapData.isEmpty()) {

            Component component = MiniUtil.fromMini("<#cccccc><i>No maps available for voting.");

            graphics.text(
                    font, component, graphics.guiWidth() / 2 - font.width(component) / 2,
                    graphics.guiHeight() / 2 - font.lineHeight / 2, 0xffffffff
            );

            return;
        }

        int fullWidth = boxWidth * mapCount + padding * (mapCount - 1);

        int mouseSelectedSlot = -1;

        for (int i = 0; i < mapCount; i++) {

            MapData map = mapData.get(i);

            int startX = graphics.guiWidth() / 2 - fullWidth / 2 + padding * i + boxWidth * i;
            int color;
            if (map.selected()) {
                color = Utilities.skinHeadColor(map.icon());
            } else {
                color = 0xff555555;
            }

            int color2 = Utilities.adjustColor(color, 0.4f, 0.3f, 1);
            boolean mouseSelected =
                    mouseX >= startX && mouseY >= startY && mouseX <= startX + boxWidth && mouseY <= startY + boxHeight && !map.isMapToken();

            mouseSelectedSlot = !mouseSelected ? mouseSelectedSlot : map.slot();

            int selMod = mouseSelected ? 5 : 0;

            graphics.fill(
                    startX - selMod, startY - selMod, startX + selMod + boxWidth, startY + selMod + boxHeight,
                    mouseSelected ? Utilities.adjustColor(color2, 0f, 0.5f, 0.6f) : Utilities.adjustColor(
                            color2, 0f,
                            0.9f, 0.3f
                    )
            );

            if (map.selected()) {
                Utilities.fillGradientHorizontal(
                        graphics, startX + boxWidth + border + selMod, startY + border - selMod, startX - selMod,
                        startY - selMod, color, color2
                );
                Utilities.fillGradientHorizontal(
                        graphics, startX + boxWidth + border + selMod, startY + boxHeight + border + selMod,
                        startX - selMod, startY + boxHeight + selMod, color, color2
                );

                graphics.fill(
                        startX - selMod, startY - selMod, startX + border - selMod,
                        startY + boxHeight + border + selMod, color2
                );
                graphics.fill(
                        startX + boxWidth + selMod, startY - selMod, startX + border + boxWidth + selMod,
                        startY + boxHeight + border + selMod, color
                );
            } else {
                graphics.fill(
                        startX + boxWidth + border + selMod, startY + border - selMod, startX - selMod, startY - selMod,
                        color
                );
                graphics.fill(
                        startX + boxWidth + border + selMod, startY + boxHeight + border + selMod, startX - selMod,
                        startY + boxHeight + selMod, color
                );

                graphics.fill(
                        startX - selMod, startY - selMod, startX + border - selMod,
                        startY + boxHeight + border + selMod, color
                );
                graphics.fill(
                        startX + boxWidth + selMod, startY - selMod, startX + border + boxWidth + selMod,
                        startY + boxHeight + border + selMod, color
                );
            }

            ItemStack item = new ItemStack(Items.PLAYER_HEAD);
            item.set(DataComponents.PROFILE, map.icon());
            graphics.pose().pushMatrix();
            graphics.pose().scale(1f, 1f);

            graphics.item(item, startX + boxWidth - 16 - 5, startY + boxHeight - 5 - 16);
            graphics.pose().popMatrix();

            Component title = MiniUtil.fromMini(
                    "<#" + Utilities.toRgbHex(color) + ">" + map.name().replace("[TEST]", "<#73CDFF>[TEST]"));
            Component author = MiniUtil.fromMini("<gray>by <#" + Utilities.toRgbHex(color) + ">" + map.author());
            Component votes;
            if (map.voteCount() != -1) {
                votes = MiniUtil.fromMini("<#" + Utilities.toRgbHex(
                        color) + ">" + map.voteCount() + " <gray>vote" + (map.voteCount() != 1 ? "s" : ""));
            } else {
                votes = MiniUtil.fromMini("<gold>⧈ Map Token");
            }

            graphics.text(font, title, startX + 5, startY + 5, 0xffffffff);

            graphics.text(font, author, startX + 5, startY + 16, 0xffffffff);
            graphics.text(font, votes, startX + 5, startY + 27, 0xffffffff);


        }

        if (clicked) {
            clicked = false;
            if (mouseSelectedSlot != -1) {
                VotingMenuFeature.changeMapVote(mouseSelectedSlot);

            }
        }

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
}
