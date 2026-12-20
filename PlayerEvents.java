package com.annoyingworld.event.groups;

import com.annoyingworld.event.AnnoyingEvent;
import com.annoyingworld.event.Category;
import com.annoyingworld.event.EventContext;
import com.annoyingworld.event.Rarity;
import com.annoyingworld.registry.ModSounds;
import com.annoyingworld.util.FxUtil;
import com.annoyingworld.util.PlayerUtil;
import com.annoyingworld.util.WorldUtil;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;

/** Events 1-20: things that happen to the player directly. */
public final class PlayerEvents {
    private static final List<String> CHAT_LINES = List.of(
            "I regret everything.", "Is this thing on?", "I love gravel.", "Don't tell anyone, but I'm a chicken.",
            "My feet hurt.", "Did anyone else hear that?", "I forgot why I came here.", "Who turned off the sun?",
            "I think I left the oven on.", "Cows are just big dogs.", "I am not scared. You are scared.",
            "Beds are overrated.", "I have never seen a creeper in my life.", "Quick, look busy!");

    private static final List<SoundEvent> CREEPY = List.of(
            SoundEvents.AMBIENT_CAVE.value(), SoundEvents.ENDERMAN_STARE, SoundEvents.WARDEN_NEARBY_CLOSE,
            SoundEvents.GHAST_AMBIENT, SoundEvents.ZOMBIE_VILLAGER_CURE, SoundEvents.SCULK_SHRIEKER_SHRIEK,
            SoundEvents.SOUL_ESCAPE, SoundEvents.PHANTOM_AMBIENT);

    private static final List<ParticleOptions> FAKE_PARTICLES = List.of(
            ParticleTypes.SOUL, ParticleTypes.ENCHANT, ParticleTypes.NOTE, ParticleTypes.HEART,
            ParticleTypes.ANGRY_VILLAGER, ParticleTypes.END_ROD, ParticleTypes.CRIMSON_SPORE, ParticleTypes.SCULK_SOUL);

    private static AnnoyingEvent.Builder ev(String id, String title, Rarity r) {
        return AnnoyingEvent.of(id, title, r, Category.PLAYER);
    }

    public static void register(Consumer<AnnoyingEvent> out) {
        // 1
        out.accept(ev("swap_controls", "Controls Swapped!", Rarity.UNCOMMON).seconds(45)
                .sound(ModSounds.WHOOSH::get).fx("swap_controls").build());
        // 2
        out.accept(ev("auto_jump", "Jumpy Legs", Rarity.COMMON).seconds(30).sound(ModSounds.BOING::get)
                .tick((c, t) -> {
                    if (t % 16 == 0 && c.player.onGround()) {
                        PlayerUtil.hop(c.player, 0.42D);
                    }
                }).build());
        // 3
        out.accept(ev("slowness", "Heavy Boots", Rarity.COMMON).seconds(30).sound(ModSounds.DRONE::get)
                .start(c -> c.effect(MobEffects.MOVEMENT_SLOWDOWN, 30, 1)).build());
        // 4
        out.accept(ev("nausea", "Seasick on Land", Rarity.COMMON).seconds(20)
                .start(c -> c.effect(MobEffects.CONFUSION, 20, 0)).build());
        // 5
        out.accept(ev("screen_shake", "Earthquake?", Rarity.COMMON).seconds(25)
                .sound(ModSounds.BOOM_DEEP::get).fx("screen_shake").build());
        // 6
        out.accept(ev("creepy_sound", "Did You Hear That?", Rarity.COMMON).sound(ModSounds.CHIME::get)
                .start(c -> FxUtil.soundAround(c.player, CREEPY.get(c.random.nextInt(CREEPY.size())), 6, 14, 1.4F, 0.8F))
                .build());
        // 7
        out.accept(ev("random_chat", "Loose Lips", Rarity.COMMON).sound(ModSounds.CLOWN::get)
                .start(c -> c.level.getServer().getPlayerList().broadcastSystemMessage(
                        Component.translatable("chat.type.text", c.player.getDisplayName(),
                                CHAT_LINES.get(c.random.nextInt(CHAT_LINES.size()))), false)).build());
        // 8
        out.accept(ev("short_teleport", "Hop Skip Teleport", Rarity.UNCOMMON).sound(ModSounds.WHOOSH::get)
                .start(c -> {
                    Vec3 spot = WorldUtil.spotAround(c.level, c.pos(), 4, 8);
                    if (spot != null) {
                        FxUtil.particlesAround(c.player, ParticleTypes.PORTAL, 30, 0.5D, 0.3D);
                        c.player.teleportTo(spot.x, spot.y, spot.z);
                        FxUtil.soundSelf(c.player, SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
                        FxUtil.particlesAround(c.player, ParticleTypes.PORTAL, 30, 0.5D, 0.3D);
                    }
                }).build());
        // 9
        out.accept(ev("reverse_walk", "Moonwalk Mode", Rarity.UNCOMMON).seconds(30)
                .sound(ModSounds.WHOOSH::get).fx("reverse_controls").build());
        // 10
        out.accept(ev("blindness", "Lights Out", Rarity.UNCOMMON).seconds(8).sound(ModSounds.DRONE::get)
                .start(c -> c.effect(MobEffects.BLINDNESS, 8, 0)).build());
        // 11
        out.accept(ev("glow", "Spotlight!", Rarity.COMMON).seconds(45).sound(ModSounds.CHIME::get)
                .start(c -> c.effect(MobEffects.GLOWING, 45, 0)).build());
        // 12
        out.accept(ev("random_hotbar_slot", "Slot Roulette", Rarity.COMMON).seconds(30).sound(ModSounds.TICK::get)
                .tick((c, t) -> {
                    if (t % 50 == 25) {
                        PlayerUtil.selectSlot(c.player, c.random.nextInt(9));
                    }
                }).build());
        // 13
        out.accept(ev("no_sprint", "Sprint Ban", Rarity.COMMON).seconds(45).sound(ModSounds.HONK::get)
                .fx("no_sprint").tick((c, t) -> c.player.setSprinting(false)).build());
        // 14
        out.accept(ev("bouncy", "Boing Boing", Rarity.UNCOMMON).seconds(40).sound(ModSounds.BOING::get)
                .tick((c, t) -> {
                    boolean was = c.data("wasOnGround", () -> Boolean.TRUE);
                    boolean now = c.player.onGround();
                    if (now && !was) {
                        PlayerUtil.hop(c.player, 0.55D);
                        FxUtil.soundSelf(c.player, ModSounds.BOING.get(), 0.6F, 0.9F + c.random.nextFloat() * 0.3F);
                    }
                    c.put("wasOnGround", now);
                }).build());
        // 15
        out.accept(ev("levitation", "Up We Go", Rarity.UNCOMMON).seconds(6).sound(ModSounds.WHOOSH::get)
                .start(c -> c.effect(MobEffects.LEVITATION, 5, 0))
                .end(c -> c.effect(MobEffects.SLOW_FALLING, 20, 0)).build());
        // 16
        out.accept(ev("slippery", "Ice Skater", Rarity.UNCOMMON).seconds(40)
                .sound(ModSounds.WHOOSH::get).fx("slippery").build());
        // 17
        out.accept(ev("random_camera", "Director's Cut", Rarity.COMMON).seconds(40)
                .sound(ModSounds.TICK::get).fx("random_camera").build());
        // 18
        out.accept(ev("fake_footsteps", "Who's Walking There?", Rarity.COMMON).seconds(25)
                .sound(ModSounds.CHIME::get)
                .tick((c, t) -> {
                    if (t % 9 != 0 || c.random.nextInt(3) == 0) {
                        return;
                    }
                    SoundType st = c.level.getBlockState(c.player.blockPosition().below()).getSoundType();
                    Vec3 behind = WorldUtil.spotBehind(c.level, c.player, 2.5D + c.random.nextDouble() * 2.0D);
                    if (behind != null) {
                        FxUtil.soundAt(c.player, st.getStepSound(), behind, 0.9F, 0.9F);
                    }
                }).build());
        // 19
        out.accept(ev("fake_particles", "Glitter Bomb", Rarity.COMMON).seconds(20).sound(ModSounds.CHIME::get)
                .tick((c, t) -> {
                    if (t % 3 == 0) {
                        FxUtil.particlesAround(c.player, FAKE_PARTICLES.get(c.random.nextInt(FAKE_PARTICLES.size())), 4, 1.2D, 0.02D);
                    }
                }).build());
        // 20
        out.accept(ev("speed_up", "Gotta Go Fast", Rarity.COMMON).seconds(25).sound(ModSounds.WHOOSH::get)
                .start(c -> c.modifyAttribute(Attributes.MOVEMENT_SPEED, 0.8D, AttributeModifier.Operation.MULTIPLY_BASE))
                .build());
    }

    private PlayerEvents() {
    }
}
