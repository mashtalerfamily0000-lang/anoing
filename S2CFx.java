package com.annoyingworld.network;

import com.annoyingworld.client.ClientHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Starts a client-side visual/input effect by name. An effect with ticks <= 0 is cleared. */
public record S2CFx(String fx, int ticks, int param, String text) {

    public static void encode(S2CFx m, FriendlyByteBuf buf) {
        buf.writeUtf(m.fx);
        buf.writeVarInt(m.ticks);
        buf.writeInt(m.param);
        buf.writeUtf(m.text);
    }

    public static S2CFx decode(FriendlyByteBuf buf) {
        return new S2CFx(buf.readUtf(), buf.readVarInt(), buf.readInt(), buf.readUtf());
    }

    public static void handle(S2CFx m, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHandlers.fx(m)));
        ctx.get().setPacketHandled(true);
    }
}
