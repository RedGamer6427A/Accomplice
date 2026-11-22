package dev.redgamer6427a.accomplice.feature.impl;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import dev.redgamer6427a.accomplice.commands.ToggleMinimessageViewerCommand;
import dev.redgamer6427a.accomplice.feature.core.Feature;
import dev.redgamer6427a.accomplice.feature.core.Priority;
import net.kyori.adventure.platform.modcommon.MinecraftClientAudiences;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import org.slf4j.LoggerFactory;

public class MiniMessageViewerFeature extends Feature {
    @Override
    public Component onEditChat(Component message) {



        if (!ToggleMinimessageViewerCommand.isEnabled || Minecraft.getInstance().level == null) return message;
        String serialized = "Could not serialize";
        try {
            serialized = MiniMessage.miniMessage().serialize(MinecraftClientAudiences.of().asAdventure(message));
        } catch (Exception e) {
            try {

                JsonElement json = ComponentSerialization.CODEC
                        .encodeStart(Minecraft.getInstance().level.registryAccess().createSerializationContext(JsonOps.INSTANCE), message)
                        .getOrThrow();

                serialized = json.toString();
            } catch (Exception e1) {
                LoggerFactory.getLogger("accomplice").error(
                        "Failed to view chat message!", e1
                );
            }
        }

        net.kyori.adventure.text.Component prefix = net.kyori.adventure.text.Component.text("> ")
                                                             .color(NamedTextColor.GRAY)
                                                             .clickEvent(ClickEvent.copyToClipboard(serialized));


        return MinecraftClientAudiences.of().asNative(net.kyori.adventure.text.Component.empty()
                                                                                        .append(prefix)).copy().append(message);

    }

    @Override
    public Priority getChatEditPriority() {
        return Priority.VERY_LOW;
    }
}
