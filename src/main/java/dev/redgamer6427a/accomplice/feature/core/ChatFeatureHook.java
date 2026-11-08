package dev.redgamer6427a.accomplice.feature.core;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.network.chat.Component;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicReference;

public class ChatFeatureHook {

    public static void init() {


        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> {

            try {
                if (!overlay) {
                    FeatureManager.getFeatures().forEach(feature -> {
                        feature.onReceiveChat(message);
                    });
                }
            } catch (Exception _) {

            }

            try {
                AtomicReference<Component> currentMessage = new AtomicReference<>(
                        message);
                if (!overlay) {
                    FeatureManager.getFeatures().stream().sorted(Comparator.comparing(feature -> feature.getChatEditPriority().getNumber())).forEach(feature -> {
                        currentMessage.set(feature.onEditChat(currentMessage.get()));
                    });
                }
                return currentMessage.get();
            } catch (Exception e){
                return message;
            }
        });

        ClientSendMessageEvents.COMMAND.register(command -> {
            FeatureManager.getFeatures().forEach(feature -> {
                feature.onSendCommand(command);
            });
        });
    }

}
