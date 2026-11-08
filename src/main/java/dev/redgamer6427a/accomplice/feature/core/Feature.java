package dev.redgamer6427a.accomplice.feature.core;

import dev.redgamer6427a.accomplice.util.Priority;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;

public class Feature {

    public void onReceiveChat(Component message) {}
    public Component onEditChat(Component message) {return message;}
    public Priority getChatEditPriority() {return Priority.NORMAL;};

    public void onSendCommand(String command) {}

    public void onDisconnect() {}
    public void onTabListUpdate(Component component) {}

    public void onActionBar(Component message) {}


    public void onInteract(InteractionHand hand){}
    public void onRightClickBlock(InteractionHand hand, BlockPos pos, Direction face) {}

    public void init() {}
}
