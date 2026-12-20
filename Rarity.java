package com.annoyingworld.event;

import com.annoyingworld.config.AWConfig;
import com.annoyingworld.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.sounds.SoundEvent;

import java.util.function.Supplier;

public enum Rarity {
    COMMON("Common", ChatFormatting.WHITE, 0xFFFFFF, 1.0F, ModSounds.ANNOUNCE_COMMON::get),
    UNCOMMON("Uncommon", ChatFormatting.GREEN, 0x55FF55, 1.2F, ModSounds.ANNOUNCE_UNCOMMON::get),
    RARE("Rare", ChatFormatting.AQUA, 0x55FFFF, 1.4F, ModSounds.ANNOUNCE_RARE::get),
    LEGENDARY("Legendary", ChatFormatting.GOLD, 0xFFAA00, 1.8F, ModSounds.ANNOUNCE_LEGENDARY::get);

    public final String label;
    public final ChatFormatting formatting;
    public final int rgb;
    public final float volume;
    private final Supplier<SoundEvent> sound;

    Rarity(String label, ChatFormatting formatting, int rgb, float volume, Supplier<SoundEvent> sound) {
        this.label = label;
        this.formatting = formatting;
        this.rgb = rgb;
        this.volume = volume;
        this.sound = sound;
    }

    public SoundEvent announceSound() {
        return sound.get();
    }

    /** Selection weight of one event of this rarity. Legendary events are rolled separately. */
    public int weight() {
        return switch (this) {
            case COMMON -> AWConfig.WEIGHT_COMMON.get();
            case UNCOMMON -> AWConfig.WEIGHT_UNCOMMON.get();
            case RARE -> AWConfig.WEIGHT_RARE.get();
            case LEGENDARY -> 1;
        };
    }

    public static Rarity byOrdinal(int i) {
        Rarity[] v = values();
        return v[Math.floorMod(i, v.length)];
    }
}
