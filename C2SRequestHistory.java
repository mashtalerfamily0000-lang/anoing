package com.annoyingworld.network;

import com.annoyingworld.event.EventManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Sent by the history keybind. The server answers with an {@link S2CHistory}. */
public record C2SRequestHistory() {

    public static void encode(C2SRequestHistory m, FriendlyByteBuf buf) {
        // no payload
    }

    public static C2SRequestHistory decode(FriendlyByteBuf buf) {
        return new C2SRequestHistory();
    }

    public static void handle(C2SRequestHistory m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer sender = ctx.get().getSender();
        ctx.get().enqueueWork(() -> {
            if (sender != null) {
                EventManager.sendHistory(sender);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
