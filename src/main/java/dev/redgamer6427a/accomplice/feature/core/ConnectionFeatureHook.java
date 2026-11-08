package dev.redgamer6427a.accomplice.feature.core;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public class ConnectionFeatureHook {
    public static void init() {
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> {
            FeatureManager.getFeatures().forEach(Feature::onDisconnect);
        });
    }
}
