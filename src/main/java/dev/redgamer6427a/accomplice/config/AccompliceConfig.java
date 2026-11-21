package dev.redgamer6427a.accomplice.config;

import com.google.gson.GsonBuilder;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.ValueFormatter;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.util.MiniUtil;
import net.fabricmc.loader.api.FabricLoader;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class AccompliceConfig {


    private static ConfigClassHandler<AccompliceConfig> HANDLER = ConfigClassHandler.createBuilder(AccompliceConfig.class)
                                                                           .id(Accomplice.id("config"))
                                                                           .serializer(config -> GsonConfigSerializerBuilder.create(config)
                                                                                                                            .setPath(
                                                                                                                                    FabricLoader.getInstance().getConfigDir().resolve("accomplice.json5"))
                                                                                                                            .appendGsonBuilder(
                                                                                                                                    GsonBuilder::setPrettyPrinting)
                                                                                                                            .setJson5(true)
                                                                                                                            .build())
                                                                           .build();

    private final Map<String, ConfigCategory.Builder> categories = new HashMap<>();
    private final Map<String, Map<String, OptionGroup.Builder>> groups = new HashMap<>();


    public void save() {
        HANDLER.save();
    }

    public void load() {
        HANDLER.load();
    }


    private AccompliceConfig() {
        initCategories();

    }

    public static AccompliceConfig accompliceConfig() {
        return new AccompliceConfig();
    }

    private void initCategories() {
        makeCategory("hud", "HUD", "Configure your HUD.");
        makeGroup("hud", "playerlist", "Player List", "Configure your Player List.");
    }

    private void makeCategory(String id, String name, String tooltip) {

        ConfigCategory.Builder category = ConfigCategory.createBuilder()
                                                        .name(MiniUtil.fromMini(name))
                                                        .tooltip(MiniUtil.fromMini(tooltip));
        categories.put(id, category);

    }

    private void makeGroup(String category, String id, String name, String tooltip) {

        OptionGroup.Builder group = OptionGroup.createBuilder()
                                               .name(MiniUtil.fromMini(name))
                                               .description(OptionDescription.of(MiniUtil.fromMini(tooltip)));
        groups.get(category).put(id, group);

    }


    public void booleanOption(String category, String group, String name, String tooltip, boolean defaultValue,
                              Consumer<Boolean> setter, Supplier<Boolean> getter) {
        groups.get(category)
              .get(group)
              .option(Option.<Boolean>createBuilder()
                            .name(MiniUtil.fromMini(name))
                            .description(OptionDescription.of(MiniUtil.fromMini(tooltip)))
                            .binding(defaultValue, getter, setter)
                            .build());
    }

    public void intOption(String category, String group, String name, String tooltip, int defaultValue,
                          Consumer<Integer> setter, Supplier<Integer> getter) {
        groups.get(category)
              .get(group)
              .option(Option.<Integer>createBuilder()
                            .name(MiniUtil.fromMini(name))
                            .description(OptionDescription.of(MiniUtil.fromMini(tooltip)))
                            .binding(defaultValue, getter, setter)

                            .build());
    }

    public void intSliderOption(String category, String group, String name, String tooltip, int defaultValue, int min,
                                int max, int interval, ValueFormatter<Integer> valueFormatter, Consumer<Integer> setter,
                                Supplier<Integer> getter) {
        groups.get(category)
              .get(group)
              .option(Option.<Integer>createBuilder()
                            .name(MiniUtil.fromMini(name))
                            .description(OptionDescription.of(MiniUtil.fromMini(tooltip)))
                            .binding(defaultValue, getter, setter)
                            .controller(integerOption -> IntegerSliderControllerBuilder.create(integerOption)
                                                                                       .range(min, max)
                                                                                       .step(interval)
                                                                                       .formatValue(valueFormatter)
                            )
                            .build());
    }

    public YetAnotherConfigLib build() {
        YetAnotherConfigLib.Builder builder = YetAnotherConfigLib.createBuilder();
        for (Map.Entry<String, ConfigCategory.Builder> category : categories.entrySet()) {
            for (Map.Entry<String, OptionGroup.Builder> group : groups.get(category.getKey()).entrySet()) {
                category.getValue().group(group.getValue().build());
            }
            builder.category(category.getValue().build());
        }
        return builder.build();
    }


}
