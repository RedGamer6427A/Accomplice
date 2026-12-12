package dev.redgamer6427a.accomplice.screen;

import dev.redgamer6427a.accomplice.model.GameData;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SingleRecordScreen extends Screen {

    public SingleRecordScreen(GameData game) {
        super(Component.literal("Game viewer"));
    }
}
