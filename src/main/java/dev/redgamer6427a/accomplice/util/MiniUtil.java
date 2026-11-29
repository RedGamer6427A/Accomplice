package dev.redgamer6427a.accomplice.util;

import com.mojang.serialization.JsonOps;
import lombok.Getter;
import net.kyori.adventure.platform.modcommon.MinecraftClientAudiences;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class MiniUtil {

    public static String toMini(Component component) {
        try {
            return MiniMessage.miniMessage().serialize(MinecraftClientAudiences.of().asAdventure(component));
        } catch (Exception e) {



            return ComponentSerialization.CODEC
                    .encodeStart(Minecraft.getInstance().level.registryAccess().createSerializationContext(JsonOps.INSTANCE), component)
                    .getOrThrow().toString();
        }
    }

    public static Component fromMini(String mini) {
        return MinecraftClientAudiences.of().asNative(MiniMessage.miniMessage().deserialize(replaceColors(mini)));
    }

    public static String replaceColors(String mini) {
        for (Colors color : Colors.values()) {
            mini = mini.replace("<" + color.name().toLowerCase(Locale.ROOT) + ">", "<#" + color.str() + ">");
            for (String alias : color.aliases) {
                mini = mini.replace("<" + alias.toLowerCase(Locale.ROOT) + ">", "<#" + color.str() + ">");
            }
        }
        return mini;
    }

    public static String getPlainText(Component component) {
        return component.getString().replaceAll("§[a-zA-Z0-9]", "");
    }


    public static String padding(int amount) {

        if (amount == 0) return "";

        return "<bold>" + "\u200C".repeat(amount) + "</bold>";
    }

    public enum Colors {

        TRAITOR(0xFF4242, "red"),
        ACCOMPLICE(0xFF8A00, "orange"),
        EVIL(0xFF0055),
        FIEND(0x8354CC, "purple"),
        INNOCENT(0x90FF3D, "green"),
        CIVILIAN(0xAAFFAA),
        MINION(0xFCD53A, "yellow"),
        DETECTIVE(0x73CDFF, "blue"),
        DOCTOR(0xFF61B5, "pink"),
        UNKNOWN_ROLE(0xCCCCCC),
        CHAT_NAME(0xC4DEFF),
        CHAT_ARROW(0x397ACC),
        DEAD_CHAT_MESSAGE(0xD4D4D4),
        DEAD_CHAT_NAME(0x959595),
        //    DEAD_CHAT_ARROW(0x), is just dark gray
//        ANNOUNCEMENT_MESSAGE(0x),
//        ANNOUNCEMENT_NAME(0x),
//        ANNOUNCEMENT_ARROW(0x),
        ;

        @Getter
        private final int color;

        private final List<String> aliases;

        Colors(int color, String... aliases) {
            this.color = color;
            this.aliases = Arrays.asList(aliases);
        }

        public String str() {
            return Integer.toHexString(color);
        }
    }


}
