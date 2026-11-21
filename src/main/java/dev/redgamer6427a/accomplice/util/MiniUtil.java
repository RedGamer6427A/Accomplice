package dev.redgamer6427a.accomplice.util;

import net.kyori.adventure.platform.modcommon.MinecraftClientAudiences;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecraft.network.chat.Component;

public class MiniUtil {

    public static String toMini(Component component) {
        return MiniMessage.miniMessage().serialize(MinecraftClientAudiences.of().asAdventure(component));
    }

    public static Component fromMini(String mini) {
        return MinecraftClientAudiences.of().asNative(MiniMessage.miniMessage().deserialize(mini));
    }

    public static String padding(int amount) {

        if (amount == 0) return "";

        return "<bold>"+"\u200C".repeat(amount)+"</bold>";
    }


}
