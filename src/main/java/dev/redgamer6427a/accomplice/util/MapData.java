package dev.redgamer6427a.accomplice.util;

import net.minecraft.world.item.component.ResolvableProfile;

import java.util.Objects;

public final class MapData {
    private final String name;
    private final ResolvableProfile icon;
    private final boolean isMapToken;
    public boolean selected;
    private final String author;
    public int voteCount;
    private final int slot;

    public MapData(String name, ResolvableProfile icon, boolean isMapToken, boolean selected, String author, int voteCount,
                   int slot) {
        this.name = name;
        this.icon = icon;
        this.isMapToken = isMapToken;
        this.selected = selected;
        this.author = author;
        this.voteCount = voteCount;
        this.slot = slot;
    }

    public String name() {
        return name;
    }

    public ResolvableProfile icon() {
        return icon;
    }

    public boolean isMapToken() {
        return isMapToken;
    }

    public boolean selected() {
        return selected;
    }

    public String author() {
        return author;
    }

    public int voteCount() {
        return voteCount;
    }

    public int slot() {
        return slot;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (MapData) obj;
        return Objects.equals(this.name, that.name) && Objects.equals(
                this.icon,
                that.icon
        ) && this.isMapToken == that.isMapToken && this.selected == that.selected && Objects.equals(
                this.author, that.author) && this.voteCount == that.voteCount && this.slot == that.slot;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, icon, isMapToken, selected, author, voteCount, slot);
    }

    @Override
    public String toString() {
        return "MapData[" + "name=" + name + ", " + "icon=" + icon + ", " + "isMapToken=" + isMapToken + ", " + "selected=" + selected + ", " + "author=" + author + ", " + "voteCount=" + voteCount + ", " + "slot=" + slot + ']';
    }

}
