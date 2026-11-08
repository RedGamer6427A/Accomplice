package dev.redgamer6427a.accomplice.util;

import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.commands.ToggleDebug;
import net.kyori.adventure.platform.modcommon.MinecraftClientAudiences;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecraft.client.Minecraft;
import org.slf4j.LoggerFactory;

public class Messages {
    public static void displayInfoMessage(String message) {
        if (Minecraft.getInstance().player == null) return;
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            Minecraft.getInstance().player.sendSystemMessage(MinecraftClientAudiences.of()
                                                                                     .asNative(MiniMessage.miniMessage()
                                                                                                          .deserialize(
                                                                                                                  "<hover:show_text:'This message was sent by Accomplice.'><font:accomplice:icons>\uEC3A</font></hover> <white>" + message)));
        });
    }

    public static void displayErrorMessage(String message) {
        if (Minecraft.getInstance().player == null) return;
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            Minecraft.getInstance().player.sendSystemMessage(MinecraftClientAudiences.of()
                                                                                     .asNative(MiniMessage.miniMessage()
                                                                                                          .deserialize(
                                                                                                                  "<hover:show_text:'This message was sent by Accomplice.'><font:accomplice:icons>\uEC3A</font></hover> <#ff4242>" + message)));
        });
    }

    public static void displayDebugMessage(String message) {
        if (!ToggleDebug.isDebugging) return;

        LoggerFactory.getLogger(Accomplice.MOD_ID).info("[DEBUG] " + message);

        if (Minecraft.getInstance().player == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();

        mc.execute(() -> {

            Minecraft.getInstance().player.sendSystemMessage(MinecraftClientAudiences.of()
                                                                                     .asNative(MiniMessage.miniMessage()
                                                                                                          .deserialize(
                                                                                                                  "<hover:show_text:'This message was sent by Accomplice.'><font:accomplice:icons>\uEC3A</font></hover> <yellow>[DEBUG]<reset> " + message)));
        });
    }


}
