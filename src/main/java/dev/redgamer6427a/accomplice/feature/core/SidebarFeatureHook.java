package dev.redgamer6427a.accomplice.feature.core;

import dev.redgamer6427a.accomplice.util.SidebarTitle;

public class SidebarFeatureHook {

    public static void init() {

        SidebarTitle.onTitleUpdate(component -> {
            FeatureManager.getFeatures().forEach(feature -> {
                feature.onSidebarTitleUpdate(component);
            });
        });

    }

}
