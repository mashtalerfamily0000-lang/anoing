package com.annoyingworld.util;

import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Small player-side helpers shared by event groups. */
public final class PlayerUtil {

    /** Launches the player upwards. The velocity is pushed to the client immediately. */
    public static void hop(ServerPlayer p, double power) {
        Vec3 v = p.getDeltaMovement();
        p.setDeltaMovement(v.x, power, v.z);
        p.hurtMarked = true;
    }

    /** Selects a hotbar slot on the server and tells the client. */
    public static void selectSlot(ServerPlayer p, int slot) {
        p.getInventory().selected = slot;
        p.connection.send(new ClientboundSetCarriedItemPacket(slot));
    }

    /** Puts the stack in the inventory or drops it at the player's feet if there is no room. */
    public static void giveOrDrop(ServerPlayer p, ItemStack stack) {
        if (!p.getInventory().add(stack)) {
            p.drop(stack, false);
        }
    }

    private PlayerUtil() {
    }
}
