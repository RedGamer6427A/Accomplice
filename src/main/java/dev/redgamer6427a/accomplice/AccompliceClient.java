package dev.redgamer6427a.accomplice;

import dev.redgamer6427a.accomplice.feature.impl.CustomTabFeature;
import dev.redgamer6427a.accomplice.feature.impl.VotingMenuFeature;
import dev.redgamer6427a.accomplice.rendering.HeadPipelines;
import net.fabricmc.api.ClientModInitializer;

public class AccompliceClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {

        HeadPipelines.init();

        Accomplice.getFeaturesService()
                  .getFeatures()
                  .stream()
                  .filter(feature -> feature.getClass().equals(CustomTabFeature.class))
                  .forEach(feature -> ((CustomTabFeature) feature).initHud());

        Accomplice.getFeaturesService()
                  .getFeatures()
                  .stream()
                  .filter(feature -> feature.getClass().equals(VotingMenuFeature.class))
                  .forEach(feature -> ((VotingMenuFeature) feature).initHud());
    }
}
