package dev.redgamer6427a.accomplice.manager;

import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class SidebarTitle {

    private static final List<Consumer<Component>> listeners = new ArrayList<>();
    private static final List<Consumer<Component>> singleListeners = new ArrayList<>();
    private static Component current = null;

    public static Component getCurrentTitle() {
        return current;
    }
    public static void onTitleUpdate(Consumer<Component> listener) {
        listeners.add(listener);
    }

    public static void onTitleUpdateSingle(Consumer<Component> listener) {
        singleListeners.add(listener);
    }


    public static void handleTitleUpdate(@Nullable Component component) {
        if (Objects.equals(component, current)) return;

        current = component;
        listeners.forEach(componentConsumer -> componentConsumer.accept(component));

        singleListeners.forEach(componentConsumer -> componentConsumer.accept(component));
        singleListeners.clear();
    }

}
