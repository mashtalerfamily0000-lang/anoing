package com.annoyingworld.event;

import com.annoyingworld.AnnoyingWorld;
import com.annoyingworld.event.groups.AnnoyingUiEvents;
import com.annoyingworld.event.groups.HorrorEvents;
import com.annoyingworld.event.groups.InventoryEvents;
import com.annoyingworld.event.groups.MobEvents;
import com.annoyingworld.event.groups.PlayerEvents;
import com.annoyingworld.event.groups.RareEvents;
import com.annoyingworld.event.groups.WorldEvents;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Holds every event definition. Add a new group class and one line in {@link #registerAll()} to extend the mod. */
public final class EventRegistry {
    private static final Map<String, AnnoyingEvent> EVENTS = new LinkedHashMap<>();

    public static synchronized void registerAll() {
        if (!EVENTS.isEmpty()) {
            return;
        }
        PlayerEvents.register(EventRegistry::add);
        WorldEvents.register(EventRegistry::add);
        MobEvents.register(EventRegistry::add);
        InventoryEvents.register(EventRegistry::add);
        AnnoyingUiEvents.register(EventRegistry::add);
        HorrorEvents.register(EventRegistry::add);
        RareEvents.register(EventRegistry::add);
    }

    public static void add(AnnoyingEvent event) {
        if (EVENTS.putIfAbsent(event.id, event) != null) {
            AnnoyingWorld.LOGGER.error("Duplicate Annoying World event id: {}", event.id);
        }
    }

    @Nullable
    public static AnnoyingEvent get(String id) {
        return EVENTS.get(id);
    }

    public static Collection<AnnoyingEvent> all() {
        return Collections.unmodifiableCollection(EVENTS.values());
    }

    public static List<String> ids() {
        return new ArrayList<>(EVENTS.keySet());
    }

    private EventRegistry() {
    }
}
