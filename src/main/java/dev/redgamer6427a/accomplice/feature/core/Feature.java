package dev.redgamer6427a.accomplice.feature.core;

import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.util.GameState;
import dev.redgamer6427a.accomplice.util.Priority;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public class Feature {

    public void onReceiveChat(Component message) {}
    public Component onEditChat(Component message) {return message;}
    public Priority getChatEditPriority() {return Priority.NORMAL;};

    public void onSendCommand(String command) {}

    public void onDisconnect() {}
    public void onTabListUpdate(Component component) {}

    public void onActionBar(Component message) {}


    public void onInteract(InteractionHand hand){}
    public void onRightClickBlock(InteractionHand hand, BlockPos pos, Direction face, BlockHitResult hit) {}

    public void init() {}

    public void onSidebarTitleUpdate(@Nullable Component component) {}

    public void onPlayerLeave(String name) {}

    public Component onEditNameTag(Component component) {return component;}

    public Component onEditTabList(Component component) {return component;}

    public void tick(long ticks) {}

    public boolean vetoMessage(Component component) {return false;}

    public void stateChange(GameState oldState, GameState newState) {}

    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Accomplice.id("main"));

    protected KeyMapping.Category getKeyMapCategory() {
        return CATEGORY;
    }


}
