package dev.redgamer6427a.accomplice.service;

import dev.redgamer6427a.accomplice.Accomplice;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

public class PlayerListService {

    private  final List<Consumer<Component>> listeners = new ArrayList<>();
    private  Component current = null;

    public  Component getCurrentTabList() {
        return current;
    }
    public  void onTabListUpdate(Consumer<Component> listener) {
        listeners.add(listener);
    }

    public  void handleTabUpdate(Component component) {
        current = component;
        listeners.forEach(componentConsumer -> componentConsumer.accept(component));
    }

    public  Component edit() {

        AtomicReference<Component> edit = new AtomicReference<>();
        Accomplice.getFeaturesService().getFeatures().forEach(feature -> edit.set(feature.onEditTabList(current)));

        return edit.get();
    }

}
