package com.annoyingworld.event;

import net.minecraft.sounds.SoundEvent;

import javax.annotation.Nullable;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Immutable definition of one event. Build with {@link #of}. Runtime state lives in {@link EventContext}.
 * Durations are in ticks internally; the builder takes seconds. A duration of 0 means instant.
 */
public final class AnnoyingEvent {
    public final String id;
    public final String title;
    public final Rarity rarity;
    public final Category category;
    public final int durationTicks;
    public final int cooldownTicks;
    public final boolean hostile;
    @Nullable public final Supplier<SoundEvent> sound;
    @Nullable public final String clientFx;
    public final String clientFxText;
    public final int clientFxTicks;
    @Nullable public final Consumer<EventContext> onStart;
    @Nullable public final BiConsumer<EventContext, Integer> onTick;
    @Nullable public final Consumer<EventContext> onEnd;

    private AnnoyingEvent(Builder b) {
        this.id = b.id;
        this.title = b.title;
        this.rarity = b.rarity;
        this.category = b.category;
        this.durationTicks = b.seconds * 20;
        this.cooldownTicks = b.cooldownSeconds * 20;
        this.hostile = b.hostile;
        this.sound = b.sound;
        this.clientFx = b.fx;
        this.clientFxText = b.fxText;
        this.clientFxTicks = b.fxTicks > 0 ? b.fxTicks : Math.max(this.durationTicks, 80);
        this.onStart = b.start;
        this.onTick = b.tick;
        this.onEnd = b.end;
    }

    public boolean isInstant() {
        return durationTicks <= 0;
    }

    public static Builder of(String id, String title, Rarity rarity, Category category) {
        return new Builder(id, title, rarity, category);
    }

    public static final class Builder {
        private final String id;
        private final String title;
        private final Rarity rarity;
        private final Category category;
        private int seconds;
        private int cooldownSeconds = 600;
        private boolean hostile;
        private Supplier<SoundEvent> sound;
        private String fx;
        private String fxText = "";
        private int fxTicks;
        private Consumer<EventContext> start;
        private BiConsumer<EventContext, Integer> tick;
        private Consumer<EventContext> end;

        private Builder(String id, String title, Rarity rarity, Category category) {
            this.id = id;
            this.title = title;
            this.rarity = rarity;
            this.category = category;
        }

        /** Event lasts this many seconds; its tick handler runs every tick. 0 (default) = instant. */
        public Builder seconds(int s) {
            this.seconds = s;
            return this;
        }

        /** Minimum seconds before this exact event may run again (default 600). */
        public Builder cooldown(int s) {
            this.cooldownSeconds = s;
            return this;
        }

        /** Marks events that spawn dangerous mobs; skipped on Peaceful or if disabled in the config. */
        public Builder hostile() {
            this.hostile = true;
            return this;
        }

        public Builder sound(Supplier<SoundEvent> s) {
            this.sound = s;
            return this;
        }

        /** Client-side visual effect started together with the event (see ClientFx for the names). */
        public Builder fx(String name) {
            this.fx = name;
            return this;
        }

        public Builder fx(String name, String text) {
            this.fx = name;
            this.fxText = text;
            return this;
        }

        /** Overrides how long the client effect runs (default: event duration, at least 4 seconds). */
        public Builder fxTicks(int ticks) {
            this.fxTicks = ticks;
            return this;
        }

        public Builder start(Consumer<EventContext> c) {
            this.start = c;
            return this;
        }

        /** Called every tick while active; second argument is elapsed ticks. */
        public Builder tick(BiConsumer<EventContext, Integer> c) {
            this.tick = c;
            return this;
        }

        public Builder end(Consumer<EventContext> c) {
            this.end = c;
            return this;
        }

        public AnnoyingEvent build() {
            return new AnnoyingEvent(this);
        }
    }
}
