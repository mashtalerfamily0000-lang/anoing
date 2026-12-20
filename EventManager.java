package com.annoyingworld.event;

import com.annoyingworld.AnnoyingWorld;
import com.annoyingworld.config.AWConfig;
import com.annoyingworld.network.NetworkHandler;
import com.annoyingworld.network.S2CAnnounce;
import com.annoyingworld.network.S2CHistory;
import com.annoyingworld.util.FxUtil;
import com.annoyingworld.util.WorldUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Server-side scheduler: picks events, runs them tick by tick, cleans up after them. */
@Mod.EventBusSubscriber(modid = AnnoyingWorld.MODID)
public final class EventManager {
    private static final int RECENT_CAP = 60;

    private static int timer;
    private static final Map<UUID, List<EventContext>> ACTIVE = new HashMap<>();
    private static final Deque<String> RECENT = new ArrayDeque<>();
    private static final Map<String, Long> LAST_RUN = new HashMap<>();

    // ---- public API ---------------------------------------------------------------------------------------

    /** Triggers the event for one player, or - if only is null - for the players selected by the config. */
    public static int trigger(MinecraftServer server, AnnoyingEvent ev, @Nullable ServerPlayer only) {
        List<ServerPlayer> targets = new ArrayList<>();
        if (only != null) {
            targets.add(only);
        } else {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                if (WorldUtil.isPlayerAlive(p)) {
                    targets.add(p);
                }
            }
            if (!AWConfig.AFFECT_ALL_PLAYERS.get() && targets.size() > 1) {
                ServerPlayer chosen = targets.get(server.overworld().getRandom().nextInt(targets.size()));
                targets.clear();
                targets.add(chosen);
            }
        }
        if (targets.isEmpty()) {
            return 0;
        }
        boolean first = true;
        for (ServerPlayer p : targets) {
            start(ev, p, first);
            first = false;
        }
        long now = server.overworld().getGameTime();
        RECENT.addFirst(ev.id);
        while (RECENT.size() > RECENT_CAP) {
            RECENT.removeLast();
        }
        LAST_RUN.put(ev.id, now);
        EventHistoryData.get(server).add(ev.id, now, targets.size() == 1 ? targets.get(0).getGameProfile().getName() : "everyone");
        return targets.size();
    }

    public static boolean isActive(ServerPlayer player, String id) {
        List<EventContext> list = ACTIVE.get(player.getUUID());
        if (list != null) {
            for (EventContext c : list) {
                if (c.event.id.equals(id)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static List<EventContext> activeFor(ServerPlayer player) {
        List<EventContext> list = ACTIVE.get(player.getUUID());
        return list == null ? List.of() : List.copyOf(list);
    }

    public static void stopAll() {
        for (List<EventContext> list : new ArrayList<>(ACTIVE.values())) {
            for (EventContext c : new ArrayList<>(list)) {
                c.finish(true);
            }
        }
        ACTIVE.clear();
    }

    public static void stopFor(UUID player) {
        List<EventContext> list = ACTIVE.remove(player);
        if (list != null) {
            for (EventContext c : list) {
                c.finish(true);
            }
        }
    }

    public static boolean isDisabled(String id) {
        return AWConfig.DISABLED_EVENTS.get().contains(id);
    }

    public static void setDisabled(String id, boolean disabled) {
        List<String> list = new ArrayList<>(AWConfig.DISABLED_EVENTS.get());
        list.remove(id);
        if (disabled) {
            list.add(id);
        }
        AWConfig.DISABLED_EVENTS.set(list);
        AWConfig.SPEC.save();
    }

    public static void sendHistory(ServerPlayer player) {
        EventHistoryData data = EventHistoryData.get(player.server);
        List<S2CHistory.Entry> entries = new ArrayList<>();
        for (EventHistoryData.Entry e : data.entries()) {
            entries.add(new S2CHistory.Entry(e.id(), e.gameTime(), e.player()));
        }
        Map<String, Integer> counts = new LinkedHashMap<>();
        data.counts().entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .forEach(e -> counts.put(e.getKey(), e.getValue()));
        NetworkHandler.toPlayer(player, new S2CHistory(entries, counts));
    }

    /** Picks the next automatic event: rarity-weighted, no recent repeats, respecting cooldowns and the config. */
    @Nullable
    public static AnnoyingEvent pick(MinecraftServer server) {
        RandomSource r = server.overworld().getRandom();
        boolean legendary = r.nextDouble() < AWConfig.LEGENDARY_CHANCE.get();
        AnnoyingEvent e = pickFrom(server, r, legendary, true);
        if (e == null) {
            e = pickFrom(server, r, !legendary, true);
        }
        if (e == null) {
            e = pickFrom(server, r, legendary, false);
        }
        if (e == null) {
            e = pickFrom(server, r, !legendary, false);
        }
        return e;
    }

    // ---- internals ----------------------------------------------------------------------------------------

    @Nullable
    private static AnnoyingEvent pickFrom(MinecraftServer server, RandomSource r, boolean legendary, boolean strict) {
        long now = server.overworld().getGameTime();
        boolean peaceful = server.getWorldData().getDifficulty() == Difficulty.PEACEFUL;
        int avoid = AWConfig.REPEAT_AVOID.get();
        List<AnnoyingEvent> pool = new ArrayList<>();
        int totalWeight = 0;
        for (AnnoyingEvent ev : EventRegistry.all()) {
            if ((ev.rarity == Rarity.LEGENDARY) != legendary || isDisabled(ev.id)) {
                continue;
            }
            if (ev.hostile && (peaceful || !AWConfig.ALLOW_HOSTILE.get())) {
                continue;
            }
            if (strict && (isRecent(ev.id, avoid) || now - LAST_RUN.getOrDefault(ev.id, Long.MIN_VALUE / 2) < ev.cooldownTicks)) {
                continue;
            }
            pool.add(ev);
            totalWeight += Math.max(0, ev.rarity.weight());
        }
        if (pool.isEmpty()) {
            return null;
        }
        if (totalWeight <= 0) {
            return pool.get(r.nextInt(pool.size()));
        }
        int roll = r.nextInt(totalWeight);
        for (AnnoyingEvent ev : pool) {
            roll -= Math.max(0, ev.rarity.weight());
            if (roll < 0) {
                return ev;
            }
        }
        return pool.get(pool.size() - 1);
    }

    private static boolean isRecent(String id, int n) {
        int i = 0;
        for (String s : RECENT) {
            if (i++ >= n) {
                return false;
            }
            if (s.equals(id)) {
                return true;
            }
        }
        return false;
    }

    private static void start(AnnoyingEvent ev, ServerPlayer p, boolean primary) {
        EventContext ctx = new EventContext(ev, p, primary);
        if (AWConfig.ANNOUNCE.get()) {
            NetworkHandler.toPlayer(p, new S2CAnnounce(ev.id, ev.title, ev.rarity.ordinal(), ev.durationTicks));
            FxUtil.soundSelf(p, ev.rarity.announceSound(), ev.rarity.volume, 1.0F);
        }
        if (AWConfig.ANNOUNCE_IN_CHAT.get()) {
            p.sendSystemMessage(Component.literal("[Annoying World] ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(Component.literal(ev.title).withStyle(ev.rarity.formatting)));
        }
        if (ev.sound != null) {
            FxUtil.soundSelf(p, ev.sound.get(), 1.0F, 1.0F);
        }
        if (ev.clientFx != null) {
            ctx.fx(ev.clientFx, ev.clientFxTicks, p.getRandom().nextInt(), ev.clientFxText);
        }
        try {
            if (ev.onStart != null) {
                ev.onStart.accept(ctx);
            }
        } catch (Exception ex) {
            AnnoyingWorld.LOGGER.error("Event {} failed to start", ev.id, ex);
            ctx.finish(false);
            return;
        }
        if (ev.isInstant()) {
            ctx.finish(true);
        } else {
            ACTIVE.computeIfAbsent(p.getUUID(), k -> new ArrayList<>()).add(ctx);
        }
    }

    private static void tickActive() {
        Iterator<Map.Entry<UUID, List<EventContext>>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            List<EventContext> list = it.next().getValue();
            for (int i = list.size() - 1; i >= 0; i--) {
                EventContext c = list.get(i);
                if (c.player.isRemoved() || !c.player.isAlive() || c.player.serverLevel() != c.level) {
                    list.remove(i);
                    c.finish(true);
                    continue;
                }
                try {
                    if (c.event.onTick != null) {
                        c.event.onTick.accept(c, c.elapsed());
                    }
                } catch (Exception ex) {
                    AnnoyingWorld.LOGGER.error("Event {} failed while running, stopping it", c.event.id, ex);
                    list.remove(i);
                    c.finish(false);
                    continue;
                }
                if (--c.remaining <= 0) {
                    list.remove(i);
                    c.finish(true);
                }
            }
            if (list.isEmpty()) {
                it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) {
            return;
        }
        tickActive();
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null && AWConfig.ENABLED.get() && server.getPlayerList().getPlayerCount() > 0
                && ++timer >= AWConfig.INTERVAL_SECONDS.get() * 20) {
            timer = 0;
            AnnoyingEvent ev = pick(server);
            if (ev != null) {
                trigger(server, ev, null);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent e) {
        timer = 0;
        ACTIVE.clear();
        RECENT.clear();
        LAST_RUN.clear();
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent e) {
        stopAll();
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        stopFor(e.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent e) {
        stopFor(e.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            stopFor(p.getUUID());
        }
    }

    private EventManager() {
    }
}
