package dev.redgamer6427a.accomplice.feature.core;

import dev.redgamer6427a.accomplice.manager.FeatureManager;
import dev.redgamer6427a.accomplice.manager.TabManager;

public class TablistFeatureHook {

    public static void init() {

        TabManager.onTabListUpdate(component -> FeatureManager.getFeatures().stream().filter(Feature::shouldRun).forEach(feature -> feature.onTabListUpdate(component)));

    }
}
