package com.annoyingworld.event.groups;

import com.annoyingworld.event.AnnoyingEvent;
import com.annoyingworld.event.Category;
import com.annoyingworld.event.EventContext;
import com.annoyingworld.event.Rarity;
import com.annoyingworld.registry.ModEntities;
import com.annoyingworld.registry.ModSounds;
import com.annoyingworld.util.FxUtil;
import com.annoyingworld.util.WorldUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

/**
 * The eight Legendary events. Each automatic trigger has a (configurable, default 1%) chance to pick one of these.
 * Nothing here damages the world permanently: structures and mob changes are reverted when the event ends.
 */
public final class RareEvents {
    private static final BlockState PILLAR = Blocks.BLACK_CONCRETE.defaultBlockState();
    private static final BlockState EYES = Blocks.SHROOMLIGHT.defaultBlockState();

    private static AnnoyingEvent.Builder ev(String id, String title) {
        return AnnoyingEvent.of(id, title, Rarity.LEGENDARY, Category.RARE).cooldown(3600);
    }

    public static void register(Consumer<AnnoyingEvent> out) {
        out.accept(ev("world_silent", "The World Goes Silent").seconds(40).fx("silence").fxTicks(40 * 20 - 10)
                .end(c -> FxUtil.soundSelf(c.player, ModSounds.BOOM_DEEP.get(), 2.0F, 0.5F)).build());

        out.accept(ev("distant_entity", "Something Stirs").seconds(60).sound(ModSounds.DRONE::get)
                .start(c -> {
                    c.spawn(ModEntities.SHADOW_WATCHER.get(), 1, 55, 65, s -> s.configure(false, 1200));
                    FxUtil.soundSelf(c.player, ModSounds.HEARTBEAT.get(), 1.5F, 0.8F);
                }).build());

        out.accept(ev("mobs_vanish", "Where Did Everyone Go?").seconds(40).sound(ModSounds.STATIC::get).fx("mute_ambient")
                .start(c -> {
                    // Effect-based: it wears off by itself even if the server stops mid-event.
                    for (Mob m : c.nearby(Mob.class, 48)) {
                        m.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 20 * 41, 0, false, false));
                    }
                }).build());

        out.accept(ev("not_welcome", "You Should Not Be Here").seconds(8).sound(ModSounds.HEARTBEAT::get)
                .fx("big_message", "YOU SHOULD NOT BE HERE")
                .start(c -> {
                    c.effect(MobEffects.DARKNESS, 8, 0);
                    c.fx("screen_shake", 160, 0, "");
                }).build());

        out.accept(ev("distant_structure", "A Structure on the Horizon").seconds(90).sound(ModSounds.DRONE::get)
                .start(RareEvents::buildMonolith).build());

        out.accept(ev("boss_encounter", "The Annoying One").seconds(300).hostile().sound(ModSounds.BOOM_DEEP::get)
                .fx("big_message", "THE ANNOYING ONE APPROACHES").fxTicks(100)
                .start(c -> c.spawn(ModEntities.ANNOYING_OVERLORD.get(), 1, 12, 16, null)).build());

        out.accept(ev("visual_glitch", "REALITY.EXE Has Stopped").seconds(25).sound(ModSounds.GLITCH::get).fx("glitch")
                .start(c -> c.fx("screen_shake", 500, 0, ""))
                .tick((c, t) -> {
                    if (t % 20 == 10) {
                        FxUtil.soundSelf(c.player, ModSounds.STATIC.get(), 0.8F, 0.6F + c.random.nextFloat());
                    }
                }).build());

        out.accept(ev("it_follows", "It Follows").seconds(300).sound(ModSounds.DRONE::get)
                .start(c -> c.spawn(ModEntities.SHADOW_WATCHER.get(), 1, 14, 20, s -> s.configure(true, 6000))).build());
    }

    /** A black obelisk with two glowing eyes, 35-55 blocks away. Removed again when the event ends. */
    private static void buildMonolith(EventContext c) {
        Vec3 spot = WorldUtil.spotAround(c.level, c.pos(), 35, 55);
        if (spot == null) {
            spot = WorldUtil.spotAround(c.level, c.pos(), 20, 30);
        }
        if (spot == null) {
            c.actionbar("The horizon is empty. For now.");
            return;
        }
        BlockPos base = BlockPos.containing(spot);
        boolean alongX = Math.abs(spot.x - c.player.getX()) < Math.abs(spot.z - c.player.getZ());
        for (int w = -1; w <= 1; w++) {
            for (int h = 0; h < 10; h++) {
                BlockPos p = alongX ? base.offset(w, h, 0) : base.offset(0, h, w);
                if (!c.level.hasChunkAt(p)) {
                    continue;
                }
                BlockState cur = c.level.getBlockState(p);
                if (cur.isAir() || cur.canBeReplaced()) {
                    boolean eye = h == 7 && w != 0;
                    c.blocks().set(p, eye ? EYES : PILLAR);
                }
            }
        }
    }

    private RareEvents() {
    }
}
