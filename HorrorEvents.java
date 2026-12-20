package com.annoyingworld.event.groups;

import com.annoyingworld.event.AnnoyingEvent;
import com.annoyingworld.event.Category;
import com.annoyingworld.event.LightFlicker;
import com.annoyingworld.event.Rarity;
import com.annoyingworld.registry.ModEntities;
import com.annoyingworld.registry.ModSounds;
import com.annoyingworld.util.FxUtil;
import com.annoyingworld.util.MobUtil;
import com.annoyingworld.util.WorldUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;

import java.util.List;
import java.util.function.Consumer;

/** Events 86-100: creepy things. Nothing here deals damage. */
public final class HorrorEvents {
    private static final List<String> STRANGE_CHAT = List.of("<???> I can see your house.", "<???> Don't look behind you.",
            "<???> you left something on", "<???> nice base.", "<???> 3 minutes.", "<???> I was here before you.",
            "<???> why did you dig down", "<???> turn around.");

    private static AnnoyingEvent.Builder ev(String id, String title, Rarity r) {
        return AnnoyingEvent.of(id, title, r, Category.HORROR);
    }

    private static boolean isGlass(BlockState s) {
        return s.is(Tags.Blocks.GLASS) || s.is(Tags.Blocks.GLASS_PANES);
    }

    public static void register(Consumer<AnnoyingEvent> out) {
        // 86
        out.accept(ev("far_figure", "A Figure in the Distance", Rarity.UNCOMMON).seconds(20).sound(ModSounds.DRONE::get)
                .start(c -> c.spawn(ModEntities.SHADOW_WATCHER.get(), 1, 45, 60, s -> s.configure(false, 400))).build());
        // 87
        out.accept(ev("shadow_cross", "Did Something Move?", Rarity.COMMON).seconds(4).sound(ModSounds.STATIC::get)
                .fx("shadow_cross").build());
        // 88
        out.accept(ev("distant_breathing", "Heavy Breathing", Rarity.COMMON).seconds(25)
                .tick((c, t) -> {
                    if (t % 55 == 10) {
                        FxUtil.soundAround(c.player, ModSounds.BREATH.get(), 6, 14, 1.4F, 0.9F + c.random.nextFloat() * 0.2F);
                    }
                }).build());
        // 89
        out.accept(ev("footsteps_behind", "Footsteps Behind You", Rarity.UNCOMMON).seconds(20).sound(ModSounds.HEARTBEAT::get)
                .tick((c, t) -> {
                    if (t % 10 != 0) {
                        return;
                    }
                    double dist = 7.0D - 5.5D * c.elapsed() / Math.max(1, c.total);
                    Vec3 behind = WorldUtil.spotBehind(c.level, c.player, dist);
                    if (behind != null) {
                        FxUtil.soundAt(c.player, c.level.getBlockState(c.player.blockPosition().below()).getSoundType().getStepSound(),
                                behind, 1.1F, 0.8F);
                    }
                }).build());
        // 90
        out.accept(ev("mobs_stare_horror", "They All Look", Rarity.UNCOMMON).seconds(20).sound(ModSounds.HEARTBEAT::get)
                .tick((c, t) -> {
                    if (t % 2 == 0) {
                        for (Mob m : c.nearby(Mob.class, 32)) {
                            MobUtil.stare(m, c.player);
                        }
                    }
                }).build());
        // 91
        out.accept(ev("remove_ambient", "Dead Quiet", Rarity.UNCOMMON).seconds(40).fx("mute_ambient").build());
        // 92
        out.accept(ev("figure_behind", "Turn Around", Rarity.RARE).seconds(12).sound(ModSounds.HEARTBEAT::get)
                .start(c -> {
                    Vec3 spot = WorldUtil.spotBehind(c.level, c.player, 9.0D);
                    if (spot != null) {
                        c.spawnAt(ModEntities.SHADOW_WATCHER.get(), spot, s -> s.configure(false, 240));
                    }
                }).build());
        // 93
        out.accept(ev("lights_flicker", "Lights Out... Maybe", Rarity.UNCOMMON).seconds(20).sound(ModSounds.STATIC::get)
                .tick((c, t) -> {
                    if (t % 4 == 0) {
                        LightFlicker.step(c, 20, 0.6D);
                    }
                }).build());
        // 94
        out.accept(ev("strange_chat", "Unknown Sender", Rarity.COMMON).sound(ModSounds.WHISPER::get)
                .start(c -> c.chat(Component.literal(STRANGE_CHAT.get(c.random.nextInt(STRANGE_CHAT.size()))))).build());
        // 95
        out.accept(ev("horror_fog", "Creeping Fog", Rarity.COMMON).seconds(40).sound(ModSounds.DRONE::get)
                .fx("fog", "dark").build());
        // 96
        out.accept(ev("distant_scream", "A Distant Scream", Rarity.UNCOMMON)
                .start(c -> FxUtil.soundAround(c.player, ModSounds.SCREAM_DISTANT.get(), 35, 55, 2.0F, 1.0F)).build());
        // 97
        out.accept(ev("window_figure", "Face in the Window", Rarity.RARE).seconds(8).sound(ModSounds.WHISPER::get)
                .start(c -> {
                    BlockPos origin = c.player.blockPosition();
                    BlockPos best = null;
                    double bestD = Double.MAX_VALUE;
                    for (BlockPos g : WorldUtil.scan(c.level, origin, 24, 6, HorrorEvents::isGlass, 200)) {
                        double d = g.distSqr(origin);
                        if (d > 36.0D && d < bestD) {
                            best = g;
                            bestD = d;
                        }
                    }
                    Vec3 spot = null;
                    if (best != null) {
                        for (Direction dir : Direction.Plane.HORIZONTAL) {
                            BlockPos side = best.relative(dir);
                            if (c.level.getBlockState(side).isAir()) {
                                spot = WorldUtil.groundAt(c.level, side.getX() + 0.5D, best.getY(), side.getZ() + 0.5D);
                                if (spot != null && Math.abs(spot.y - best.getY()) <= 1.0D) {
                                    break;
                                }
                                spot = null;
                            }
                        }
                    }
                    if (spot == null) {
                        spot = WorldUtil.spotAround(c.level, c.pos(), 25, 35);
                    }
                    if (spot != null) {
                        c.spawnAt(ModEntities.SHADOW_WATCHER.get(), spot, s -> s.configure(false, 160));
                    }
                }).build());
        // 98
        out.accept(ev("darken", "Pitch Black", Rarity.UNCOMMON).seconds(25).sound(ModSounds.DRONE::get)
                .start(c -> c.effect(MobEffects.DARKNESS, 25, 0)).build());
        // 99
        out.accept(ev("silent_watcher", "The Watcher", Rarity.UNCOMMON).seconds(60).sound(ModSounds.DRONE::get)
                .start(c -> c.spawn(ModEntities.SHADOW_WATCHER.get(), 1, 14, 20, s -> s.configure(true, 1200))).build());
        // 100
        out.accept(ev("world_glitch", "World Glitch", Rarity.UNCOMMON).seconds(12).sound(ModSounds.GLITCH::get)
                .fx("glitch")
                .tick((c, t) -> {
                    if (t % 24 == 12) {
                        FxUtil.soundSelf(c.player, ModSounds.STATIC.get(), 0.7F, 0.8F + c.random.nextFloat() * 0.6F);
                    }
                }).build());
    }

    private HorrorEvents() {
    }
}
