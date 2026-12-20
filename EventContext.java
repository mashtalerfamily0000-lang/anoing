package com.annoyingworld.event;

import com.annoyingworld.AnnoyingWorld;
import com.annoyingworld.network.NetworkHandler;
import com.annoyingworld.network.S2CFx;
import com.annoyingworld.util.WorldUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.phys.Vec3;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * One running event for one player. Passed to every start/tick/end handler.
 * Anything registered through {@link #track}, {@link #onCleanup}, {@link #blocks} or
 * {@link #modifyAttribute} is undone automatically when the event finishes - even if a handler throws.
 */
public final class EventContext {
    public final AnnoyingEvent event;
    public final ServerPlayer player;
    public final ServerLevel level;
    public final RandomSource random;
    /** True for exactly one of the players an event was triggered for; use it for world-wide changes. */
    public final boolean primary;
    public final int total;
    public int remaining;

    private final Map<String, Object> data = new HashMap<>();
    private final List<Entity> tracked = new ArrayList<>();
    private final List<Runnable> cleanups = new ArrayList<>();
    private BlockSwap swap;

    EventContext(AnnoyingEvent event, ServerPlayer player, boolean primary) {
        this.event = event;
        this.player = player;
        this.level = player.serverLevel();
        this.random = player.getRandom();
        this.primary = primary;
        this.total = event.durationTicks;
        this.remaining = event.durationTicks;
    }

    public int elapsed() {
        return total - remaining;
    }

    /** True on every n-th tick of the event (tick 0 included). */
    public boolean every(int n) {
        return elapsed() % n == 0;
    }

    public Vec3 pos() {
        return player.position();
    }

    @SuppressWarnings("unchecked")
    public <T> T data(String key, Supplier<T> init) {
        return (T) data.computeIfAbsent(key, k -> init.get());
    }

    public void put(String key, Object value) {
        data.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        return (T) data.get(key);
    }

    public BlockSwap blocks() {
        if (swap == null) {
            swap = new BlockSwap(level);
        }
        return swap;
    }

    public <T extends Entity> T track(T entity) {
        tracked.add(entity);
        return entity;
    }

    public void onCleanup(Runnable r) {
        cleanups.add(r);
    }

    public List<Entity> trackedEntities() {
        return tracked;
    }

    // ---- convenience -------------------------------------------------------------------------------------

    public void fx(String name, int ticks, int param, String text) {
        NetworkHandler.toPlayer(player, new S2CFx(name, ticks, param, text));
    }

    public void effect(MobEffect effect, int seconds, int amplifier) {
        player.addEffect(new MobEffectInstance(effect, seconds * 20, amplifier, false, false, true));
    }

    public void actionbar(String text) {
        player.displayClientMessage(Component.literal(text), true);
    }

    public void chat(Component c) {
        player.sendSystemMessage(c);
    }

    public <T extends Entity> List<T> nearby(Class<T> type, double radius) {
        return level.getEntitiesOfClass(type, player.getBoundingBox().inflate(radius), Entity::isAlive);
    }

    /** Adds a modifier to one of the player's attributes for the lifetime of the event. */
    public void modifyAttribute(Attribute attribute, double amount, AttributeModifier.Operation op) {
        AttributeInstance inst = player.getAttribute(attribute);
        if (inst == null) {
            return;
        }
        UUID id = UUID.nameUUIDFromBytes(("annoyingworld:" + event.id + ":" + attribute.getDescriptionId())
                .getBytes(StandardCharsets.UTF_8));
        inst.removeModifier(id);
        inst.addTransientModifier(new AttributeModifier(id, "Annoying World " + event.id, amount, op));
        cleanups.add(() -> inst.removeModifier(id));
    }

    /**
     * Spawns up to count mobs at a random standable spot between minDist and maxDist from the player.
     * They are tracked, so they are removed (with a puff of smoke) when the event ends.
     */
    public <T extends Mob> List<T> spawn(EntityType<T> type, int count, double minDist, double maxDist, Consumer<T> init) {
        List<T> out = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Vec3 spot = WorldUtil.spotAround(level, player.position(), minDist, maxDist);
            if (spot == null) {
                continue;
            }
            T mob = spawnAt(type, spot, init);
            if (mob != null) {
                out.add(mob);
            }
        }
        return out;
    }

    public <T extends Mob> T spawnAt(EntityType<T> type, Vec3 spot, Consumer<T> init) {
        T mob = type.create(level);
        if (mob == null) {
            return null;
        }
        mob.moveTo(spot.x, spot.y, spot.z, random.nextFloat() * 360.0F, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.EVENT, null, null);
        mob.setPersistenceRequired();
        if (init != null) {
            init.accept(mob);
        }
        if (!level.addFreshEntity(mob)) {
            return null;
        }
        track(mob);
        return mob;
    }

    // ---- lifecycle (called by EventManager) --------------------------------------------------------------

    void finish(boolean runEndHandler) {
        if (runEndHandler && event.onEnd != null) {
            try {
                event.onEnd.accept(this);
            } catch (Exception ex) {
                AnnoyingWorld.LOGGER.error("Event {} failed in onEnd", event.id, ex);
            }
        }
        for (Runnable r : cleanups) {
            try {
                r.run();
            } catch (Exception ex) {
                AnnoyingWorld.LOGGER.error("Event {} cleanup failed", event.id, ex);
            }
        }
        cleanups.clear();
        for (Entity e : tracked) {
            if (e.isAlive()) {
                if (e.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.POOF, e.getX(), e.getY() + e.getBbHeight() / 2.0D, e.getZ(),
                            8, 0.2D, 0.2D, 0.2D, 0.02D);
                }
                e.discard();
            }
        }
        tracked.clear();
        if (swap != null) {
            swap.restoreAll();
        }
    }
}
