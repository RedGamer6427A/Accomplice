package dev.redgamer6427a.accomplice.feature.core;

import dev.redgamer6427a.accomplice.manager.FeatureManager;
import dev.redgamer6427a.accomplice.manager.SidebarTitle;

public class SidebarFeatureHook {

    public static void init() {

        SidebarTitle.onTitleUpdate(component -> FeatureManager.getFeatures().stream().filter(Feature::shouldRun).forEach(feature -> feature.onSidebarTitleUpdate(component)));

    }

}
