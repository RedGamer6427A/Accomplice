package dev.redgamer6427a.accomplice.feature.impl;

import dev.redgamer6427a.accomplice.commands.ToggleMinimessageView;
import dev.redgamer6427a.accomplice.feature.core.Feature;
import dev.redgamer6427a.accomplice.util.Priority;
import net.kyori.adventure.platform.modcommon.MinecraftClientAudiences;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.minecraft.network.chat.Component;

public class MiniMessageViewerFeature extends Feature {
    @Override
    public Component onEditChat(Component message) {

        if (!ToggleMinimessageView.isEnabled) return message;
        String serialized = "Could not serialize";
        try {
            serialized = MiniMessage.miniMessage().serialize(MinecraftClientAudiences.of().asAdventure(message));
        } catch (Exception e) {
            try {
                serialized = GsonComponentSerializer.gson()
                                                    .serialize(MinecraftClientAudiences.of().asAdventure(message));
            } catch (Exception ignored) {

            }
        }

        net.kyori.adventure.text.Component prefix = net.kyori.adventure.text.Component.text("> ")
                                                             .color(NamedTextColor.GRAY)
                                                             .clickEvent(ClickEvent.copyToClipboard(serialized));

        net.kyori.adventure.text.Component line = net.kyori.adventure.text.Component.empty()
                                  .append(prefix)
                                  .append(MinecraftClientAudiences.of().asAdventure(message));

        return MinecraftClientAudiences.of().asNative(line);

    }

    @Override
    public Priority getChatEditPriority() {
        return Priority.VERY_LOW;
    }
}
