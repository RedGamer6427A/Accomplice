package dev.redgamer6427a.accomplice.feature.core;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.network.chat.Component;
import org.slf4j.LoggerFactory;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class ChatFeatureHook {

    public static void init() {


        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> {

            try {
                if (!overlay) {
                    FeatureManager.getFeatures().forEach(feature -> {
                        try {
                            feature.onReceiveChat(message);
                        } catch (Exception _) {
                        }
                    });
                }
            } catch (Exception _) {

            }

            try {
                AtomicReference<Component> currentMessage = new AtomicReference<>(message);
                if (!overlay) {
                    FeatureManager.getFeatures()
                                  .stream()
                                  .sorted(Comparator.comparing(feature -> feature.getChatEditPriority().getNumber()))
                                  .forEach(feature -> {
                                      try {
                                          currentMessage.set(feature.onEditChat(currentMessage.get()));
                                      } catch (Exception e) {
                                          LoggerFactory.getLogger("accomplice").error(
                                                  "Failed to edit chat message! ({})",
                                                  feature.getClass().getSimpleName(), e
                                          );
                                      }
                                  });
                }
                return currentMessage.get();
            } catch (Exception e) {
                LoggerFactory.getLogger("accomplice").error("Failed to edit chat message!", e);
                return message;
            }


        });

        ClientSendMessageEvents.COMMAND.register(command -> {
            FeatureManager.getFeatures().forEach(feature -> {
                feature.onSendCommand(command);
            });
        });

        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {

            try {
                AtomicBoolean veto = new AtomicBoolean(false);
                if (!overlay) {
                    FeatureManager.getFeatures()
                                  .stream()
                                  .sorted(Comparator.comparing(feature -> feature.getChatEditPriority().getNumber()))
                                  .forEach(feature -> {
                                      try {

                                          boolean vetoing = feature.vetoMessage(message);

                                          if(vetoing) {
                                              veto.set(true);
                                          }

                                      } catch (Exception e) {
                                          LoggerFactory.getLogger("accomplice").error(
                                                  "Failed to veto chat message! ({})",
                                                  feature.getClass().getSimpleName(), e
                                          );
                                      }
                                  });
                    if (veto.get()) {
                        try {
                            FeatureManager.getFeatures().forEach(feature -> {
                                try {
                                    feature.onReceiveChat(message);
                                } catch (Exception _) {
                                }
                            });
                        } catch (Exception _) {

                        }
                    }

                }


                return !veto.get();
            } catch (Exception e) {
                LoggerFactory.getLogger("accomplice").error("Failed to veto chat message!", e);
                return false;
            }


        });

    }

}
