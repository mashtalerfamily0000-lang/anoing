package com.annoyingworld.network;

import com.annoyingworld.client.ClientHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Event history (newest first) and per-event counters; opens the history screen on the client. */
public record S2CHistory(List<Entry> entries, Map<String, Integer> counts) {

    public record Entry(String id, long gameTime, String player) {
    }

    public static void encode(S2CHistory m, FriendlyByteBuf buf) {
        buf.writeVarInt(m.entries.size());
        for (Entry e : m.entries) {
            buf.writeUtf(e.id);
            buf.writeLong(e.gameTime);
            buf.writeUtf(e.player);
        }
        buf.writeVarInt(m.counts.size());
        m.counts.forEach((k, v) -> {
            buf.writeUtf(k);
            buf.writeVarInt(v);
        });
    }

    public static S2CHistory decode(FriendlyByteBuf buf) {
        int n = buf.readVarInt();
        List<Entry> entries = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            entries.add(new Entry(buf.readUtf(), buf.readLong(), buf.readUtf()));
        }
        int c = buf.readVarInt();
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (int i = 0; i < c; i++) {
            counts.put(buf.readUtf(), buf.readVarInt());
        }
        return new S2CHistory(entries, counts);
    }

    public static void handle(S2CHistory m, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHandlers.history(m)));
        ctx.get().setPacketHandled(true);
    }
}
