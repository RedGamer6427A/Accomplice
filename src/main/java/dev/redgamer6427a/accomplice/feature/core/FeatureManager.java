package dev.redgamer6427a.accomplice.feature.core;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

public class FeatureManager {

    @Getter
    private static List<Feature> features = new ArrayList<>();

    public static void registerFeature(Feature feature) {
        feature.init();
        features.add(feature);
    }




}
