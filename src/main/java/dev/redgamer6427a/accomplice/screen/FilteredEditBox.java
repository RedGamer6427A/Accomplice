package dev.redgamer6427a.accomplice.screen;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.function.Function;

public class FilteredEditBox extends EditBox {
    private final Function<String, String> editor;

    public FilteredEditBox(Font font, int x, int y, int w, int h, Component msg, Function<String, String> editor) {
        super(font, x, y, w, h, msg);
        this.editor = editor;
    }

    @Override
    public void insertText(final String input) {
        super.insertText(editor.apply(input));
    }

    @Override
    public void setValue(String value) {
        super.setValue(editor.apply(value));
    }
}