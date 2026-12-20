package com.annoyingworld.util;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/** Per-player sound, particle and message helpers. Everything here is only ever seen by that one player. */
public final class FxUtil {

    public static void sound(ServerPlayer p, SoundEvent sound, double x, double y, double z, float volume, float pitch) {
        Holder<SoundEvent> holder = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound);
        p.connection.send(new ClientboundSoundPacket(holder, SoundSource.MASTER, x, y, z, volume, pitch,
                p.getRandom().nextLong()));
    }

    public static void soundSelf(ServerPlayer p, SoundEvent sound, float volume, float pitch) {
        sound(p, sound, p.getX(), p.getY(), p.getZ(), volume, pitch);
    }

    /** Plays the sound at a random point between minDist and maxDist from the player (any direction). */
    public static void soundAround(ServerPlayer p, SoundEvent sound, double minDist, double maxDist, float volume, float pitch) {
        double ang = p.getRandom().nextDouble() * Math.PI * 2.0D;
        double d = minDist + p.getRandom().nextDouble() * (maxDist - minDist);
        sound(p, sound, p.getX() + Math.cos(ang) * d, p.getY(), p.getZ() + Math.sin(ang) * d, volume, pitch);
    }

    public static void soundAt(ServerPlayer p, SoundEvent sound, Vec3 at, float volume, float pitch) {
        sound(p, sound, at.x, at.y, at.z, volume, pitch);
    }

    public static void particles(ServerPlayer p, ParticleOptions type, double x, double y, double z, int count, double spread, double speed) {
        p.serverLevel().sendParticles(p, type, true, x, y, z, count, spread, spread, spread, speed);
    }

    public static void particlesAround(ServerPlayer p, ParticleOptions type, int count, double spread, double speed) {
        particles(p, type, p.getX(), p.getY() + 1.0D, p.getZ(), count, spread, speed);
    }

    public static void actionbar(ServerPlayer p, String text) {
        p.displayClientMessage(Component.literal(text), true);
    }

    public static void chat(ServerPlayer p, Component c) {
        p.sendSystemMessage(c);
    }

    private FxUtil() {
    }
}
