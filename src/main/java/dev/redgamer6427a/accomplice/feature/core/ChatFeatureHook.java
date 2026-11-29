package dev.redgamer6427a.accomplice.feature.core;

import dev.redgamer6427a.accomplice.Accomplice;
import lombok.extern.slf4j.Slf4j;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.network.chat.Component;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
public class ChatFeatureHook {

    public static void init() {


        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> {

            try {
                if (!overlay) {
                    Accomplice.getFeaturesService()
                              .getFeatures()
                              .stream()
                              .filter(Feature::shouldRun)
                              .forEach(feature -> {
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
                    Accomplice.getFeaturesService()
                              .getFeatures()
                              .stream()
                              .filter(Feature::shouldRun)
                              .sorted(Comparator.comparing(feature -> feature.getChatEditPriority().getNumber()))
                              .forEach(feature -> {
                                  try {
                                      currentMessage.set(feature.onEditChat(currentMessage.get()));
                                  } catch (Exception e) {
                                      log.error(
                                              "Failed to edit chat message! ({})", feature.getClass().getSimpleName(),
                                              e
                                      );
                                  }
                              });
                }
                return currentMessage.get();
            } catch (Exception e) {

                log.error("Failed to edit chat message!", e);
                return message;
            }


        });

        ClientSendMessageEvents.COMMAND.register(
                command -> Accomplice.getFeaturesService().getFeatures().forEach(feature -> {
                    feature.onSendCommand(command);
                }));

        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {

            try {
                AtomicBoolean veto = new AtomicBoolean(false);
                if (!overlay) {
                    Accomplice.getFeaturesService()
                              .getFeatures()
                              .stream()
                              .filter(Feature::shouldRun)
                              .sorted(Comparator.comparing(feature -> feature.getChatEditPriority().getNumber()))
                              .forEach(feature -> {
                                  try {

                                      boolean vetoing = feature.vetoMessage(message);

                                      if (vetoing) {
                                          veto.set(true);
                                      }

                                  } catch (Exception e) {
                                      log.error(
                                              "Failed to veto chat message! ({})", feature.getClass().getSimpleName(),
                                              e
                                      );
                                  }
                              });
                    if (veto.get()) {
                        try {
                            Accomplice.getFeaturesService()
                                      .getFeatures()
                                      .stream()
                                      .filter(Feature::shouldRun)
                                      .forEach(feature -> {
                                          try {
                                              feature.onReceiveChat(message);
                                          } catch (Exception e) {
                                              log.error(
                                                      "Caught an exception while vetoing by {}",
                                                      feature.getClass().getSimpleName(), e
                                              );
                                          }
                                      });
                        } catch (Exception e) {
                            log.error("Caught an exception while vetoing by ", e);
                        }
                    }

                }


                return !veto.get();
            } catch (Exception e) {
                log.error("Failed to veto chat message!", e);
                return false;
            }


        });

    }

}
