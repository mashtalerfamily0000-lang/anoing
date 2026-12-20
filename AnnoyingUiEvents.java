package com.annoyingworld.event.groups;

import com.annoyingworld.event.AnnoyingEvent;
import com.annoyingworld.event.Category;
import com.annoyingworld.event.Rarity;
import com.annoyingworld.registry.ModSounds;
import com.annoyingworld.util.FxUtil;
import com.annoyingworld.util.WorldUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;

/** Events 71-85: extremely annoying messages, fake UI and fake sounds. */
public final class AnnoyingUiEvents {
    private static final List<String> ACHIEVEMENTS = List.of("Stared Into The Void", "Professional Annoyer",
            "How Did We Get Here?", "Touched Grass (Reluctantly)", "Argued With A Chicken", "Lost Everything",
            "Mild Inconvenience", "Local Hero (Not Really)");

    private static final List<String> DEATH_KEYS = List.of("death.attack.fall", "death.attack.cactus",
            "death.attack.anvil", "death.attack.drown", "death.attack.flyIntoWall", "death.attack.lava",
            "death.attack.starve", "death.attack.outOfWorld", "death.attack.lightningBolt", "death.attack.magic");

    private static final List<String> SYSTEM_MESSAGES = List.of(
            "[Server] Saving world... (this may take forever)", "[Server] Player data corrupted. Restoring from backup...",
            "[Server] Warning: your chickens are unionizing.", "[Server] Garbage collection started.",
            "[Server] Connection unstable. Please hold.", "[Server] An operator has joined the game.",
            "[System] Unknown entity detected in your chunk.", "[Server] Restarting in 5 seconds... just kidding.");

    private static final List<String> WEATHER_NOTES = List.of("Weather forecast: raining cats.",
            "It has started to rain.", "Thunder is coming.", "The sky is thinking about it.",
            "Weather cleared. Probably.", "Forecast: mild existential dread.");

    private static final List<SoundEvent> OPEN_SOUNDS = List.of(SoundEvents.CHEST_OPEN, SoundEvents.BARREL_OPEN,
            SoundEvents.ENDER_CHEST_OPEN, SoundEvents.SHULKER_BOX_OPEN, SoundEvents.CHEST_CLOSE);

    private static AnnoyingEvent.Builder ev(String id, String title, Rarity r) {
        return AnnoyingEvent.of(id, title, r, Category.ANNOYING);
    }

    public static void register(Consumer<AnnoyingEvent> out) {
        // 71
        out.accept(ev("why_are_you_here", "A Question", Rarity.UNCOMMON).seconds(6).sound(ModSounds.BOOM_DEEP::get)
                .fx("big_message", "WHY ARE YOU HERE?").build());
        // 72
        out.accept(ev("fake_achievements", "Achievement Spam", Rarity.UNCOMMON).seconds(8).sound(ModSounds.CHIME::get)
                .tick((c, t) -> {
                    if (t % 40 == 0) {
                        c.fx("toast_achievement", 100, 0, ACHIEVEMENTS.get(c.random.nextInt(ACHIEVEMENTS.size())));
                    }
                }).build());
        // 73
        out.accept(ev("villager_hmm", "Hmmmmm", Rarity.COMMON).seconds(30)
                .tick((c, t) -> {
                    if (t % 30 == 0) {
                        FxUtil.soundSelf(c.player, SoundEvents.VILLAGER_AMBIENT, 1.0F, 0.8F + c.random.nextFloat() * 0.4F);
                    }
                }).build());
        // 74
        out.accept(ev("fake_loading", "Loading...", Rarity.UNCOMMON).seconds(7).sound(ModSounds.STATIC::get)
                .fx("fake_loading").build());
        // 75
        out.accept(ev("i_see_you", "I See You", Rarity.UNCOMMON).seconds(5).sound(ModSounds.WHISPER::get)
                .fx("big_message", "I SEE YOU").build());
        // 76
        out.accept(ev("upside_down", "Upside Down", Rarity.UNCOMMON).seconds(6).sound(ModSounds.WHOOSH::get)
                .fx("upside_down").build());
        // 77
        out.accept(ev("fake_coordinates", "Lost In Space", Rarity.COMMON).seconds(25).sound(ModSounds.TICK::get)
                .fx("fake_coords").build());
        // 78
        out.accept(ev("hide_ui", "Where Did My HUD Go?", Rarity.UNCOMMON).seconds(30).sound(ModSounds.STATIC::get)
                .fx("hide_ui").build());
        // 79
        out.accept(ev("fake_creeper_hiss", "Ssssss...", Rarity.COMMON).sound(ModSounds.CLOWN::get)
                .start(c -> {
                    Vec3 behind = WorldUtil.spotBehind(c.level, c.player, 3.0D);
                    if (behind != null) {
                        FxUtil.soundAt(c.player, SoundEvents.CREEPER_PRIMED, behind, 1.4F, 1.0F);
                    } else {
                        FxUtil.soundSelf(c.player, SoundEvents.CREEPER_PRIMED, 1.4F, 1.0F);
                    }
                }).build());
        // 80
        out.accept(ev("behind_you", "Behind You", Rarity.UNCOMMON).seconds(5).sound(ModSounds.HEARTBEAT::get)
                .fx("big_message", "Something is behind you").build());
        // 81
        out.accept(ev("weather_notice", "Weather Alert", Rarity.COMMON).seconds(18).sound(ModSounds.CHIME::get)
                .tick((c, t) -> {
                    if (t % 60 == 0) {
                        c.actionbar(WEATHER_NOTES.get(c.random.nextInt(WEATHER_NOTES.size())));
                    }
                }).build());
        // 82
        out.accept(ev("fake_death_message", "You Died (Not Really)", Rarity.UNCOMMON).sound(ModSounds.CLOWN::get)
                .start(c -> c.chat(Component.translatable(DEATH_KEYS.get(c.random.nextInt(DEATH_KEYS.size())),
                        c.player.getDisplayName()))).build());
        // 83
        out.accept(ev("show_own_name", "Name Tag", Rarity.COMMON).seconds(30).sound(ModSounds.CHIME::get)
                .fx("show_own_name").build());
        // 84
        out.accept(ev("fake_system_messages", "System Notice", Rarity.COMMON).seconds(20).sound(ModSounds.TICK::get)
                .tick((c, t) -> {
                    if (t % 100 == 0) {
                        c.chat(Component.literal(SYSTEM_MESSAGES.get(c.random.nextInt(SYSTEM_MESSAGES.size()))));
                    }
                }).build());
        // 85
        out.accept(ev("inventory_sounds", "Rummaging Noises", Rarity.COMMON).seconds(30)
                .tick((c, t) -> {
                    if (t % 25 == 0 && c.random.nextBoolean()) {
                        FxUtil.soundSelf(c.player, OPEN_SOUNDS.get(c.random.nextInt(OPEN_SOUNDS.size())), 0.8F,
                                0.9F + c.random.nextFloat() * 0.2F);
                    }
                }).build());
    }

    private AnnoyingUiEvents() {
    }
}
