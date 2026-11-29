package dev.redgamer6427a.accomplice.feature.core;

import dev.redgamer6427a.accomplice.Accomplice;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class TickFeatureHook {

    private static int ticks = 0;

    public static void init() {


        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            Accomplice.getFeaturesService().getFeatures().stream().filter(Feature::shouldRun).forEach(feature -> feature.tick(ticks));
            ticks++;
        });

    }

}
