package dev.redgamer6427a.accomplice.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class RecordsScreen extends Screen {
    private EditBox input;
    private String text = "";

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
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {

        int width = g.guiWidth();
        int height = g.guiHeight();

        int padding = 4;

        int searchTabWidth = width / 3 - padding / 2 * 3;
        int searchTabHeight = height - padding * 2;
        int searchTabX = padding;
        int searchTabY = padding;

        g.fill(searchTabX, searchTabY, searchTabX + searchTabWidth, searchTabY + searchTabHeight, 0x88000000);

        input = new EditBox(this.font, searchTabX + padding , searchTabY + padding, 200, 20, Component.literal("Name"));
        input.setMaxLength(16);
        input.setHint(Component.literal("Player name"));
        input.setValue(text);
        input.setResponder(s -> this.text = s);

        addRenderableWidget(input);
    }

}
