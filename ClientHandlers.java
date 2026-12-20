package com.annoyingworld.client;

import com.annoyingworld.network.S2CAnnounce;
import com.annoyingworld.network.S2CFx;
import com.annoyingworld.network.S2CHistory;
import net.minecraft.client.Minecraft;

/** Entry points for packets on the client. Only ever loaded on the physical client. */
public final class ClientHandlers {

    public static void announce(S2CAnnounce m) {
        ClientHud.announce(m);
    }

    public static void fx(S2CFx m) {
        ClientFx.start(m.fx(), m.ticks(), m.param(), m.text());
    }

    public static void history(S2CHistory m) {
        Minecraft.getInstance().setScreen(new HistoryScreen(m));
    }

    private ClientHandlers() {
    }
}
