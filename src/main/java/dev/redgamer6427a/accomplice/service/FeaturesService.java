package dev.redgamer6427a.accomplice.service;

import dev.redgamer6427a.accomplice.feature.core.Feature;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

public class FeaturesService {

    @Getter
    private  final List<Feature> features = new ArrayList<>();

    public  void registerFeature(Feature feature) {
        feature.init();
        features.add(feature);
    }




}
