package com.annoyingworld.network;

import com.annoyingworld.client.ClientHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Tells a client that an event started: banner, HUD entry and (for lasting events) a countdown. */
public record S2CAnnounce(String id, String title, int rarity, int ticks) {

    public static void encode(S2CAnnounce m, FriendlyByteBuf buf) {
        buf.writeUtf(m.id);
        buf.writeUtf(m.title);
        buf.writeVarInt(m.rarity);
        buf.writeVarInt(m.ticks);
    }

    public static S2CAnnounce decode(FriendlyByteBuf buf) {
        return new S2CAnnounce(buf.readUtf(), buf.readUtf(), buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(S2CAnnounce m, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHandlers.announce(m)));
        ctx.get().setPacketHandled(true);
    }
}
