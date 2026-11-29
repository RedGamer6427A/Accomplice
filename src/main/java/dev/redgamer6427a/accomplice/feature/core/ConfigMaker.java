package dev.redgamer6427a.accomplice.feature.core;

import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.config.AccompliceConfig;

public class ConfigMaker {

    public static YetAnotherConfigLib make() {

        AccompliceConfig config = AccompliceConfig.accompliceConfig();

        for (Feature feature : Accomplice.getFeaturesService().getFeatures()) {
            feature.makeConfigOptions(config);
        }

        return config.build();
    }

}
