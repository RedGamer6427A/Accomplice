package dev.redgamer6427a.accomplice.feature.core;

import dev.redgamer6427a.accomplice.manager.FeatureManager;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public class ConnectionFeatureHook {
    public static void init() {
        ClientPlayConnectionEvents.DISCONNECT.register((_, _) -> FeatureManager.getFeatures().stream().filter(Feature::shouldRun).forEach(Feature::onDisconnect));
    }
}
