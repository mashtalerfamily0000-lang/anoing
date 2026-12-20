package com.annoyingworld.event;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** World-persistent event history (newest first, capped) and per-event counters. */
public class EventHistoryData extends SavedData {
    private static final String NAME = "annoyingworld_history";
    public static final int MAX_ENTRIES = 100;

    public record Entry(String id, long gameTime, String player) {
    }

    private final List<Entry> entries = new ArrayList<>();
    private final Map<String, Integer> counts = new LinkedHashMap<>();

    public static EventHistoryData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(EventHistoryData::load, EventHistoryData::new, NAME);
    }

    public void add(String id, long gameTime, String player) {
        entries.add(0, new Entry(id, gameTime, player));
        while (entries.size() > MAX_ENTRIES) {
            entries.remove(entries.size() - 1);
        }
        counts.merge(id, 1, Integer::sum);
        setDirty();
    }

    public List<Entry> entries() {
        return entries;
    }

    public Map<String, Integer> counts() {
        return counts;
    }

    public int total() {
        return counts.values().stream().mapToInt(Integer::intValue).sum();
    }

    public static EventHistoryData load(CompoundTag tag) {
        EventHistoryData d = new EventHistoryData();
        ListTag list = tag.getList("entries", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag e = list.getCompound(i);
            d.entries.add(new Entry(e.getString("id"), e.getLong("time"), e.getString("player")));
        }
        CompoundTag c = tag.getCompound("counts");
        for (String key : c.getAllKeys()) {
            d.counts.put(key, c.getInt(key));
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Entry e : entries) {
            CompoundTag t = new CompoundTag();
            t.putString("id", e.id);
            t.putLong("time", e.gameTime);
            t.putString("player", e.player);
            list.add(t);
        }
        tag.put("entries", list);
        CompoundTag c = new CompoundTag();
        counts.forEach(c::putInt);
        tag.put("counts", c);
        return tag;
    }
}
