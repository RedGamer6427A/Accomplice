package dev.redgamer6427a.accomplice.config;


import com.google.gson.GsonBuilder;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import dev.redgamer6427a.accomplice.Accomplice;
import net.fabricmc.loader.api.FabricLoader;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parentScreen -> Accomplice.getConfig()
                                                  .generateScreen(parentScreen);
    }
    public static ConfigClassHandler<AccompliceConfig> HANDLER = ConfigClassHandler.createBuilder(
                                                                                           AccompliceConfig.class)
                                                                                   .id(Accomplice.id("config"))
                                                                                   .serializer(
                                                                                           config -> GsonConfigSerializerBuilder.create(
                                                                                                                                        config)
                                                                                                                                .setPath(
                                                                                                                                        FabricLoader.getInstance()
                                                                                                                                                    .getConfigDir()
                                                                                                                                                    .resolve(
                                                                                                                                                            Accomplice.MOD_ID + ".json5"))
                                                                                                                                .appendGsonBuilder(
                                                                                                                                        GsonBuilder::setPrettyPrinting)
                                                                                                                                .setJson5(
                                                                                                                                        true)
                                                                                                                                .build())
                                                                                   .build();

    @SerialEntry
    public boolean myCoolBoolean = true;

}