package dev.redgamer6427a.accomplice.feature.core;

import dev.redgamer6427a.accomplice.Accomplice;

public class TablistFeatureHook {

    public static void init() {

        Accomplice.getPlayerListService().onTabListUpdate(component -> Accomplice.getFeaturesService().getFeatures().stream().filter(Feature::shouldRun).forEach(feature -> feature.onTabListUpdate(component)));

    }
}
