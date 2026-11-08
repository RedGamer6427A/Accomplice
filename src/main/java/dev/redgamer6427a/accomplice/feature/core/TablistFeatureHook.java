package dev.redgamer6427a.accomplice.feature.core;

import dev.redgamer6427a.accomplice.util.TabManager;

public class TablistFeatureHook {

    public static void init() {

        TabManager.onTabListUpdate(component -> {
            FeatureManager.getFeatures().forEach(feature -> {
                feature.onTabListUpdate(component);
            });
        });

    }
}
