package dev.redgamer6427a.accomplice.feature.core;

import dev.redgamer6427a.accomplice.Accomplice;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public class ConnectionFeatureHook {
    public static void init() {
        ClientPlayConnectionEvents.DISCONNECT.register((_, _) -> Accomplice.getFeaturesService().getFeatures().stream().filter(Feature::shouldRun).forEach(Feature::onDisconnect));
    }
}
