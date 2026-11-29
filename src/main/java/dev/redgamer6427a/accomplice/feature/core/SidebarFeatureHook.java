package dev.redgamer6427a.accomplice.feature.core;

import dev.redgamer6427a.accomplice.Accomplice;

public class SidebarFeatureHook {

    public static void init() {

        Accomplice.getSidebarService().onTitleUpdate(component -> Accomplice.getFeaturesService().getFeatures().stream().filter(Feature::shouldRun).forEach(feature -> feature.onSidebarTitleUpdate(component)));

    }

}
