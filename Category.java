package com.annoyingworld.event;

public enum Category {
    PLAYER("Player"),
    WORLD("World"),
    MOB("Mob"),
    INVENTORY("Inventory"),
    ANNOYING("Extremely Annoying"),
    HORROR("Horror"),
    RARE("Rare");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
