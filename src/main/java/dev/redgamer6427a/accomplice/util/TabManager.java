package dev.redgamer6427a.accomplice.util;

import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class TabManager {

    private static final List<Consumer<Component>> listeners = new ArrayList<>();
    private static Component current = null;

    public static Component getCurrentTabList() {
        return current;
    }
    public static void onTabListUpdate(Consumer<Component> listener) {
        listeners.add(listener);
    }

    public static void handleTabUpdate(Component component) {
        current = component;
        listeners.forEach(componentConsumer -> componentConsumer.accept(component));
    }

}
